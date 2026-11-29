package com.citucss.sims.Entity;

import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tutor_ratings")
public class TutorRating {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;


    @OneToOne(optional = false) @JoinColumn(name = "session_id", unique = true)
    @JsonProperty("sessionId") @JsonIdentityReference(alwaysAsId = true)
    public StudySession session;

    public int rating;
    public String reviewComment;
    public Instant createdAt = Instant.now();
}