
package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.JobAlertRequestDTO;
import com.certed.trainerbackend.dto.JobAlertResponseDTO;
import com.certed.trainerbackend.dto.JobResponseDTO;

import com.certed.trainerbackend.entity.Job;
import com.certed.trainerbackend.entity.JobAlert;
import com.certed.trainerbackend.entity.Partner;
import com.certed.trainerbackend.entity.PartnerStatus;
import com.certed.trainerbackend.entity.User;

import com.certed.trainerbackend.repository.JobAlertRepository;
import com.certed.trainerbackend.repository.JobRepository;
import com.certed.trainerbackend.repository.PartnerRepository;
import com.certed.trainerbackend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@Transactional
public class JobAlertService {

    private final JobAlertRepository jobAlertRepository;
    private final JobRepository jobRepository;
    private final PartnerRepository partnerRepository;
    private final UserRepository userRepository;
    private final JobService jobService;

    public JobAlertService(
            JobAlertRepository jobAlertRepository,
            JobRepository jobRepository,
            PartnerRepository partnerRepository,
            UserRepository userRepository,
            JobService jobService
    ) {
        this.jobAlertRepository = jobAlertRepository;
        this.jobRepository = jobRepository;
        this.partnerRepository = partnerRepository;
        this.userRepository = userRepository;
        this.jobService = jobService;
    }

    // =====================================================
    // GET LOGGED-IN APPROVED PARTNER
    // =====================================================

    private Partner getLoggedInPartner(String email) {

        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication email is missing"
            );
        }

        User user = userRepository.findByEmail(email.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User account not found"
                ));

        if (Boolean.FALSE.equals(user.getEnabled())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your account is disabled"
            );
        }

        String role = user.getRole() == null
                ? ""
                : user.getRole().trim().toUpperCase(Locale.ROOT);

        if (role.startsWith("ROLE_")) {
            role = role.substring(5);
        }

        if (!"PARTNER".equals(role)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only partner accounts can manage job alerts"
            );
        }

        Partner partner = partnerRepository
                .findByEmailIgnoreCase(user.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Partner profile not found"
                ));

        if (partner.getStatus() != PartnerStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your partner account is not approved yet"
            );
        }

        return partner;
    }

    // =====================================================
    // CREATE ALERT
    // =====================================================

    public JobAlertResponseDTO createAlert(
            String email,
            JobAlertRequestDTO request
    ) {
        Partner partner = getLoggedInPartner(email);

        validateRequest(request, true);

        JobAlert alert = new JobAlert();

        alert.setPartnerId(partner.getId());
        alert.setAlertName(request.getAlertName().trim());
        alert.setKeywords(clean(request.getKeywords()));
        alert.setLocation(clean(request.getLocation()));
        alert.setEmployeeType(clean(request.getEmployeeType()));
        alert.setExperienceRequired(
                clean(request.getExperienceRequired())
        );
        alert.setActive(true);

        JobAlert saved = jobAlertRepository.save(alert);

        return convertToResponse(saved);
    }

    // =====================================================
    // GET MY ALERTS
    // =====================================================

    @Transactional(readOnly = true)
    public List<JobAlertResponseDTO> getMyAlerts(String email) {

        Partner partner = getLoggedInPartner(email);

        return jobAlertRepository
                .findByPartnerIdOrderByCreatedAtDesc(partner.getId())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // UPDATE ALERT
    // =====================================================

    public JobAlertResponseDTO updateAlert(
            String email,
            Long alertId,
            JobAlertRequestDTO request
    ) {
        Partner partner = getLoggedInPartner(email);

        validateRequest(request, false);

        JobAlert alert = getOwnedAlert(alertId, partner.getId());

        if (request.getAlertName() != null) {
            if (request.getAlertName().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Alert name cannot be empty"
                );
            }
            alert.setAlertName(request.getAlertName().trim());
        }

        if (request.getKeywords() != null) {
            alert.setKeywords(clean(request.getKeywords()));
        }

        if (request.getLocation() != null) {
            alert.setLocation(clean(request.getLocation()));
        }

        if (request.getEmployeeType() != null) {
            alert.setEmployeeType(clean(request.getEmployeeType()));
        }

        if (request.getExperienceRequired() != null) {
            alert.setExperienceRequired(
                    clean(request.getExperienceRequired())
            );
        }

        return convertToResponse(jobAlertRepository.save(alert));
    }

    // =====================================================
    // ACTIVATE / DEACTIVATE ALERT
    // =====================================================

    public JobAlertResponseDTO toggleAlert(
            String email,
            Long alertId,
            Boolean active
    ) {
        Partner partner = getLoggedInPartner(email);

        if (active == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Active value is required"
            );
        }

        JobAlert alert = getOwnedAlert(alertId, partner.getId());

        alert.setActive(active);

        return convertToResponse(jobAlertRepository.save(alert));
    }

    // =====================================================
    // DELETE ALERT
    // =====================================================

    public void deleteAlert(String email, Long alertId) {

        Partner partner = getLoggedInPartner(email);

        JobAlert alert = getOwnedAlert(alertId, partner.getId());

        jobAlertRepository.delete(alert);
    }

    // =====================================================
    // GET MATCHING JOBS FOR ONE ALERT
    // =====================================================

    @Transactional(readOnly = true)
    public List<JobResponseDTO> getMatchingJobs(
            String email,
            Long alertId
    ) {
        Partner partner = getLoggedInPartner(email);

        JobAlert alert = getOwnedAlert(alertId, partner.getId());

        if (!Boolean.TRUE.equals(alert.getActive())) {
            return List.of();
        }

        return findMatchingJobs(alert);
    }

    // =====================================================
    // FIND MATCHING APPROVED JOBS
    // =====================================================

    private List<JobResponseDTO> findMatchingJobs(JobAlert alert) {

        return jobRepository.findByStatus(PartnerStatus.APPROVED)
                .stream()
                .filter(job -> matchesAlert(job, alert))
                .map(job -> jobService.getJobById(job.getJobId()))
                .collect(Collectors.toList());
    }

    // =====================================================
    // MATCHING CONDITIONS
    // =====================================================

    private boolean matchesAlert(Job job, JobAlert alert) {

        // Keywords: match at least one term in title,
        // description or required skills.
        if (!isBlank(alert.getKeywords())) {

            String searchableText = combine(
                    job.getJobTitle(),
                    job.getJobDescription(),
                    job.getSkillsRequired()
            );

            boolean keywordMatched = Arrays.stream(
                            alert.getKeywords().split(",")
                    )
                    .map(String::trim)
                    .filter(term -> !term.isEmpty())
                    .anyMatch(term ->
                            containsIgnoreCase(searchableText, term)
                    );

            if (!keywordMatched) {
                return false;
            }
        }

        // Location
        if (!isBlank(alert.getLocation())
                && !containsIgnoreCase(
                        job.getLocation(),
                        alert.getLocation()
                )) {
            return false;
        }

        // Employment type
        if (!isBlank(alert.getEmployeeType())
                && !containsIgnoreCase(
                        job.getEmployeeType(),
                        alert.getEmployeeType()
                )) {
            return false;
        }

        // Experience
        if (!isBlank(alert.getExperienceRequired())
                && !containsIgnoreCase(
                        job.getExperienceRequired(),
                        alert.getExperienceRequired()
                )) {
            return false;
        }

        return true;
    }

    // =====================================================
    // GET ALERT WITH OWNERSHIP CHECK
    // =====================================================

    private JobAlert getOwnedAlert(Long alertId, Long partnerId) {

        if (alertId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Alert ID is required"
            );
        }

        return jobAlertRepository
                .findByIdAndPartnerId(alertId, partnerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job alert not found"
                ));
    }

    // =====================================================
    // CONVERT ENTITY TO RESPONSE DTO
    // =====================================================

    private JobAlertResponseDTO convertToResponse(JobAlert alert) {

        JobAlertResponseDTO response = new JobAlertResponseDTO();

        response.setId(alert.getId());
        response.setAlertName(alert.getAlertName());
        response.setKeywords(alert.getKeywords());
        response.setLocation(alert.getLocation());
        response.setEmployeeType(alert.getEmployeeType());
        response.setExperienceRequired(
                alert.getExperienceRequired()
        );
        response.setActive(alert.getActive());
        response.setCreatedAt(alert.getCreatedAt());
        response.setUpdatedAt(alert.getUpdatedAt());

        if (Boolean.TRUE.equals(alert.getActive())) {
            response.setMatchingJobs(findMatchingJobs(alert));
        } else {
            response.setMatchingJobs(List.of());
        }

        return response;
    }

    // =====================================================
    // VALIDATION
    // =====================================================

    private void validateRequest(
            JobAlertRequestDTO request,
            boolean creating
    ) {
        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Alert details are required"
            );
        }

        if (creating) {
            if (isBlank(request.getAlertName())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Alert name is required"
                );
            }

            if (isBlank(request.getKeywords())
                    && isBlank(request.getLocation())
                    && isBlank(request.getEmployeeType())
                    && isBlank(request.getExperienceRequired())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Enter at least one matching preference"
                );
            }
        }
    }

    // =====================================================
    // STRING HELPERS
    // =====================================================

    private String clean(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean containsIgnoreCase(
            String source,
            String search
    ) {
        if (source == null || search == null) {
            return false;
        }

        return source.toLowerCase(Locale.ROOT)
                .contains(search.trim().toLowerCase(Locale.ROOT));
    }

    private String combine(String... values) {
        return Arrays.stream(values)
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.joining(" "));
    }
}
