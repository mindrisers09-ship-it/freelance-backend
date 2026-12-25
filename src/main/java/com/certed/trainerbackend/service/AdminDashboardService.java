
package com.certed.trainerbackend.service;

import com.certed.trainerbackend.repository.TrainerRepository;
import com.certed.trainerbackend.repository.PartnerRepository;
import com.certed.trainerbackend.repository.EmployeeRepository;
import com.certed.trainerbackend.repository.JobRepository;
import com.certed.trainerbackend.repository.UserRepository;
import com.certed.trainerbackend.repository.JobApplicationRepository;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AdminDashboardService {

    private final TrainerRepository trainerRepository;
    private final PartnerRepository partnerRepository;
    private final EmployeeRepository employeeRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final JobApplicationRepository jobApplicationRepository;

    public AdminDashboardService(
            TrainerRepository trainerRepository,
            PartnerRepository partnerRepository,
            EmployeeRepository employeeRepository,
            JobRepository jobRepository,
            UserRepository userRepository,
            JobApplicationRepository jobApplicationRepository
    ) {
        this.trainerRepository = trainerRepository;
        this.partnerRepository = partnerRepository;
        this.employeeRepository = employeeRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.jobApplicationRepository = jobApplicationRepository;
    }

    public Map<String, Long> getDashboardSummary() {

        Map<String, Long> summary = new LinkedHashMap<>();

        summary.put("totalTrainers", trainerRepository.count());
        summary.put("totalPartners", partnerRepository.count());
        summary.put("totalEmployees", employeeRepository.count());
        summary.put("totalJobs", jobRepository.count());
        summary.put("totalUsers", userRepository.count());
        summary.put("totalApplications", jobApplicationRepository.count());

        return summary;
    }
}
