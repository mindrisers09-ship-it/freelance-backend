
package com.certed.trainerbackend.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyDetailsResponse {

    // BASIC
    private Long id;
    private Long partnerId;

    // COMPANY INFORMATION
    private String companyLegalName;
    private String companyDisplayName;
    private String companyDescription;

    private String industry;
    private String companySize;
    private Integer yearEstablished;

    // CONTACT INFORMATION
    private String officialEmail;
    private String officialPhone;
    private String alternatePhone;
    private String officialWebsite;

    // TAX INFORMATION
    private String gstNumber;
    private String panNumber;

    // DOCUMENT INFORMATION
    private String logoFileName;
    private String gstCertificateFileName;
    private String panCardFileName;
    private String companyRegistrationFileName;

    // SOCIAL LINKS
    private String linkedinUrl;
    private String facebookUrl;
    private String instagramUrl;
    private String twitterUrl;

    // ADDITIONAL INFORMATION
    private String aboutCompany;
    private String remark;
    private String status;
    
private String verificationStatus; // NEW

    // AUDIT
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
