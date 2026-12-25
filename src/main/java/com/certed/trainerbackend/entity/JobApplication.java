package com.certed.trainerbackend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "job_application",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_job_trainer_application",
            columnNames = {"job_id", "trainer_id"}
        ),
        @UniqueConstraint(
            name = "uq_application_number",
            columnNames = {"application_number"}
        )
    }
)
public class JobApplication {

    // =====================================================
    // PRIMARY KEY
    // =====================================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_id")
    private Long applicationId;


    // =====================================================
    // APPLICATION NUMBER
    // Example: APP-20260903-00025
    // =====================================================

    @Column(
        name = "application_number",
        unique = true,
        length = 50
    )
    private String applicationNumber;


    // =====================================================
    // JOB ID
    // =====================================================

    @Column(
        name = "job_id",
        nullable = false
    )
    private Long jobId;


    // =====================================================
    // TRAINER ID
    // =====================================================

    @Column(
        name = "trainer_id",
        nullable = false
    )
    private Long trainerId;


    // =====================================================
    // APPLICATION STATUS
    // =====================================================

    @Enumerated(EnumType.STRING)
    @Column(
        name = "application_status",
        nullable = false,
        length = 50
    )
    private JobApplicationStatus applicationStatus =
            JobApplicationStatus.PENDING;


    // =====================================================
    // COVER LETTER
    // =====================================================

    @Column(
        name = "cover_letter",
        columnDefinition = "TEXT"
    )
    private String coverLetter;


    // =====================================================
    // RESUME NAME
    // =====================================================

    @Column(
        name = "resume_name",
        length = 255
    )
    private String resumeName;


    // =====================================================
    // APPLIED AT
    // =====================================================

    @Column(
        name = "applied_at",
        nullable = false
    )
    private LocalDateTime appliedAt;


    // =====================================================
    // UPDATED AT
    // =====================================================

    @Column(
        name = "updated_at"
    )
    private LocalDateTime updatedAt;


    // =====================================================
    // REMARKS
    // =====================================================

    @Column(
        name = "remarks",
        length = 255
    )
    private String remarks;


    // =====================================================
    // ACTIVE
    // =====================================================

    @Column(
        name = "is_active",
        nullable = false
    )
    private Boolean isActive = true;


    // =====================================================
    // DEFAULT CONSTRUCTOR
    // =====================================================

    public JobApplication() {

        this.applicationStatus =
                JobApplicationStatus.PENDING;

        this.appliedAt =
                LocalDateTime.now();

        this.updatedAt =
                LocalDateTime.now();

        this.isActive = true;
    }


    // =====================================================
    // GET APPLICATION ID
    // =====================================================

    public Long getApplicationId() {
        return applicationId;
    }


    // =====================================================
    // SET APPLICATION ID
    // =====================================================

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }


    // =====================================================
    // GET APPLICATION NUMBER
    // =====================================================

    public String getApplicationNumber() {
        return applicationNumber;
    }


    // =====================================================
    // SET APPLICATION NUMBER
    // =====================================================

    public void setApplicationNumber(String applicationNumber) {
        this.applicationNumber = applicationNumber;
    }


    // =====================================================
    // GET JOB ID
    // =====================================================

    public Long getJobId() {
        return jobId;
    }


    // =====================================================
    // SET JOB ID
    // =====================================================

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }


    // =====================================================
    // GET TRAINER ID
    // =====================================================

    public Long getTrainerId() {
        return trainerId;
    }


    // =====================================================
    // SET TRAINER ID
    // =====================================================

    public void setTrainerId(Long trainerId) {
        this.trainerId = trainerId;
    }


    // =====================================================
    // GET APPLICATION STATUS
    // =====================================================

    public JobApplicationStatus getApplicationStatus() {
        return applicationStatus;
    }


    // =====================================================
    // SET APPLICATION STATUS
    // =====================================================

    public void setApplicationStatus(
            JobApplicationStatus applicationStatus
    ) {
        this.applicationStatus = applicationStatus;
    }


    // =====================================================
    // GET COVER LETTER
    // =====================================================

    public String getCoverLetter() {
        return coverLetter;
    }


    // =====================================================
    // SET COVER LETTER
    // =====================================================

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }


    // =====================================================
    // GET RESUME NAME
    // =====================================================

    public String getResumeName() {
        return resumeName;
    }


    // =====================================================
    // SET RESUME NAME
    // =====================================================

    public void setResumeName(String resumeName) {
        this.resumeName = resumeName;
    }


    // =====================================================
    // GET APPLIED AT
    // =====================================================

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }


    // =====================================================
    // SET APPLIED AT
    // =====================================================

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }


    // =====================================================
    // GET UPDATED AT
    // =====================================================

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }


    // =====================================================
    // SET UPDATED AT
    // =====================================================

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }


    // =====================================================
    // GET REMARKS
    // =====================================================

    public String getRemarks() {
        return remarks;
    }


    // =====================================================
    // SET REMARKS
    // =====================================================

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }


    // =====================================================
    // GET ACTIVE
    // =====================================================

    public Boolean getIsActive() {
        return isActive;
    }


    // =====================================================
    // SET ACTIVE
    // =====================================================

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}