package com.citucss.sims.Entity;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import java.time.Instant;

/** One row per (note, user): repeat downloads by the same student don't earn the uploader extra points. */
@Entity
@Table(name = "note_downloads",
       uniqueConstraints = @UniqueConstraint(columnNames = {"note_id", "user_id"}))
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class NoteDownload {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "note_id")
    @JsonProperty("noteId") @JsonIdentityReference(alwaysAsId = true)
    public Note note;

    @ManyToOne(optional = false) @JoinColumn(name = "user_id")
    @JsonProperty("userId") @JsonIdentityReference(alwaysAsId = true)
    public User user;

    public Instant downloadedAt = Instant.now();
}
