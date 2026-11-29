package com.citucss.sims.Repository;

import com.citucss.sims.Entity.NoteDownload;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteDownloadRepository extends JpaRepository<NoteDownload, Long> {
    boolean existsByNoteIdAndUserId(Long noteId, Long userId);
}
