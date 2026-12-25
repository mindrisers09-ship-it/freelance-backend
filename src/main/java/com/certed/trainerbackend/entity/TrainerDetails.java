package com.certed.trainerbackend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "trainer_details",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_trainer_details_trainer",
            columnNames = "trainer_id"
        )
    }
)
public class TrainerDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "trainer_id",
        nullable = false,
        unique = true
    )
    private Trainer trainer;

    @Column(name = "professional_title")
    private String professionalTitle;

    @Column(name = "profile_summary", columnDefinition = "TEXT")
    private String profileSummary;

    @Column(name = "current_organization")
    private String currentOrganization;

    @Column(name = "current_designation")
    private String currentDesignation;

    @Column(name = "total_experience")
    private Double totalExperience;

    @Column(name = "training_experience")
    private Double trainingExperience;

    @Column(name = "industry_experience")
    private Double industryExperience;

    @Column(name = "technical_skills", columnDefinition = "TEXT")
    private String technicalSkills;

    @Column(name = "programming_languages", length = 1000)
    private String programmingLanguages;

    @Column(name = "frameworks", length = 1000)
    private String frameworks;

    @Column(name = "database_technologies", length = 1000)
    private String databaseTechnologies;

    @Column(name = "cloud_tools", length = 1000)
    private String cloudTools;

    @Column(name = "devops_tools", length = 1000)
    private String devopsTools;

    /*
     * Certifications will be stored here.
     * Example:
     * AWS Certified Developer, Java Certification, Azure AZ-900
     */
    @Column(name = "certifications", columnDefinition = "TEXT")
    private String certifications;

    @Column(name = "achievements", columnDefinition = "TEXT")
    private String achievements;

    @Column(name = "notable_projects", columnDefinition = "TEXT")
    private String notableProjects;

    @Column(name = "linkedin_url", length = 500)
    private String linkedinUrl;

    @Column(name = "github_url", length = 500)
    private String githubUrl;

    @Column(name = "portfolio_url", length = 500)
    private String portfolioUrl;

    @Column(name = "languages_known", length = 500)
    private String languagesKnown;

    @Column(name = "teaching_mode", length = 100)
    private String teachingMode;

    @Column(name = "preferred_locations", length = 1000)
    private String preferredLocations;

    /*
     * ================================
     * PROFILE PICTURE
     * ================================
     */

    @Lob
    @Column(
        name = "profile_picture",
        columnDefinition = "LONGBLOB"
    )
    private byte[] profilePicture;

    @Column(
        name = "profile_picture_type",
        length = 100
    )
    private String profilePictureType;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

        // ================================
    // RESUME
    // ================================

    @Lob
    @Column(
        name = "resume_data",
        columnDefinition = "LONGBLOB"
    )
    private byte[] resumeData;

    @Column(name = "resume_type", length = 150)
    private String resumeType;
    // ================================
    // GETTERS & SETTERS
    // ================================
    // ================================
    // RESUME GETTER / SETTER
    // ================================

    public byte[] getResumeData() {
        return resumeData;
    }

    public void setResumeData(byte[] resumeData) {
        this.resumeData = resumeData;
    }

    public String getResumeType() {
        return resumeType;
    }

    public void setResumeType(String resumeType) {
        this.resumeType = resumeType;
    }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public void setTrainer(Trainer trainer) {
        this.trainer = trainer;
    }

    public String getProfessionalTitle() {
        return professionalTitle;
    }

    public void setProfessionalTitle(String professionalTitle) {
        this.professionalTitle = professionalTitle;
    }

    public String getProfileSummary() {
        return profileSummary;
    }

    public void setProfileSummary(String profileSummary) {
        this.profileSummary = profileSummary;
    }

    public String getCurrentOrganization() {
        return currentOrganization;
    }

    public void setCurrentOrganization(String currentOrganization) {
        this.currentOrganization = currentOrganization;
    }

    public String getCurrentDesignation() {
        return currentDesignation;
    }

    public void setCurrentDesignation(String currentDesignation) {
        this.currentDesignation = currentDesignation;
    }

    public Double getTotalExperience() {
        return totalExperience;
    }

    public void setTotalExperience(Double totalExperience) {
        this.totalExperience = totalExperience;
    }

    public Double getTrainingExperience() {
        return trainingExperience;
    }

    public void setTrainingExperience(Double trainingExperience) {
        this.trainingExperience = trainingExperience;
    }

    public Double getIndustryExperience() {
        return industryExperience;
    }

    public void setIndustryExperience(Double industryExperience) {
        this.industryExperience = industryExperience;
    }

    public String getTechnicalSkills() {
        return technicalSkills;
    }

    public void setTechnicalSkills(String technicalSkills) {
        this.technicalSkills = technicalSkills;
    }

    public String getProgrammingLanguages() {
        return programmingLanguages;
    }

    public void setProgrammingLanguages(String programmingLanguages) {
        this.programmingLanguages = programmingLanguages;
    }

    public String getFrameworks() {
        return frameworks;
    }

    public void setFrameworks(String frameworks) {
        this.frameworks = frameworks;
    }

    public String getDatabaseTechnologies() {
        return databaseTechnologies;
    }

    public void setDatabaseTechnologies(String databaseTechnologies) {
        this.databaseTechnologies = databaseTechnologies;
    }

    public String getCloudTools() {
        return cloudTools;
    }

    public void setCloudTools(String cloudTools) {
        this.cloudTools = cloudTools;
    }

    public String getDevopsTools() {
        return devopsTools;
    }

    public void setDevopsTools(String devopsTools) {
        this.devopsTools = devopsTools;
    }

    public String getCertifications() {
        return certifications;
    }

    public void setCertifications(String certifications) {
        this.certifications = certifications;
    }

    public String getAchievements() {
        return achievements;
    }

    public void setAchievements(String achievements) {
        this.achievements = achievements;
    }

    public String getNotableProjects() {
        return notableProjects;
    }

    public void setNotableProjects(String notableProjects) {
        this.notableProjects = notableProjects;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getPortfolioUrl() {
        return portfolioUrl;
    }

    public void setPortfolioUrl(String portfolioUrl) {
        this.portfolioUrl = portfolioUrl;
    }

    public String getLanguagesKnown() {
        return languagesKnown;
    }

    public void setLanguagesKnown(String languagesKnown) {
        this.languagesKnown = languagesKnown;
    }

    public String getTeachingMode() {
        return teachingMode;
    }

    public void setTeachingMode(String teachingMode) {
        this.teachingMode = teachingMode;
    }

    public String getPreferredLocations() {
        return preferredLocations;
    }

    public void setPreferredLocations(String preferredLocations) {
        this.preferredLocations = preferredLocations;
    }

    // ================================
    // PROFILE PICTURE GETTER / SETTER
    // ================================

    public byte[] getProfilePicture() {
        return profilePicture;
    }

    public void setProfilePicture(byte[] profilePicture) {
        this.profilePicture = profilePicture;
    }

    public String getProfilePictureType() {
        return profilePictureType;
    }

    public void setProfilePictureType(String profilePictureType) {
        this.profilePictureType = profilePictureType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}