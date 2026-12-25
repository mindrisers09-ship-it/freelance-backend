
package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.InterviewInviteRequestDTO;
import com.certed.trainerbackend.dto.JobApplicationRequestDTO;
import com.certed.trainerbackend.dto.JobApplicationResponseDTO;
import com.certed.trainerbackend.repository.JobApplicationRepository;
import com.certed.trainerbackend.service.JobApplicationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/job-applications")
@CrossOrigin(origins = "*")
public class JobApplicationController {

    private final JobApplicationService applicationService;
    private final JobApplicationRepository jobApplicationRepository;

    public JobApplicationController(
            JobApplicationService applicationService,
            JobApplicationRepository jobApplicationRepository
    ) {
        this.applicationService = applicationService;
        this.jobApplicationRepository = jobApplicationRepository;
    }

    // =====================================================
    // PARTNER - SEND INTERVIEW INVITATION
    // POST /api/job-applications/{applicationId}/interview-invite
    // =====================================================

    @PostMapping("/{applicationId}/interview-invite")
    public ResponseEntity<JobApplicationResponseDTO> sendInterviewInvitation(
            @PathVariable Long applicationId,
            @RequestBody InterviewInviteRequestDTO request
    ) {
        return ResponseEntity.ok(
                applicationService.sendInterviewInvitation(
                        applicationId,
                        request
                )
        );
    }


    @PatchMapping("/{applicationId}/interview-response")
public ResponseEntity<JobApplicationResponseDTO> respondToInterview(

        @PathVariable Long applicationId,

        @RequestParam Long trainerId,

        @RequestParam String response

) {

    JobApplicationResponseDTO result =
            applicationService.respondToInterview(
                    applicationId,
                    trainerId,
                    response
            );

    return ResponseEntity.ok(result);
}

    // =====================================================
    // CHECK WHETHER TRAINER HAS ALREADY APPLIED
    // GET /api/job-applications/check?jobId=1&trainerId=5
    // =====================================================

    @GetMapping("/check")
    public ResponseEntity<Map<String, Boolean>> checkApplication(
            @RequestParam Long jobId,
            @RequestParam Long trainerId
    ) {
        boolean applied =
                jobApplicationRepository.existsByJobIdAndTrainerId(
                        jobId,
                        trainerId
                );

        return ResponseEntity.ok(Map.of("applied", applied));
    }

    // =====================================================
    // TRAINER - APPLY FOR JOB
    // POST /api/job-applications
    // =====================================================

    @PostMapping
    public ResponseEntity<JobApplicationResponseDTO> applyForJob(
            @RequestBody JobApplicationRequestDTO request
    ) {
        JobApplicationResponseDTO response =
                applicationService.applyForJob(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =====================================================
    // ADMIN - GET ALL APPLICATIONS
    // GET /api/job-applications
    // =====================================================

    @GetMapping
    public ResponseEntity<List<JobApplicationResponseDTO>> getAllApplications() {
        return ResponseEntity.ok(
                applicationService.getAllApplications()
        );
    }

    // =====================================================
    // GET APPLICATION BY ID
    // GET /api/job-applications/{applicationId}
    // =====================================================

    @GetMapping("/{applicationId}")
    public ResponseEntity<JobApplicationResponseDTO> getApplicationById(
            @PathVariable Long applicationId
    ) {
        return ResponseEntity.ok(
                applicationService.getApplicationById(applicationId)
        );
    }

    // =====================================================
    // TRAINER - GET OWN APPLICATIONS
    // GET /api/job-applications/trainer/{trainerId}
    // =====================================================

    @GetMapping("/trainer/{trainerId}")
    public ResponseEntity<List<JobApplicationResponseDTO>> getApplicationsByTrainer(
            @PathVariable Long trainerId
    ) {
        return ResponseEntity.ok(
                applicationService.getApplicationsByTrainer(trainerId)
        );
    }

    // =====================================================
    // PARTNER - GET ALL APPLICATIONS
    // GET /api/job-applications/partner/{partnerId}
    // =====================================================

    @GetMapping("/partner/{partnerId}")
    public ResponseEntity<List<JobApplicationResponseDTO>> getApplicationsByPartner(
            @PathVariable Long partnerId
    ) {
        return ResponseEntity.ok(
                applicationService.getApplicationsByPartner(partnerId)
        );
    }

    // =====================================================
    // PARTNER - GET APPLICATIONS FOR A SPECIFIC JOB
    // GET /api/job-applications/partner/{partnerId}/job/{jobId}
    // =====================================================

    @GetMapping("/partner/{partnerId}/job/{jobId}")
    public ResponseEntity<List<JobApplicationResponseDTO>> getApplicationsByPartnerAndJob(
            @PathVariable Long partnerId,
            @PathVariable Long jobId
    ) {
        return ResponseEntity.ok(
                applicationService.getApplicationsByPartnerAndJob(
                        partnerId,
                        jobId
                )
        );
    }

    // =====================================================
    // GET APPLICATIONS FOR A SPECIFIC JOB
    // GET /api/job-applications/job/{jobId}
    // =====================================================

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<JobApplicationResponseDTO>> getApplicationsByJob(
            @PathVariable Long jobId
    ) {
        return ResponseEntity.ok(
                applicationService.getApplicationsByJob(jobId)
        );
    }

    // =====================================================
    // UPDATE APPLICATION STATUS
    // PATCH /api/job-applications/{applicationId}/status
    // =====================================================

    @PatchMapping("/{applicationId}/status")
    public ResponseEntity<JobApplicationResponseDTO> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestBody JobApplicationRequestDTO request
    ) {
        JobApplicationResponseDTO response =
                applicationService.updateApplicationStatus(
                        applicationId,
                        request.getApplicationStatus(),
                        request.getRemarks()
                );

        return ResponseEntity.ok(response);
    }

    // =====================================================
    // TRAINER - WITHDRAW APPLICATION
    // PATCH /api/job-applications/{applicationId}/withdraw?trainerId=5
    // =====================================================

    @PatchMapping("/{applicationId}/withdraw")
    public ResponseEntity<JobApplicationResponseDTO> withdrawApplication(
            @PathVariable Long applicationId,
            @RequestParam Long trainerId
    ) {
        return ResponseEntity.ok(
                applicationService.withdrawApplication(
                        applicationId,
                        trainerId
                )
        );
    }
}
