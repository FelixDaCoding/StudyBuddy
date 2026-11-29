package com.citucss.sims.Repository;

import com.citucss.sims.Entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByStatusOrderByUploadedAtDesc(Note.Status status);

    List<Note> findByUploaderIdOrderByUploadedAtDesc(Long uploaderId);
}
