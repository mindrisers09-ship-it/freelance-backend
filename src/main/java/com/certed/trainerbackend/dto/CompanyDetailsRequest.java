
package com.certed.trainerbackend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyDetailsRequest {

    private Long partnerId;

    // Company Information
    private String companyLegalName;
    private String companyDisplayName;
    private String companyDescription;

    private String industry;
    private String companySize;
    private Integer yearEstablished;

    // Contact Information
    private String officialEmail;
    private String officialPhone;
    private String alternatePhone;
    private String officialWebsite;

    // GST and PAN
    private String gstNumber;
    private String panNumber;

    // Social Links
    private String linkedinUrl;
    private String facebookUrl;
    private String instagramUrl;
    private String twitterUrl;

    // Additional Information
    private String aboutCompany;
    

    private String status;
    private String remark;

private String verificationStatus; // NEW
}
