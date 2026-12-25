
package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.JobAlertRequestDTO;
import com.certed.trainerbackend.dto.JobAlertResponseDTO;
import com.certed.trainerbackend.dto.JobResponseDTO;
import com.certed.trainerbackend.service.JobAlertService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/partner/job-alerts")
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://localhost:5173"
})
public class JobAlertController {

    private final JobAlertService jobAlertService;

    public JobAlertController(JobAlertService jobAlertService) {
        this.jobAlertService = jobAlertService;
    }

    // =====================================================
    // GET MY ALERTS
    // =====================================================

    @GetMapping
    public ResponseEntity<List<JobAlertResponseDTO>> getMyAlerts(
            Principal principal
    ) {
        return ResponseEntity.ok(
                jobAlertService.getMyAlerts(principal.getName())
        );
    }

    // =====================================================
    // CREATE ALERT
    // =====================================================

    @PostMapping
    public ResponseEntity<JobAlertResponseDTO> createAlert(
            Principal principal,
            @RequestBody JobAlertRequestDTO request
    ) {
        JobAlertResponseDTO response =
                jobAlertService.createAlert(
                        principal.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =====================================================
    // UPDATE ALERT
    // =====================================================

    @PutMapping("/{alertId}")
    public ResponseEntity<JobAlertResponseDTO> updateAlert(
            Principal principal,
            @PathVariable Long alertId,
            @RequestBody JobAlertRequestDTO request
    ) {
        return ResponseEntity.ok(
                jobAlertService.updateAlert(
                        principal.getName(),
                        alertId,
                        request
                )
        );
    }

    // =====================================================
    // ACTIVATE / DEACTIVATE ALERT
    // =====================================================

    @PatchMapping("/{alertId}/toggle")
    public ResponseEntity<JobAlertResponseDTO> toggleAlert(
            Principal principal,
            @PathVariable Long alertId,
            @RequestParam Boolean active
    ) {
        return ResponseEntity.ok(
                jobAlertService.toggleAlert(
                        principal.getName(),
                        alertId,
                        active
                )
        );
    }

    // =====================================================
    // DELETE ALERT
    // =====================================================

    @DeleteMapping("/{alertId}")
    public ResponseEntity<Map<String, String>> deleteAlert(
            Principal principal,
            @PathVariable Long alertId
    ) {
        jobAlertService.deleteAlert(
                principal.getName(),
                alertId
        );

        return ResponseEntity.ok(
                Map.of("message", "Job alert deleted successfully")
        );
    }

    // =====================================================
    // GET MATCHING JOBS
    // =====================================================

    @GetMapping("/{alertId}/matches")
    public ResponseEntity<List<JobResponseDTO>> getMatchingJobs(
            Principal principal,
            @PathVariable Long alertId
    ) {
        return ResponseEntity.ok(
                jobAlertService.getMatchingJobs(
                        principal.getName(),
                        alertId
                )
        );
    }
}
