package com.certed.trainerbackend.dto;

import com.certed.trainerbackend.entity.JobApplicationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


public class JobApplicationResponseDTO {

    private Long applicationId;

    // =====================================================
    // APPLICATION NUMBER
    // =====================================================

    private String applicationNumber;

    private Long jobId;
    private String jobTitle;
    private String jobLocation;

    private Long partnerId;
    private String companyName;

    private Long trainerId;
    private String trainerName;
    private String trainerEmail;
    private String trainerPhone;

    private JobApplicationStatus applicationStatus;

    private String coverLetter;
    private String resumeName;

    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;

    private String remarks;

    private Boolean isActive;
    private LocalDate interviewDate;
private LocalTime interviewTime;
private String interviewMode;
private String meetingLink;
private String interviewLocation;
private String interviewRemarks;
private String interviewStatus;

    // =====================================================
    // GETTERS & SETTERS
    // =====================================================

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }
    // Interview Date
public LocalDate getInterviewDate() {
    return interviewDate;
}

public void setInterviewDate(LocalDate interviewDate) {
    this.interviewDate = interviewDate;
}

// Interview Time
public LocalTime getInterviewTime() {
    return interviewTime;
}

public void setInterviewTime(LocalTime interviewTime) {
    this.interviewTime = interviewTime;
}

// Interview Mode
public String getInterviewMode() {
    return interviewMode;
}

public void setInterviewMode(String interviewMode) {
    this.interviewMode = interviewMode;
}

// Meeting Link
public String getMeetingLink() {
    return meetingLink;
}

public void setMeetingLink(String meetingLink) {
    this.meetingLink = meetingLink;
}

// Interview Location
public String getInterviewLocation() {
    return interviewLocation;
}

public void setInterviewLocation(String interviewLocation) {
    this.interviewLocation = interviewLocation;
}

// Interview Remarks / Message
public String getInterviewRemarks() {
    return interviewRemarks;
}

public void setInterviewRemarks(String interviewRemarks) {
    this.interviewRemarks = interviewRemarks;
}

// Interview Status
public String getInterviewStatus() {
    return interviewStatus;
}

public void setInterviewStatus(String interviewStatus) {
    this.interviewStatus = interviewStatus;
}


    // =====================================================
    // APPLICATION NUMBER
    // =====================================================

    public String getApplicationNumber() {
        return applicationNumber;
    }

    public void setApplicationNumber(String applicationNumber) {
        this.applicationNumber = applicationNumber;
    }


    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }


    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }


    public String getJobLocation() {
        return jobLocation;
    }

    public void setJobLocation(String jobLocation) {
        this.jobLocation = jobLocation;
    }


    public Long getPartnerId() {
        return partnerId;
    }

    public void setPartnerId(Long partnerId) {
        this.partnerId = partnerId;
    }


    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }


    public Long getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(Long trainerId) {
        this.trainerId = trainerId;
    }


    public String getTrainerName() {
        return trainerName;
    }

    public void setTrainerName(String trainerName) {
        this.trainerName = trainerName;
    }


    public String getTrainerEmail() {
        return trainerEmail;
    }

    public void setTrainerEmail(String trainerEmail) {
        this.trainerEmail = trainerEmail;
    }


    public String getTrainerPhone() {
        return trainerPhone;
    }

    public void setTrainerPhone(String trainerPhone) {
        this.trainerPhone = trainerPhone;
    }


    public JobApplicationStatus getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(
            JobApplicationStatus applicationStatus
    ) {
        this.applicationStatus = applicationStatus;
    }


    public String getCoverLetter() {
        return coverLetter;
    }

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }


    public String getResumeName() {
        return resumeName;
    }

    public void setResumeName(String resumeName) {
        this.resumeName = resumeName;
    }


    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }


    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }


    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }


    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }
}