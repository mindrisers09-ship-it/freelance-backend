package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.InterviewRequestDTO;
import com.certed.trainerbackend.dto.InterviewResponseDTO;
import com.certed.trainerbackend.entity.InterviewStatus;
import com.certed.trainerbackend.service.InterviewService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
@CrossOrigin(origins = "*")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(
            InterviewService interviewService
    ) {
        this.interviewService = interviewService;
    }

    // =====================================================
    // GET ALL
    // =====================================================

    @GetMapping
    public ResponseEntity<List<InterviewResponseDTO>>
    getAllInterviews() {

        return ResponseEntity.ok(
                interviewService.getAllInterviews()
        );
    }

    // =====================================================
    // GET BY ID
    // =====================================================

    @GetMapping("/{interviewId}")
    public ResponseEntity<InterviewResponseDTO>
    getInterviewById(
            @PathVariable Long interviewId
    ) {

        return ResponseEntity.ok(
                interviewService.getInterviewById(
                        interviewId
                )
        );
    }

    // =====================================================
    // TRAINER
    // =====================================================

    @GetMapping("/trainer/{trainerId}")
    public ResponseEntity<List<InterviewResponseDTO>>
    getTrainerInterviews(
            @PathVariable Long trainerId
    ) {

        return ResponseEntity.ok(
                interviewService.getTrainerInterviews(
                        trainerId
                )
        );
    }

    // =====================================================
    // PARTNER
    // =====================================================

    @GetMapping("/partner/{partnerId}")
    public ResponseEntity<List<InterviewResponseDTO>>
    getPartnerInterviews(
            @PathVariable Long partnerId
    ) {

        return ResponseEntity.ok(
                interviewService.getPartnerInterviews(
                        partnerId
                )
        );
    }

    // =====================================================
    // JOB
    // =====================================================

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<InterviewResponseDTO>>
    getJobInterviews(
            @PathVariable Long jobId
    ) {

        return ResponseEntity.ok(
                interviewService.getJobInterviews(
                        jobId
                )
        );
    }

    // =====================================================
    // UPDATE INTERVIEW
    // =====================================================

    @PutMapping("/{interviewId}")
    public ResponseEntity<InterviewResponseDTO>
    updateInterview(
            @PathVariable Long interviewId,
            @RequestBody InterviewRequestDTO request
    ) {

        return ResponseEntity.ok(
                interviewService.updateInterview(
                        interviewId,
                        request
                )
        );
    }

    // =====================================================
    // CANCEL / DEACTIVATE
    // =====================================================

    @PatchMapping("/{interviewId}/deactivate")
    public ResponseEntity<String>
    deactivateInterview(
            @PathVariable Long interviewId
    ) {

        interviewService.deactivateInterview(
                interviewId
        );

        return ResponseEntity.ok(
                "Interview cancelled successfully"
        );
    }
}