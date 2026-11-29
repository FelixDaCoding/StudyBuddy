package com.citucss.sims.Entity;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notes")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Note {
    public enum Status { PENDING, APPROVED, REJECTED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "uploader_id")
    @JsonProperty("uploaderId") @JsonIdentityReference(alwaysAsId = true)
    public User uploader;

    @Column(length = 30)
    public String courseCode;

    @Column(nullable = false, length = 200)
    public String title;

    /** Where the file is stored on the server; never sent to the client. */
    @JsonIgnore
    @Column(nullable = false, length = 500)
    public String fileUrl;

    public String originalFileName;

    @Enumerated(EnumType.STRING)
    public Status status = Status.PENDING;

    @ManyToOne @JoinColumn(name = "reviewed_by")
    @JsonProperty("reviewedById") @JsonIdentityReference(alwaysAsId = true)
    public User reviewedBy;

    public Instant reviewedAt;

    @Column(length = 500)
    public String rejectionReason;

    public int downloadCount;

    public Instant uploadedAt = Instant.now();
}
