
package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.CompanyDetailsRequest;
import com.certed.trainerbackend.dto.CompanyDetailsResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CompanyDetailsService {

    // Create and update company details
    CompanyDetailsResponse create(CompanyDetailsRequest request);

    CompanyDetailsResponse update(
            Long id,
            CompanyDetailsRequest request
    );

    // Get company details
    CompanyDetailsResponse getById(Long id);

    CompanyDetailsResponse getByPartnerId(Long partnerId);

    List<CompanyDetailsResponse> getAll();

    // Delete company details
    void delete(Long id);

    // Upload company documents
    CompanyDetailsResponse uploadLogo(
            Long partnerId,
            MultipartFile file
    );

    CompanyDetailsResponse uploadGstCertificate(
            Long partnerId,
            MultipartFile file
    );

    CompanyDetailsResponse uploadPanCard(
            Long partnerId,
            MultipartFile file
    );

    CompanyDetailsResponse uploadCompanyRegistration(
            Long partnerId,
            MultipartFile file
    );

    // Retrieve company documents
    byte[] getLogo(Long partnerId);

    byte[] getGstCertificate(Long partnerId);

    byte[] getPanCard(Long partnerId);

    byte[] getCompanyRegistration(Long partnerId);

    // Update verification separately from company active status
    CompanyDetailsResponse updateVerificationStatus(
            Long partnerId,
            String verificationStatus,
            String remark
    );
}
