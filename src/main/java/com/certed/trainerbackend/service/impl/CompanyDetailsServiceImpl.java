
package com.certed.trainerbackend.service.impl;

import com.certed.trainerbackend.dto.CompanyDetailsRequest;
import com.certed.trainerbackend.dto.CompanyDetailsResponse;
import com.certed.trainerbackend.entity.CompanyDetails;
import com.certed.trainerbackend.entity.Partner;
import com.certed.trainerbackend.repository.CompanyDetailsRepository;
import com.certed.trainerbackend.repository.PartnerRepository;
import com.certed.trainerbackend.service.CompanyDetailsService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.io.ByteArrayInputStream;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanyDetailsServiceImpl implements CompanyDetailsService {

    private final CompanyDetailsRepository companyDetailsRepository;
    private final PartnerRepository partnerRepository;

    // ================= CREATE =================

    @Override
    public CompanyDetailsResponse create(CompanyDetailsRequest request) {

        if (request == null) {
            throw new RuntimeException("Company details request is required");
        }

        if (request.getPartnerId() == null) {
            throw new RuntimeException("Partner ID is required");
        }

        Long partnerId = request.getPartnerId();

        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new RuntimeException(
                        "Partner not found with id: " + partnerId
                ));

        if (companyDetailsRepository.existsByPartner_Id(partnerId)) {
            throw new RuntimeException(
                    "Company details already exist for this partner"
            );
        }

        CompanyDetails details = new CompanyDetails();
        details.setPartner(partner);

        mapRequestToEntity(request, details);

        if (details.getStatus() == null ||
                details.getStatus().trim().isEmpty()) {
            details.setStatus("ACTIVE");
        }

        // New company details must go through verification.
        details.setVerificationStatus("PENDING");

        CompanyDetails saved = companyDetailsRepository.save(details);

        return mapToResponse(saved);
    }

    // ================= UPDATE =================

    @Override
    public CompanyDetailsResponse update(
            Long id,
            CompanyDetailsRequest request) {

        if (id == null) {
            throw new RuntimeException("Company details ID is required");
        }

        if (request == null) {
            throw new RuntimeException("Company details request is required");
        }

        CompanyDetails details = companyDetailsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Company details not found with id: " + id
                ));

        mapRequestToEntity(request, details);

        // Verification status is deliberately not changed here.
        CompanyDetails updated = companyDetailsRepository.save(details);

        return mapToResponse(updated);
    }

    // ================= GET BY ID =================

    @Override
    @Transactional(readOnly = true)
    public CompanyDetailsResponse getById(Long id) {

        if (id == null) {
            throw new RuntimeException("Company details ID is required");
        }

        CompanyDetails details = companyDetailsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Company details not found with id: " + id
                ));

        return mapToResponse(details);
    }

    // ================= GET BY PARTNER =================
@Override
@Transactional
public CompanyDetailsResponse getByPartnerId(Long partnerId) {

    if (partnerId == null) {
        throw new RuntimeException("Partner ID is required");
    }

    // First check whether the partner exists.
    Partner partner = partnerRepository.findById(partnerId)
            .orElseThrow(() -> new RuntimeException(
                    "Partner not found with ID: " + partnerId
            ));

    // Check for existing company details.
    var detailsOptional =
            companyDetailsRepository.findByPartner_Id(partnerId);

    // If missing, create the record for this existing partner.
    CompanyDetails details;

    if (detailsOptional.isPresent()) {

        details = detailsOptional.get();

    } else {

        details = new CompanyDetails();

        details.setPartner(partner);
        partner.setCompanyDetails(details);

        details.setCompanyLegalName(partner.getCompanyName());
        details.setCompanyDisplayName(partner.getCompanyName());
        details.setOfficialEmail(partner.getEmail());
        details.setOfficialPhone(partner.getMobile());
        details.setOfficialWebsite(partner.getWebsite());
        details.setGstNumber(partner.getGst());
        details.setPanNumber(partner.getPan());
        details.setRemark(partner.getRemark());

        details.setStatus("ACTIVE");
        details.setVerificationStatus("PENDING");

        details = companyDetailsRepository.save(details);

        System.out.println(
                "Company details created while opening partner ID: "
                        + partnerId
        );
    }

    return mapToResponse(details);
}
    @Override
    @Transactional(readOnly = true)
    public List<CompanyDetailsResponse> getAll() {

        return companyDetailsRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ================= VERIFICATION STATUS =================

    @Override
    public CompanyDetailsResponse updateVerificationStatus(
            Long partnerId,
            String verificationStatus,
            String remark) {

        if (partnerId == null) {
            throw new RuntimeException("Partner ID is required");
        }

        if (verificationStatus == null ||
                verificationStatus.trim().isEmpty()) {
            throw new RuntimeException("Verification status is required");
        }

        String normalizedStatus = verificationStatus
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!normalizedStatus.equals("PENDING")
                && !normalizedStatus.equals("VERIFIED")
                && !normalizedStatus.equals("REJECTED")
                && !normalizedStatus.equals("APPROVED")) {
            throw new RuntimeException(
                    "Invalid verification status. Use PENDING, VERIFIED, REJECTED, or APPROVED."
            );
        }

        CompanyDetails details = companyDetailsRepository
                .findByPartner_Id(partnerId)
                .orElseThrow(() -> new RuntimeException(
                        "Company details not found for partner: " + partnerId
                ));

        details.setVerificationStatus(normalizedStatus);

        if (remark != null) {
            details.setRemark(remark);
        }

        CompanyDetails saved = companyDetailsRepository.save(details);

        return mapToResponse(saved);
    }

    // ================= DELETE =================

    @Override
    public void delete(Long id) {

        if (id == null) {
            throw new RuntimeException("Company details ID is required");
        }

        if (!companyDetailsRepository.existsById(id)) {
            throw new RuntimeException(
                    "Company details not found with id: " + id
            );
        }

        companyDetailsRepository.deleteById(id);
    }

    // ================= UPLOAD LOGO =================

   // ================= UPLOAD LOGO =================

@Override
public CompanyDetailsResponse uploadLogo(
        Long partnerId,
        MultipartFile file) {

    CompanyDetails details = getEntity(partnerId);
    validateFile(file);

    try {
        byte[] imageData = file.getBytes();

        // Reject invalid, corrupted or unsupported image content
        String contentType =
                validateAndGetLogoContentType(imageData);

        details.setLogoFileName(
                contentType.equals("image/png")
                        ? "company-logo.png"
                        : "company-logo.jpg"
        );

        details.setLogoContentType(contentType);
        details.setLogoData(imageData);

        return mapToResponse(
                companyDetailsRepository.save(details)
        );

    } catch (IOException e) {
        throw new RuntimeException(
                "Failed to validate or upload company logo.", e
        );
    }
}
    // ================= UPLOAD GST =================
// ================= LOGO IMAGE VALIDATION =================

private String validateAndGetLogoContentType(byte[] imageData)
        throws IOException {

    if (imageData == null || imageData.length == 0) {
        throw new RuntimeException("Logo image is empty.");
    }

    try (ImageInputStream input =
            ImageIO.createImageInputStream(
                    new ByteArrayInputStream(imageData))) {

        if (input == null) {
            throw new RuntimeException("Invalid logo image.");
        }

        Iterator<ImageReader> readers =
                ImageIO.getImageReaders(input);

        if (!readers.hasNext()) {
            throw new RuntimeException(
                    "Invalid or corrupted logo. Upload PNG or JPEG."
            );
        }

        ImageReader reader = readers.next();

        try {
            reader.setInput(input, true, true);

            String format = reader.getFormatName()
                    .toUpperCase(Locale.ROOT);

            String contentType;

            if ("PNG".equals(format)) {
                contentType = "image/png";
            } else if ("JPEG".equals(format) || "JPG".equals(format)) {
                contentType = "image/jpeg";
            } else {
                throw new RuntimeException(
                        "Only PNG and JPEG logos are supported."
                );
            }

            int width = reader.getWidth(0);
            int height = reader.getHeight(0);

            if (width <= 0 || height <= 0 ||
                    (long) width * height > 25_000_000L) {
                throw new RuntimeException(
                        "Invalid or excessively large logo dimensions."
                );
            }

            // Decode the image to detect corrupted image data
            if (reader.read(0) == null) {
                throw new RuntimeException(
                        "The uploaded logo is corrupted."
                );
            }

            return contentType;

        } finally {
            reader.dispose();
        }
    }
}
    @Override
    public CompanyDetailsResponse uploadGstCertificate(
            Long partnerId,
            MultipartFile file) {

        CompanyDetails details = getEntity(partnerId);
        validateFile(file);

        try {
            details.setGstCertificateFileName(getSafeFileName(file));
            details.setGstCertificateContentType(getContentType(file));
            details.setGstCertificateData(file.getBytes());

            return mapToResponse(companyDetailsRepository.save(details));

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload GST certificate", e);
        }
    }

    // ================= UPLOAD PAN =================

    @Override
    public CompanyDetailsResponse uploadPanCard(
            Long partnerId,
            MultipartFile file) {

        CompanyDetails details = getEntity(partnerId);
        validateFile(file);

        try {
            details.setPanCardFileName(getSafeFileName(file));
            details.setPanCardContentType(getContentType(file));
            details.setPanCardData(file.getBytes());

            return mapToResponse(companyDetailsRepository.save(details));

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload PAN card", e);
        }
    }

    // ================= UPLOAD REGISTRATION =================

    @Override
    public CompanyDetailsResponse uploadCompanyRegistration(
            Long partnerId,
            MultipartFile file) {

        CompanyDetails details = getEntity(partnerId);
        validateFile(file);

        try {
            details.setCompanyRegistrationFileName(getSafeFileName(file));
            details.setCompanyRegistrationContentType(getContentType(file));
            details.setCompanyRegistrationData(file.getBytes());

            return mapToResponse(companyDetailsRepository.save(details));

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to upload company registration document", e
            );
        }
    }

    // ================= GET LOGO =================
// ================= GET LOGO =================

@Override
@Transactional(readOnly = true)
public byte[] getLogo(Long partnerId) {

    CompanyDetails details = getEntity(partnerId);

    byte[] logoData = details.getLogoData();

    if (logoData == null || logoData.length == 0) {
        throw new RuntimeException("Company logo not found.");
    }

    try {
        String actualContentType =
                validateAndGetLogoContentType(logoData);

        if (details.getLogoContentType() == null ||
                !details.getLogoContentType()
                        .equalsIgnoreCase(actualContentType)) {

            throw new RuntimeException(
                    "Company logo is corrupted. Viewing and downloading are blocked."
            );
        }

        return logoData;

    } catch (IOException e) {
        throw new RuntimeException(
                "Company logo is corrupted. Viewing and downloading are blocked.",
                e
        );
    }
}
    // ================= GET GST =================

    @Override
    @Transactional(readOnly = true)
    public byte[] getGstCertificate(Long partnerId) {

        CompanyDetails details = getEntity(partnerId);

        if (details.getGstCertificateData() == null ||
                details.getGstCertificateData().length == 0) {
            throw new RuntimeException("GST certificate not found");
        }

        return details.getGstCertificateData();
    }

    // ================= GET PAN =================

    @Override
    @Transactional(readOnly = true)
    public byte[] getPanCard(Long partnerId) {

        CompanyDetails details = getEntity(partnerId);

        if (details.getPanCardData() == null ||
                details.getPanCardData().length == 0) {
            throw new RuntimeException("PAN card not found");
        }

        return details.getPanCardData();
    }

    // ================= GET REGISTRATION =================

    @Override
    @Transactional(readOnly = true)
    public byte[] getCompanyRegistration(Long partnerId) {

        CompanyDetails details = getEntity(partnerId);

        if (details.getCompanyRegistrationData() == null ||
                details.getCompanyRegistrationData().length == 0) {
            throw new RuntimeException(
                    "Company registration document not found"
            );
        }

        return details.getCompanyRegistrationData();
    }

    // ================= FIND ENTITY =================

    private CompanyDetails getEntity(Long partnerId) {

        if (partnerId == null) {
            throw new RuntimeException("Partner ID is required");
        }

        return companyDetailsRepository.findByPartner_Id(partnerId)
                .orElseThrow(() -> new RuntimeException(
                        "Company details not found for partner: " + partnerId
                ));
    }

    // ================= FILE VALIDATION =================

    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is required");
        }

        long maxSize = 10L * 1024L * 1024L;

        if (file.getSize() > maxSize) {
            throw new RuntimeException(
                    "File size must be less than or equal to 10 MB"
            );
        }
    }

    // ================= SAFE FILE NAME =================

    private String getSafeFileName(MultipartFile file) {

        String fileName = file.getOriginalFilename();

        if (fileName == null || fileName.trim().isEmpty()) {
            return "uploaded-file";
        }

        return fileName
                .replace("\\", "_")
                .replace("/", "_");
    }

    // ================= CONTENT TYPE =================

    private String getContentType(MultipartFile file) {

        String contentType = file.getContentType();

        if (contentType == null || contentType.trim().isEmpty()) {
            return "application/octet-stream";
        }

        return contentType;
    }

    // ================= REQUEST -> ENTITY =================

    private void mapRequestToEntity(
            CompanyDetailsRequest request,
            CompanyDetails details) {

        details.setCompanyLegalName(request.getCompanyLegalName());
        details.setCompanyDisplayName(request.getCompanyDisplayName());
        details.setCompanyDescription(request.getCompanyDescription());

        details.setIndustry(request.getIndustry());
        details.setCompanySize(request.getCompanySize());
        details.setYearEstablished(request.getYearEstablished());

        details.setOfficialEmail(request.getOfficialEmail());
        details.setOfficialPhone(request.getOfficialPhone());
        details.setAlternatePhone(request.getAlternatePhone());
        details.setOfficialWebsite(request.getOfficialWebsite());

        // Company address fields removed

        details.setGstNumber(request.getGstNumber());
        details.setPanNumber(request.getPanNumber());

        details.setLinkedinUrl(request.getLinkedinUrl());
        details.setFacebookUrl(request.getFacebookUrl());
        details.setInstagramUrl(request.getInstagramUrl());
        details.setTwitterUrl(request.getTwitterUrl());

        details.setAboutCompany(request.getAboutCompany());
        details.setRemark(request.getRemark());

        // Keep company status separate from verification status.
        if (request.getStatus() != null &&
                !request.getStatus().trim().isEmpty()) {
            details.setStatus(request.getStatus());
        }
    }

    // ================= ENTITY -> RESPONSE =================

    private CompanyDetailsResponse mapToResponse(
            CompanyDetails details) {

        return CompanyDetailsResponse.builder()
                .id(details.getId())
                .partnerId(
                        details.getPartner() != null
                                ? details.getPartner().getId()
                                : null
                )

                .companyLegalName(details.getCompanyLegalName())
                .companyDisplayName(details.getCompanyDisplayName())
                .companyDescription(details.getCompanyDescription())

                .industry(details.getIndustry())
                .companySize(details.getCompanySize())
                .yearEstablished(details.getYearEstablished())

                .officialEmail(details.getOfficialEmail())
                .officialPhone(details.getOfficialPhone())
                .alternatePhone(details.getAlternatePhone())
                .officialWebsite(details.getOfficialWebsite())

                // Company address fields removed

                .gstNumber(details.getGstNumber())
                .panNumber(details.getPanNumber())

                .logoFileName(details.getLogoFileName())
                .gstCertificateFileName(details.getGstCertificateFileName())
                .panCardFileName(details.getPanCardFileName())
                .companyRegistrationFileName(
                        details.getCompanyRegistrationFileName()
                )

                .linkedinUrl(details.getLinkedinUrl())
                .facebookUrl(details.getFacebookUrl())
                .instagramUrl(details.getInstagramUrl())
                .twitterUrl(details.getTwitterUrl())

                .aboutCompany(details.getAboutCompany())
                .remark(details.getRemark())
                .status(details.getStatus())
                .verificationStatus(details.getVerificationStatus())

                .createdAt(details.getCreatedAt())
                .updatedAt(details.getUpdatedAt())

                .build();
    }
}
