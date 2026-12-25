package com.certed.trainerbackend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "partner_resume_download",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"partner_user_id", "trainer_id"}
        )
    }
)
public class PartnerResumeDownload {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "partner_user_id", nullable = false)
    private Long partnerUserId;

    @Column(name = "trainer_id", nullable = false)
    private Long trainerId;

    @Column(name = "downloaded_at", nullable = false)
    private LocalDateTime downloadedAt = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public Long getPartnerUserId() {
        return partnerUserId;
    }

    public void setPartnerUserId(Long partnerUserId) {
        this.partnerUserId = partnerUserId;
    }

    public Long getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(Long trainerId) {
        this.trainerId = trainerId;
    }

    public LocalDateTime getDownloadedAt() {
        return downloadedAt;
    }
}