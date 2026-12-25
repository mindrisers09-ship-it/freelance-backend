package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.JobRequestDTO;
import com.certed.trainerbackend.dto.JobResponseDTO;
import com.certed.trainerbackend.entity.PartnerStatus;
import com.certed.trainerbackend.service.JobService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // =====================================================
    // CREATE JOB
    // =====================================================

    @PostMapping
    public ResponseEntity<JobResponseDTO> createJob(
            @RequestBody JobRequestDTO request
    ) {

        JobResponseDTO response =
                jobService.createJob(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =====================================================
    // GET ALL JOBS
    // =====================================================

    @GetMapping
    public ResponseEntity<List<JobResponseDTO>> getAllJobs() {

        return ResponseEntity.ok(
                jobService.getAllJobs()
        );
    }

    // =====================================================
    // GET JOB BY ID
    // =====================================================

    @GetMapping("/{jobId}")
    public ResponseEntity<JobResponseDTO> getJobById(
            @PathVariable Long jobId
    ) {

        return ResponseEntity.ok(
                jobService.getJobById(jobId)
        );
    }

    // =====================================================
    // GET JOBS BY PARTNER
    // =====================================================

    @GetMapping("/partner/{partnerId}")
    public ResponseEntity<List<JobResponseDTO>> getJobsByPartner(
            @PathVariable Long partnerId
    ) {

        return ResponseEntity.ok(
                jobService.getJobsByPartner(partnerId)
        );
    }

    // =====================================================
    // SEARCH BY LOCATION
    // =====================================================

    @GetMapping("/location/{location}")
    public ResponseEntity<List<JobResponseDTO>> getJobsByLocation(
            @PathVariable String location
    ) {

        return ResponseEntity.ok(
                jobService.getJobsByLocation(location)
        );
    }

    // =====================================================
    // SEARCH BY TITLE
    // =====================================================

    @GetMapping("/search")
    public ResponseEntity<List<JobResponseDTO>> searchJobs(
            @RequestParam String title
    ) {

        return ResponseEntity.ok(
                jobService.searchJobs(title)
        );
    }

    // =====================================================
    // GET BY STATUS
    // =====================================================

    @GetMapping("/status/{status}")
    public ResponseEntity<List<JobResponseDTO>> getJobsByStatus(
            @PathVariable PartnerStatus status
    ) {

        return ResponseEntity.ok(
                jobService.getJobsByStatus(status)
        );
    }

    // =====================================================
    // UPDATE COMPLETE JOB
    // PUT /api/jobs/{jobId}
    // =====================================================

   

    // =====================================================
    // UPDATE JOB STATUS
    // PATCH /api/jobs/{jobId}/status
    // =====================================================

    // =====================================================
// UPDATE COMPLETE JOB
// PUT /api/jobs/{jobId}
// =====================================================

@PutMapping("/{jobId}")
public ResponseEntity<JobResponseDTO> updateJob(
        @PathVariable Long jobId,
        @RequestBody JobRequestDTO request,
        Authentication authentication
) {
    boolean isAdmin = authentication.getAuthorities()
            .stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

    JobResponseDTO response = jobService.updateJob(
            jobId,
            request,
            authentication.getName(),
            isAdmin
    );

    return ResponseEntity.ok(response);
}

// =====================================================
// UPDATE JOB STATUS
// PATCH /api/jobs/{jobId}/status
// =====================================================

@PatchMapping("/{jobId}/status")
public ResponseEntity<JobResponseDTO> updateJobStatus(
        @PathVariable Long jobId,
        @RequestBody JobRequestDTO request,
        Authentication authentication
) {
    boolean isAdmin = authentication.getAuthorities()
            .stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

    JobResponseDTO response = jobService.updateJobStatus(
            jobId,
            request.getStatus(),
            authentication.getName(),
            isAdmin
    );

    return ResponseEntity.ok(response);
}
    // =====================================================
    // DELETE JOB
    // DELETE /api/jobs/{jobId}
    // =====================================================

    @DeleteMapping("/{jobId}")
    public ResponseEntity<String> deleteJob(
            @PathVariable Long jobId
    ) {

        jobService.deleteJob(jobId);

        return ResponseEntity.ok(
                "Job deleted successfully"
        );
    }
}