
package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.CompanyDetailsRequest;
import com.certed.trainerbackend.dto.CompanyDetailsResponse;
import com.certed.trainerbackend.service.CompanyDetailsService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/company-details")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CompanyDetailsController {

    private final CompanyDetailsService companyDetailsService;

    // CREATE
    @PostMapping
    public ResponseEntity<CompanyDetailsResponse> create(
            @RequestBody CompanyDetailsRequest request) {

        return ResponseEntity.ok(
                companyDetailsService.create(request));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<CompanyDetailsResponse> update(
            @PathVariable Long id,
            @RequestBody CompanyDetailsRequest request) {

        return ResponseEntity.ok(
                companyDetailsService.update(id, request));
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<CompanyDetailsResponse> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                companyDetailsService.getById(id));
    }

    // GET BY PARTNER ID
    @GetMapping("/partner/{partnerId}")
    public ResponseEntity<CompanyDetailsResponse> getByPartnerId(
            @PathVariable Long partnerId) {

        return ResponseEntity.ok(
                companyDetailsService.getByPartnerId(partnerId));
    }

    // UPDATE VERIFICATION STATUS
    @PutMapping("/partner/{partnerId}/verification")
    public ResponseEntity<CompanyDetailsResponse> updateVerificationStatus(
            @PathVariable Long partnerId,
            @RequestBody(required = false) VerificationRequest request,
            @RequestParam(required = false) String verificationStatus,
            @RequestParam(required = false) String remark) {

        String status = verificationStatus;
        String finalRemark = remark;

        if (request != null) {
            if (status == null || status.trim().isEmpty()) {
                status = request.getVerificationStatus();
            }

            if (status == null || status.trim().isEmpty()) {
                status = request.getStatus();
            }

            if (finalRemark == null) {
                finalRemark = request.getRemark();
            }
        }

        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Verification status is required.");
        }

        return ResponseEntity.ok(
                companyDetailsService.updateVerificationStatus(
                        partnerId, status, finalRemark));
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<List<CompanyDetailsResponse>> getAll() {

        return ResponseEntity.ok(
                companyDetailsService.getAll());
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(
            @PathVariable Long id) {

        companyDetailsService.delete(id);

        return ResponseEntity.ok(
                "Company details deleted successfully");
    }

    // UPLOAD LOGO
    @PostMapping(
            value = "/partner/{partnerId}/logo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CompanyDetailsResponse> uploadLogo(
            @PathVariable Long partnerId,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                companyDetailsService.uploadLogo(partnerId, file));
    }

    // UPLOAD GST
    @PostMapping(
            value = "/partner/{partnerId}/gst",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CompanyDetailsResponse> uploadGstCertificate(
            @PathVariable Long partnerId,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                companyDetailsService.uploadGstCertificate(partnerId, file));
    }

    // UPLOAD PAN
    @PostMapping(
            value = "/partner/{partnerId}/pan",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CompanyDetailsResponse> uploadPanCard(
            @PathVariable Long partnerId,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                companyDetailsService.uploadPanCard(partnerId, file));
    }

    // UPLOAD REGISTRATION DOCUMENT
    @PostMapping(
            value = "/partner/{partnerId}/registration-document",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CompanyDetailsResponse> uploadCompanyRegistration(
            @PathVariable Long partnerId,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                companyDetailsService.uploadCompanyRegistration(
                        partnerId, file));
    }

    // GET LOGO
    @GetMapping("/partner/{partnerId}/logo")
    public ResponseEntity<byte[]> getLogo(
            @PathVariable Long partnerId) {

        CompanyDetailsResponse details =
                companyDetailsService.getByPartnerId(partnerId);

        return buildFileResponse(
                details.getLogoFileName(),
                companyDetailsService.getLogo(partnerId));
    }

    // GET GST CERTIFICATE
    @GetMapping("/partner/{partnerId}/gst")
    public ResponseEntity<byte[]> getGstCertificate(
            @PathVariable Long partnerId) {

        CompanyDetailsResponse details =
                companyDetailsService.getByPartnerId(partnerId);

        return buildFileResponse(
                details.getGstCertificateFileName(),
                companyDetailsService.getGstCertificate(partnerId));
    }

    // GET PAN CARD
    @GetMapping("/partner/{partnerId}/pan")
    public ResponseEntity<byte[]> getPanCard(
            @PathVariable Long partnerId) {

        CompanyDetailsResponse details =
                companyDetailsService.getByPartnerId(partnerId);

        return buildFileResponse(
                details.getPanCardFileName(),
                companyDetailsService.getPanCard(partnerId));
    }

    // GET REGISTRATION DOCUMENT
    @GetMapping("/partner/{partnerId}/registration-document")
    public ResponseEntity<byte[]> getCompanyRegistration(
            @PathVariable Long partnerId) {

        CompanyDetailsResponse details =
                companyDetailsService.getByPartnerId(partnerId);

        return buildFileResponse(
                details.getCompanyRegistrationFileName(),
                companyDetailsService.getCompanyRegistration(partnerId));
    }

    // BUILD FILE RESPONSE USING THE FILE EXTENSION
    private ResponseEntity<byte[]> buildFileResponse(
            String fileName,
            byte[] fileData) {

        MediaType mediaType = getMediaType(fileName);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + safeFileName(fileName) + "\"")
                .body(fileData);
    }

    // DETERMINE CONTENT TYPE
    private MediaType getMediaType(String fileName) {

        if (fileName == null || fileName.trim().isEmpty()) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }

        String name = fileName.toLowerCase(Locale.ROOT);

        if (name.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }

        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return MediaType.IMAGE_JPEG;
        }

        if (name.endsWith(".gif")) {
            return MediaType.IMAGE_GIF;
        }

        if (name.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }

        if (name.endsWith(".svg")) {
            return MediaType.parseMediaType("image/svg+xml");
        }

        if (name.endsWith(".pdf")) {
            return MediaType.APPLICATION_PDF;
        }

        if (name.endsWith(".txt")) {
            return MediaType.TEXT_PLAIN;
        }

        return MediaType.APPLICATION_OCTET_STREAM;
    }

    // KEEP FILE NAME SAFE FOR RESPONSE HEADER
    private String safeFileName(String fileName) {

        if (fileName == null || fileName.trim().isEmpty()) {
            return "document";
        }

        return fileName
                .replace("\\", "_")
                .replace("/", "_")
                .replace("\"", "_")
                .replace("\r", "_")
                .replace("\n", "_");
    }

    // VERIFICATION REQUEST DTO
    public static class VerificationRequest {

        private String status;
        private String verificationStatus;
        private String remark;

        public VerificationRequest() {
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

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }
    }
}
