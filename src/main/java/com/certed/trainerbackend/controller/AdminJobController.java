
package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.entity.Job;
import com.certed.trainerbackend.repository.JobRepository;

import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/jobs")
@CrossOrigin(origins = {
    "http://localhost:3000",
    "https://freelance.certedtechnologies.com"
})
public class AdminJobController {

    private final JobRepository jobRepository;

    public AdminJobController(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @GetMapping("/recent")
    public ResponseEntity<List<Job>> getRecentJobs() {

        List<Job> jobs = jobRepository.findAll(
            Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("jobId")
            )
        );

        return ResponseEntity.ok(jobs);
    }
}
