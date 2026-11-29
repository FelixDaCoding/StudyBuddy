package com.citucss.sims.Entity;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "study_sessions")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class StudySession {
    public enum Status { ACTIVE, ENDED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;


    @OneToOne(optional = false) @JoinColumn(name = "match_request_id", unique = true)
    @JsonProperty("matchRequestId") @JsonIdentityReference(alwaysAsId = true)
    public MatchRequest matchRequest;

 
    @ManyToOne(optional = false) @JoinColumn(name = "student_id")
    @JsonProperty("studentId") @JsonIdentityReference(alwaysAsId = true)
    public User student;

    @Enumerated(EnumType.STRING)
    public Status status = Status.ACTIVE;
    public Instant startedAt = Instant.now();
    public Instant endedAt;
}