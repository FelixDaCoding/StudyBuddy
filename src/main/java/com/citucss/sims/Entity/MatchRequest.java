package com.citucss.sims.Entity;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "match_requests")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class MatchRequest {
    public enum Status { PENDING, ACCEPTED, DECLINED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;


    @ManyToOne(optional = false) @JoinColumn(name = "requester_id")
    @JsonProperty("requesterId") @JsonIdentityReference(alwaysAsId = true)
    public User requester;


    @ManyToOne(optional = false) @JoinColumn(name = "target_user_id")
    @JsonProperty("targetUserId") @JsonIdentityReference(alwaysAsId = true)
    public User target;

    public int matchScorePercentage;
    @Enumerated(EnumType.STRING)
    public Status status = Status.PENDING;
    public Instant createdAt = Instant.now();
}