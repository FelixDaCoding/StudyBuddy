package com.citucss.sims.Entity;

import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "note_rewards")
public class NoteReward {
    /** APPROVAL: admin approved the note. DOWNLOAD: another student downloaded it. */
    public enum Type { APPROVAL, DOWNLOAD }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "note_id")
    @JsonProperty("noteId") @JsonIdentityReference(alwaysAsId = true)
    public Note note;

    /** The uploader who earns the reward. */
    @ManyToOne(optional = false) @JoinColumn(name = "user_id")
    @JsonProperty("userId") @JsonIdentityReference(alwaysAsId = true)
    public User user;

    @OneToOne @JoinColumn(name = "source_download_id", unique = true)
    @JsonProperty("sourceDownloadId") @JsonIdentityReference(alwaysAsId = true)
    public NoteDownload sourceDownload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Type rewardType;

    public int pointsAwarded;

    @Column(precision = 10, scale = 2)
    public BigDecimal cashBonus = BigDecimal.ZERO;

    public Instant awardedAt = Instant.now();
}
