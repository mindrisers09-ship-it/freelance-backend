
package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.AdminInvitationResponse;
import com.certed.trainerbackend.entity.Employee;

import org.springframework.security.access.AccessDeniedException;
import com.certed.trainerbackend.entity.Job;
import com.certed.trainerbackend.entity.JobInvitation;
import com.certed.trainerbackend.entity.Partner;
import com.certed.trainerbackend.entity.Trainer;
import com.certed.trainerbackend.repository.JobInvitationRepository;
import com.certed.trainerbackend.repository.JobRepository;
import com.certed.trainerbackend.repository.PartnerRepository;
import com.certed.trainerbackend.repository.UserRepository;
import com.certed.trainerbackend.service.EmployeeService;
import com.certed.trainerbackend.service.TrainerService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/invitations")
@CrossOrigin(origins = "*")
public class AdminInvitationController {

    private static final String REQUIRED_PERMISSION =
            "/partner-job-requests";

    private final JobInvitationRepository jobInvitationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final PartnerRepository partnerRepository;
    private final TrainerService trainerService;
    private final EmployeeService employeeService;

    public AdminInvitationController(
            JobInvitationRepository jobInvitationRepository,
            JobRepository jobRepository,
            UserRepository userRepository,
            PartnerRepository partnerRepository,
            TrainerService trainerService,
            EmployeeService employeeService) {

        this.jobInvitationRepository = jobInvitationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.partnerRepository = partnerRepository;
        this.trainerService = trainerService;
        this.employeeService = employeeService;
    }

  private void checkInvitationPermission(
        Authentication authentication) {

    if (authentication == null
            || !authentication.isAuthenticated()) {
        throw new AccessDeniedException("Authentication required.");
    }

    boolean isAdmin = authentication.getAuthorities()
            .stream()
            .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));

    if (isAdmin) {
        return;
    }

    Employee employee = employeeService
            .getEmployeeByEmail(authentication.getName())
            .orElse(null);

    if (employee == null
            || employee.getPermissions() == null
            || !employee.getPermissions()
                    .contains("/partner-job-requests")) {

        throw new AccessDeniedException(
                "You do not have permission to view invitations.");
    }
}
    // Get all invitations
    @GetMapping
    public ResponseEntity<List<AdminInvitationResponse>>
            getAllInvitations(Authentication authentication) {

        checkInvitationPermission(authentication);

        List<JobInvitation> invitations =
                jobInvitationRepository.findAllByOrderByCreatedAtDesc();

        return ResponseEntity.ok(buildResponses(invitations));
    }

    // Get pending invitations
    @GetMapping("/pending")
    public ResponseEntity<List<AdminInvitationResponse>>
            getPendingInvitations(Authentication authentication) {

        checkInvitationPermission(authentication);

        List<JobInvitation> invitations =
                jobInvitationRepository
                        .findByStatusOrderByCreatedAtDesc("PENDING");

        return ResponseEntity.ok(buildResponses(invitations));
    }

    // Convert invitation entities into readable responses
    private List<AdminInvitationResponse> buildResponses(
            List<JobInvitation> invitations) {

        return invitations.stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());
    }

    private AdminInvitationResponse buildResponse(
            JobInvitation invitation) {

        AdminInvitationResponse response =
                new AdminInvitationResponse();

        response.setId(invitation.getId());
        response.setJobId(invitation.getJobId());
        response.setTrainerId(invitation.getTrainerId());
        response.setTrainerUserId(invitation.getTrainerUserId());
        response.setPartnerUserId(invitation.getPartnerUserId());
        response.setInvitationMessage(invitation.getInvitationMessage());
        response.setStatus(invitation.getStatus());
        response.setCreatedAt(invitation.getCreatedAt());

        // Job details
        if (invitation.getJobId() != null) {
            jobRepository.findById(invitation.getJobId())
                    .ifPresent(job -> {
                        response.setJobTitle(job.getJobTitle());
                        response.setJobLocation(job.getLocation());
                    });
        }

        // Trainer account details
        if (invitation.getTrainerUserId() != null) {
            userRepository.findById(invitation.getTrainerUserId())
                    .ifPresent(user -> {
                        response.setTrainerName(user.getFullName());
                        response.setTrainerEmail(user.getEmail());
                    });
        }

        // Trainer profile details
        if (invitation.getTrainerId() != null) {
            Trainer trainer =
                    trainerService.getTrainerById(
                            invitation.getTrainerId());

            if (trainer != null) {
                if (trainer.getName() != null
                        && !trainer.getName().isBlank()) {
                    response.setTrainerName(trainer.getName());
                }

                if (trainer.getEmail() != null
                        && !trainer.getEmail().isBlank()) {
                    response.setTrainerEmail(trainer.getEmail());
                }

                response.setTrainerCity(trainer.getCity());
            }
        }

        // Partner account and company details
        if (invitation.getPartnerUserId() != null) {
            userRepository.findById(invitation.getPartnerUserId())
                    .ifPresent(user -> {
                        response.setPartnerName(user.getFullName());

                        if (user.getEmail() != null
                                && !user.getEmail().isBlank()) {

                            partnerRepository
                                    .findByEmailIgnoreCase(user.getEmail())
                                    .ifPresent(partner -> {
                                        response.setCompanyName(
                                                partner.getCompanyName());

                                        response.setCompanyType(
                                                partner.getCompanyType());

                                        if (partner.getName() != null
                                                && !partner.getName().isBlank()) {
                                            response.setPartnerName(
                                                    partner.getName());
                                        }
                                    });
                        }
                    });
        }

        return response;
    }
}
