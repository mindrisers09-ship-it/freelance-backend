
package com.certed.trainerbackend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "partner_resume_views",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "unique_partner_trainer_view",
            columnNames = {
                "partner_user_id",
                "trainer_id"
            }
        )
    },
    indexes = {
        @Index(
            name = "idx_partner_user_id",
            columnList = "partner_user_id"
        ),
        @Index(
            name = "idx_trainer_id",
            columnList = "trainer_id"
        )
    }
)
public class PartnerResumeView {

    // =========================================================
    // ID
    // =========================================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // =========================================================
    // PARTNER USER ID
    // =========================================================

    @Column(
        name = "partner_user_id",
        nullable = false
    )
    private Long partnerUserId;


    // =========================================================
    // TRAINER ID
    // =========================================================

    @Column(
        name = "trainer_id",
        nullable = false
    )
    private Long trainerId;


    // =========================================================
    // VIEWED AT
    // =========================================================

    @Column(
        name = "viewed_at",
        nullable = false
    )
    private LocalDateTime viewedAt;


    // =========================================================
    // PRE PERSIST
    // =========================================================

    @PrePersist
    protected void onCreate() {

        if (viewedAt == null) {
            viewedAt = LocalDateTime.now();
        }
    }


    // =========================================================
    // GETTERS
    // =========================================================

    public Long getId() {
        return id;
    }

    public Long getPartnerUserId() {
        return partnerUserId;
    }

    public Long getTrainerId() {
        return trainerId;
    }

    public LocalDateTime getViewedAt() {
        return viewedAt;
    }


    // =========================================================
    // SETTERS
    // =========================================================

    public void setPartnerUserId(Long partnerUserId) {
        this.partnerUserId = partnerUserId;
    }

    public void setTrainerId(Long trainerId) {
        this.trainerId = trainerId;
    }

    public void setViewedAt(LocalDateTime viewedAt) {
        this.viewedAt = viewedAt;
    }
}
