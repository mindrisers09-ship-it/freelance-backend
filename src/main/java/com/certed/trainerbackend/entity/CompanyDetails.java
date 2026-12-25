
package com.certed.trainerbackend.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "company_details",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_company_details_partner",
            columnNames = "partner_id"
        )
    }
)
public class CompanyDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Partner Relationship
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "partner_id",
        nullable = false,
        unique = true,
        foreignKey = @ForeignKey(name = "fk_company_details_partner")
    )
    @JsonIgnore
    private Partner partner;

    // Company Information
    @Column(name = "company_legal_name")
    private String companyLegalName;

    @Column(name = "company_display_name")
    private String companyDisplayName;

    @Column(name = "company_description", columnDefinition = "TEXT")
    private String companyDescription;

    private String industry;

    @Column(name = "company_size")
    private String companySize;

    @Column(name = "year_established")
    private Integer yearEstablished;

    // Contact Information
    @Column(name = "official_email")
    private String officialEmail;

    @Column(name = "official_phone")
    private String officialPhone;

    @Column(name = "alternate_phone")
    private String alternatePhone;

    @Column(name = "official_website")
    private String officialWebsite;

    // Company Logo
    @Column(name = "logo_file_name")
    private String logoFileName;

    @Column(name = "logo_content_type")
    private String logoContentType;

    @Column(name = "logo_data", columnDefinition = "LONGBLOB")
    private byte[] logoData;

    // GST
    @Column(name = "gst_number")
    private String gstNumber;

    @Column(name = "gst_certificate_file_name")
    private String gstCertificateFileName;

    @Column(name = "gst_certificate_content_type")
    private String gstCertificateContentType;

    @Column(name = "gst_certificate_data", columnDefinition = "LONGBLOB")
    private byte[] gstCertificateData;

    // PAN
    @Column(name = "pan_number")
    private String panNumber;

    @Column(name = "pan_card_file_name")
    private String panCardFileName;

    @Column(name = "pan_card_content_type")
    private String panCardContentType;

    @Column(name = "pan_card_data", columnDefinition = "LONGBLOB")
    private byte[] panCardData;

    // Company Registration
    @Column(name = "company_registration_file_name")
    private String companyRegistrationFileName;

    @Column(name = "company_registration_content_type")
    private String companyRegistrationContentType;

    @Column(
        name = "company_registration_data",
        columnDefinition = "LONGBLOB"
    )
    private byte[] companyRegistrationData;

    // Social Links
    @Column(name = "linkedin_url")
    private String linkedinUrl;

    @Column(name = "facebook_url")
    private String facebookUrl;

    @Column(name = "instagram_url")
    private String instagramUrl;

    @Column(name = "twitter_url")
    private String twitterUrl;

    // Additional Information
    @Column(name = "about_company", columnDefinition = "TEXT")
    private String aboutCompany;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    // Company active/inactive status
    @Column(name = "status", length = 50)
    private String status = "ACTIVE";

    // Admin verification status
    @Column(name = "verification_status", length = 50)
    private String verificationStatus = "PENDING";

    // Audit
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // JPA requires a no-argument constructor
    public CompanyDetails() {
    }

    // All-arguments constructor
    public CompanyDetails(
        Long id,
        Partner partner,
        String companyLegalName,
        String companyDisplayName,
        String companyDescription,
        String industry,
        String companySize,
        Integer yearEstablished,
        String officialEmail,
        String officialPhone,
        String alternatePhone,
        String officialWebsite,
        String logoFileName,
        String logoContentType,
        byte[] logoData,
        String gstNumber,
        String gstCertificateFileName,
        String gstCertificateContentType,
        byte[] gstCertificateData,
        String panNumber,
        String panCardFileName,
        String panCardContentType,
        byte[] panCardData,
        String companyRegistrationFileName,
        String companyRegistrationContentType,
        byte[] companyRegistrationData,
        String linkedinUrl,
        String facebookUrl,
        String instagramUrl,
        String twitterUrl,
        String aboutCompany,
        String remark,
        String status,
        String verificationStatus,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        this.id = id;
        this.partner = partner;
        this.companyLegalName = companyLegalName;
        this.companyDisplayName = companyDisplayName;
        this.companyDescription = companyDescription;
        this.industry = industry;
        this.companySize = companySize;
        this.yearEstablished = yearEstablished;
        this.officialEmail = officialEmail;
        this.officialPhone = officialPhone;
        this.alternatePhone = alternatePhone;
        this.officialWebsite = officialWebsite;
        this.logoFileName = logoFileName;
        this.logoContentType = logoContentType;
        this.logoData = logoData;
        this.gstNumber = gstNumber;
        this.gstCertificateFileName = gstCertificateFileName;
        this.gstCertificateContentType = gstCertificateContentType;
        this.gstCertificateData = gstCertificateData;
        this.panNumber = panNumber;
        this.panCardFileName = panCardFileName;
        this.panCardContentType = panCardContentType;
        this.panCardData = panCardData;
        this.companyRegistrationFileName = companyRegistrationFileName;
        this.companyRegistrationContentType = companyRegistrationContentType;
        this.companyRegistrationData = companyRegistrationData;
        this.linkedinUrl = linkedinUrl;
        this.facebookUrl = facebookUrl;
        this.instagramUrl = instagramUrl;
        this.twitterUrl = twitterUrl;
        this.aboutCompany = aboutCompany;
        this.remark = remark;
        this.status = status;
        this.verificationStatus = verificationStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;

        if (status == null || status.isBlank()) {
            status = "ACTIVE";
        }

        if (verificationStatus == null || verificationStatus.isBlank()) {
            verificationStatus = "PENDING";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Partner getPartner() {
        return partner;
    }

    public void setPartner(Partner partner) {
        this.partner = partner;
    }

    public String getCompanyLegalName() {
        return companyLegalName;
    }

    public void setCompanyLegalName(String value) {
        this.companyLegalName = value;
    }

    public String getCompanyDisplayName() {
        return companyDisplayName;
    }

    public void setCompanyDisplayName(String value) {
        this.companyDisplayName = value;
    }

    public String getCompanyDescription() {
        return companyDescription;
    }

    public void setCompanyDescription(String value) {
        this.companyDescription = value;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getCompanySize() {
        return companySize;
    }

    public void setCompanySize(String value) {
        this.companySize = value;
    }

    public Integer getYearEstablished() {
        return yearEstablished;
    }

    public void setYearEstablished(Integer value) {
        this.yearEstablished = value;
    }

    public String getOfficialEmail() {
        return officialEmail;
    }

    public void setOfficialEmail(String value) {
        this.officialEmail = value;
    }

    public String getOfficialPhone() {
        return officialPhone;
    }

    public void setOfficialPhone(String value) {
        this.officialPhone = value;
    }

    public String getAlternatePhone() {
        return alternatePhone;
    }

    public void setAlternatePhone(String value) {
        this.alternatePhone = value;
    }

    public String getOfficialWebsite() {
        return officialWebsite;
    }

    public void setOfficialWebsite(String value) {
        this.officialWebsite = value;
    }

    public String getLogoFileName() {
        return logoFileName;
    }

    public void setLogoFileName(String value) {
        this.logoFileName = value;
    }

    public String getLogoContentType() {
        return logoContentType;
    }

    public void setLogoContentType(String value) {
        this.logoContentType = value;
    }

    public byte[] getLogoData() {
        return logoData;
    }

    public void setLogoData(byte[] value) {
        this.logoData = value;
    }

    public String getGstNumber() {
        return gstNumber;
    }

    public void setGstNumber(String value) {
        this.gstNumber = value;
    }

    public String getGstCertificateFileName() {
        return gstCertificateFileName;
    }

    public void setGstCertificateFileName(String value) {
        this.gstCertificateFileName = value;
    }

    public String getGstCertificateContentType() {
        return gstCertificateContentType;
    }

    public void setGstCertificateContentType(String value) {
        this.gstCertificateContentType = value;
    }

    public byte[] getGstCertificateData() {
        return gstCertificateData;
    }

    public void setGstCertificateData(byte[] value) {
        this.gstCertificateData = value;
    }

    public String getPanNumber() {
        return panNumber;
    }

    public void setPanNumber(String value) {
        this.panNumber = value;
    }

    public String getPanCardFileName() {
        return panCardFileName;
    }

    public void setPanCardFileName(String value) {
        this.panCardFileName = value;
    }

    public String getPanCardContentType() {
        return panCardContentType;
    }

    public void setPanCardContentType(String value) {
        this.panCardContentType = value;
    }

    public byte[] getPanCardData() {
        return panCardData;
    }

    public void setPanCardData(byte[] value) {
        this.panCardData = value;
    }

    public String getCompanyRegistrationFileName() {
        return companyRegistrationFileName;
    }

    public void setCompanyRegistrationFileName(String value) {
        this.companyRegistrationFileName = value;
    }

    public String getCompanyRegistrationContentType() {
        return companyRegistrationContentType;
    }

    public void setCompanyRegistrationContentType(String value) {
        this.companyRegistrationContentType = value;
    }

    public byte[] getCompanyRegistrationData() {
        return companyRegistrationData;
    }

    public void setCompanyRegistrationData(byte[] value) {
        this.companyRegistrationData = value;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String value) {
        this.linkedinUrl = value;
    }

    public String getFacebookUrl() {
        return facebookUrl;
    }

    public void setFacebookUrl(String value) {
        this.facebookUrl = value;
    }

    public String getInstagramUrl() {
        return instagramUrl;
    }

    public void setInstagramUrl(String value) {
        this.instagramUrl = value;
    }

    public String getTwitterUrl() {
        return twitterUrl;
    }

    public void setTwitterUrl(String value) {
        this.twitterUrl = value;
    }

    public String getAboutCompany() {
        return aboutCompany;
    }

    public void setAboutCompany(String value) {
        this.aboutCompany = value;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String value) {
        this.remark = value;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime value) {
        this.createdAt = value;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime value) {
        this.updatedAt = value;
    }
}
