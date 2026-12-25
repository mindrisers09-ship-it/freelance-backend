
package com.certed.trainerbackend.dto;

import java.time.LocalDateTime;

public class AdminInvitationResponse {

    private Long id;
    private Long jobId;
    private String jobTitle;
    private String jobLocation;

    private Long trainerId;
    private String trainerName;
    private String trainerEmail;
    private String trainerCity;

    private Long trainerUserId;
    private Long partnerUserId;
    private String partnerName;
    private String companyName;
    private String companyType;

    private String invitationMessage;
    private String status;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getJobLocation() { return jobLocation; }
    public void setJobLocation(String jobLocation) { this.jobLocation = jobLocation; }

    public Long getTrainerId() { return trainerId; }
    public void setTrainerId(Long trainerId) { this.trainerId = trainerId; }

    public String getTrainerName() { return trainerName; }
    public void setTrainerName(String trainerName) { this.trainerName = trainerName; }

    public String getTrainerEmail() { return trainerEmail; }
    public void setTrainerEmail(String trainerEmail) { this.trainerEmail = trainerEmail; }

    public String getTrainerCity() { return trainerCity; }
    public void setTrainerCity(String trainerCity) { this.trainerCity = trainerCity; }

    public Long getTrainerUserId() { return trainerUserId; }
    public void setTrainerUserId(Long trainerUserId) { this.trainerUserId = trainerUserId; }

    public Long getPartnerUserId() { return partnerUserId; }
    public void setPartnerUserId(Long partnerUserId) { this.partnerUserId = partnerUserId; }

    public String getPartnerName() { return partnerName; }
    public void setPartnerName(String partnerName) { this.partnerName = partnerName; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyType() { return companyType; }
    public void setCompanyType(String companyType) { this.companyType = companyType; }

    public String getInvitationMessage() { return invitationMessage; }
    public void setInvitationMessage(String invitationMessage) { this.invitationMessage = invitationMessage; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
