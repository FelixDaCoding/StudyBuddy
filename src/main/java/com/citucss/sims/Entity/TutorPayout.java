package com.citucss.sims.Entity;

import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tutor_payouts")
public class TutorPayout {
    public enum Status { PENDING, PAID }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;


    @OneToOne(optional = false) @JoinColumn(name = "session_id", unique = true)
    @JsonProperty("sessionId") @JsonIdentityReference(alwaysAsId = true)
    public StudySession session;

    @Column(precision = 10, scale = 2)
    public BigDecimal amount;
    @Enumerated(EnumType.STRING)
    public Status payoutStatus = Status.PENDING;
    public Instant processedAt;
}