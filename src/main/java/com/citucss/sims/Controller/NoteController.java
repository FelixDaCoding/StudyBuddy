package com.citucss.sims.Controller;

import com.citucss.sims.Entity.Note;
import com.citucss.sims.Entity.NoteReward;
import com.citucss.sims.Service.NoteService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class NoteController {
    public record RejectBody(String reason) {}

    private final NoteService svc;

    public NoteController(NoteService svc) { this.svc = svc; }

    /** Upload Notes: saved with status PENDING for admin review. */
    @PostMapping(value = "/notes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Note upload(@RequestHeader("X-User-Id") Long me,
                       @RequestParam("title") String title,
                       @RequestParam("courseCode") String courseCode,
                       @RequestParam(value = "file", required = false) MultipartFile file) {
        return svc.upload(me, title, courseCode, file);
    }

    /** Library: approved notes everyone can download. */
    @GetMapping("/notes")
    public List<Note> approved() { return svc.approved(); }

    @GetMapping("/notes/mine")
    public List<Note> mine(@RequestHeader("X-User-Id") Long me) { return svc.mine(me); }

    @GetMapping("/notes/pending")
    public List<Note> pending(@RequestHeader("X-User-Id") Long me) { return svc.pending(me); }

    @PostMapping("/notes/{id}/approve")
    public Note approve(@RequestHeader("X-User-Id") Long me, @PathVariable Long id) { return svc.approve(me, id); }

    @PostMapping("/notes/{id}/reject")
    public Note reject(@RequestHeader("X-User-Id") Long me, @PathVariable Long id, @RequestBody(required = false) RejectBody b) {
        return svc.reject(me, id, b == null ? null : b.reason());
    }

    @GetMapping("/notes/{id}/download")
    public ResponseEntity<Resource> download(@RequestHeader("X-User-Id") Long me, @PathVariable Long id) {
        NoteService.DownloadedFile f = svc.download(me, id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(f.fileName(), StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(f.path()));
    }

    @GetMapping("/rewards/mine")
    public List<NoteReward> myRewards(@RequestHeader("X-User-Id") Long me) { return svc.myRewards(me); }

    @GetMapping("/rewards/leaderboard")
    public List<NoteService.LeaderRow> leaderboard() { return svc.leaderboard(); }
}
