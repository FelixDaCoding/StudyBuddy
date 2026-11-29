package com.citucss.sims.Entity;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")

@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String fullName;
    public String email;
    public String preferredStudyStyle;
    public String availabilitySchedule;
    /** Comma-separated course codes the student selected for matching, e.g. "IT317,CSIT321". */
    public String subjects;
    public String accountRole;
    public Instant createdAt = Instant.now();
}