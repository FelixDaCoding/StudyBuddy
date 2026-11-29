package com.citucss.sims.Service;

import com.citucss.sims.Entity.Note;
import com.citucss.sims.Entity.NoteDownload;
import com.citucss.sims.Entity.NoteReward;
import com.citucss.sims.Entity.User;
import com.citucss.sims.Repository.NoteDownloadRepository;
import com.citucss.sims.Repository.NoteRepository;
import com.citucss.sims.Repository.NoteRewardRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.*;

/**
 * Upload Notes and Review &amp; Approve Notes use cases, plus the gamified rewards:
 * approval earns the uploader points, and every first download by another student earns more.
 */
@Service
@Transactional
public class NoteService {
    public record LeaderRow(Long userId, String fullName, long points) {}
    public record DownloadedFile(Path path, String fileName) {}

    private final NoteRepository notes;
    private final NoteDownloadRepository downloads;
    private final NoteRewardRepository rewards;
    private final CourseService courses;
    private final AccessService access;
    private final Path uploadDir;
    private final int approvalPoints;
    private final int downloadPoints;

    public NoteService(NoteRepository notes, NoteDownloadRepository downloads, NoteRewardRepository rewards,
                       CourseService courses, AccessService access,
                       @Value("${app.upload-dir:uploads}") String uploadDir,
                       @Value("${rewards.approval-points:50}") int approvalPoints,
                       @Value("${rewards.download-points:5}") int downloadPoints) {
        this.notes = notes;
        this.downloads = downloads;
        this.rewards = rewards;
        this.courses = courses;
        this.access = access;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.approvalPoints = approvalPoints;
        this.downloadPoints = downloadPoints;
    }

    public Note upload(Long me, String title, String courseCode, MultipartFile file) {
        User uploader = access.user(me);
        if (title == null || title.isBlank()) throw err(BAD_REQUEST, "Enter a title for the note");
        if (!courses.exists(courseCode)) throw err(BAD_REQUEST, "The course selected does not exist");
        if (file == null || file.isEmpty()) throw err(BAD_REQUEST, "The file attached is invalid or missing");

        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "note" : file.getOriginalFilename());
        String ext = StringUtils.getFilenameExtension(original);
        String stored = UUID.randomUUID() + (ext == null ? "" : "." + ext.replaceAll("[^A-Za-z0-9]", ""));
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(uploadDir);
            Files.copy(in, uploadDir.resolve(stored), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw err(INTERNAL_SERVER_ERROR, "Could not save the file");
        }

        Note n = new Note();
        n.uploader = uploader;
        n.title = title.trim();
        n.courseCode = courseCode.trim().toUpperCase();
        n.fileUrl = stored;
        n.originalFileName = Paths.get(original).getFileName().toString();
        n.status = Note.Status.PENDING;
        return notes.save(n);
    }

    public List<Note> approved() { return notes.findByStatusOrderByUploadedAtDesc(Note.Status.APPROVED); }

    public List<Note> mine(Long me) { return notes.findByUploaderIdOrderByUploadedAtDesc(access.user(me).id); }

    public List<Note> pending(Long me) {
        access.requireAdmin(me);
        return notes.findByStatusOrderByUploadedAtDesc(Note.Status.PENDING);
    }

    public Note approve(Long me, Long noteId) {
        User admin = access.requireAdmin(me);
        Note n = pendingNote(noteId);
        n.status = Note.Status.APPROVED;
        n.reviewedBy = admin;
        n.reviewedAt = Instant.now();
        n.rejectionReason = null;

        NoteReward r = new NoteReward();
        r.note = n;
        r.user = n.uploader;
        r.rewardType = NoteReward.Type.APPROVAL;
        r.pointsAwarded = approvalPoints;
        rewards.save(r);
        return n;
    }

    public Note reject(Long me, Long noteId, String reason) {
        User admin = access.requireAdmin(me);
        Note n = pendingNote(noteId);
        n.status = Note.Status.REJECTED;
        n.reviewedBy = admin;
        n.reviewedAt = Instant.now();
        n.rejectionReason = reason == null || reason.isBlank() ? "Did not meet the quality guidelines" : reason.trim();
        return n;
    }

    /**
     * Returns the file. The first download by a student other than the uploader is recorded
     * and earns the uploader download points (anti-farming: self-downloads and repeats earn nothing).
     */
    public DownloadedFile download(Long me, Long noteId) {
        User u = access.user(me);
        Note n = notes.findById(noteId).orElseThrow(() -> err(NOT_FOUND, "Note not found"));
        boolean isUploader = n.uploader.id.equals(u.id);
        if (n.status != Note.Status.APPROVED && !isUploader && !AccessService.isAdmin(u))
            throw err(FORBIDDEN, "This note hasn't been approved yet");

        if (n.status == Note.Status.APPROVED && !isUploader && !downloads.existsByNoteIdAndUserId(n.id, u.id)) {
            NoteDownload d = new NoteDownload();
            d.note = n;
            d.user = u;
            downloads.save(d);
            n.downloadCount++;

            NoteReward r = new NoteReward();
            r.note = n;
            r.user = n.uploader;
            r.sourceDownload = d;
            r.rewardType = NoteReward.Type.DOWNLOAD;
            r.pointsAwarded = downloadPoints;
            rewards.save(r);
        }

        Path p = uploadDir.resolve(n.fileUrl).normalize();
        if (!p.startsWith(uploadDir) || !Files.exists(p)) throw err(NOT_FOUND, "The file is no longer available");
        return new DownloadedFile(p, n.originalFileName == null ? n.fileUrl : n.originalFileName);
    }

    public List<NoteReward> myRewards(Long me) { return rewards.findByUserIdOrderByAwardedAtDesc(access.user(me).id); }

    public List<LeaderRow> leaderboard() {
        List<LeaderRow> out = new ArrayList<>();
        for (Object[] row : rewards.leaderboard()) {
            out.add(new LeaderRow((Long) row[0], (String) row[1], ((Number) row[2]).longValue()));
        }
        return out;
    }

    private Note pendingNote(Long id) {
        Note n = notes.findById(id).orElseThrow(() -> err(NOT_FOUND, "Note not found"));
        if (n.status != Note.Status.PENDING) throw err(CONFLICT, "This note was already " + n.status.name().toLowerCase());
        return n;
    }

    private static ResponseStatusException err(HttpStatus s, String msg) { return new ResponseStatusException(s, msg); }
}
