
package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.JobRequestDTO;
import com.certed.trainerbackend.dto.JobResponseDTO;
import com.certed.trainerbackend.entity.Job;
import java.util.Objects;
import com.certed.trainerbackend.repository.JobApplicationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.certed.trainerbackend.entity.Partner;
import com.certed.trainerbackend.entity.PartnerStatus;
import com.certed.trainerbackend.entity.SubscriptionPurchase;
import com.certed.trainerbackend.entity.User;
import com.certed.trainerbackend.repository.JobRepository;
import com.certed.trainerbackend.repository.PartnerRepository;
import com.certed.trainerbackend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class JobService {

    private final JobRepository jobRepository;
    private final PartnerRepository partnerRepository;
    private final UserRepository userRepository;
    private final SubscriptionUsageService subscriptionUsageService;
    

   public JobService(
        JobRepository jobRepository,
        PartnerRepository partnerRepository,
        UserRepository userRepository,
        SubscriptionUsageService subscriptionUsageService,
        JobApplicationRepository jobApplicationRepository
) {
    this.jobRepository = jobRepository;
    this.partnerRepository = partnerRepository;
    this.userRepository = userRepository;
    this.subscriptionUsageService = subscriptionUsageService;
    this.jobApplicationRepository = jobApplicationRepository;
}
    private User getAuthenticatedUser(String email) {

    if (email == null || email.isBlank()) {
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "User is not authenticated"
        );
    }

    return userRepository.findByEmail(email.trim())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authenticated user not found"
            ));
}

private final JobApplicationRepository jobApplicationRepository;

    // =====================================================
    // CREATE JOB
    // =====================================================

public JobResponseDTO createJob(JobRequestDTO request) {

    System.out.println("========================================");
    System.out.println("CREATE JOB SERVICE STARTED");
    System.out.println("========================================");

    validateRequest(request);

    // 1. Verify user
    User user = getUser(request.getPostedBy());

    System.out.println("USER FOUND: " + user.getId());

    // 2. Verify partner
    Partner partner = getPartnerByUserEmail(user.getEmail());

    System.out.println("PARTNER FOUND: " + partner.getId());
    System.out.println("COMPANY: " + partner.getCompanyName());

    // 3. Prepare job
    Job job = new Job();

    // job.posted_by stores users.id, not partners.id
    job.setPostedBy(user.getId());

    job.setJobTitle(request.getJobTitle().trim());
    job.setJobDescription(cleanString(request.getJobDescription()));
    job.setLocation(request.getLocation().trim());
    job.setEmployeeType(cleanString(request.getEmployeeType()));
    job.setExperienceRequired(
            cleanString(request.getExperienceRequired())
    );
    job.setSalaryMin(request.getSalaryMin());
    job.setSalaryMax(request.getSalaryMax());
    job.setSkillsRequired(
            cleanString(request.getSkillsRequired())
    );
    job.setVacancy(request.getVacancy());
    job.setCreatedAt(LocalDateTime.now());
    job.setApplicationDeadline(request.getApplicationDeadline());

    // Every newly created job starts as PENDING
    job.setStatus(PartnerStatus.PENDING);
    job.setApplicationCount(0);

    // 4. Lock and increment JOB_POST usage
    // This must happen inside the same transaction as job creation.
    // If the limit is reached, this throws and no job is saved.
    subscriptionUsageService.incrementUsage(
            user.getId(),
            SubscriptionPurchase.UserType.PARTNER,
            "JOB_POST"
    );

    System.out.println("----------------------------------------");
    System.out.println("JOB_POST USAGE RESERVED");
    System.out.println("USER ID: " + user.getId());
    System.out.println("FEATURE: JOB_POST");
    System.out.println("----------------------------------------");

    // 5. Save the job
    // If saving fails, the usage increment rolls back with this transaction.
    Job savedJob = jobRepository.saveAndFlush(job);

    System.out.println("========================================");
    System.out.println("JOB CREATED SUCCESSFULLY");
    System.out.println("JOB ID: " + savedJob.getJobId());
    System.out.println("POSTED BY USER ID: " + savedJob.getPostedBy());
    System.out.println("STATUS: " + savedJob.getStatus());
    System.out.println(
            "APPLICATION COUNT: " + savedJob.getApplicationCount()
    );
    System.out.println("========================================");

    return convertToResponse(savedJob);
}


    // =====================================================
    // GET ALL JOBS
    // =====================================================

    @Transactional(readOnly = true)
    public List<JobResponseDTO> getAllJobs() {

        return jobRepository
                .findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // GET JOB BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public JobResponseDTO getJobById(Long jobId) {

        if (jobId == null) {

            throw new RuntimeException(
                    "Job ID is required"
            );
        }

        Job job =
                jobRepository
                        .findById(jobId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Job not found with ID: " + jobId
                                )
                        );

        return convertToResponse(job);
    }

    // =====================================================
    // GET JOBS BY PARTNER
    // =====================================================

    @Transactional(readOnly = true)
    public List<JobResponseDTO> getJobsByPartner(Long userId) {

        if (userId == null) {

            throw new RuntimeException(
                    "User ID is required"
            );
        }

        User user = getUser(userId);

        /*
         * Verify that this user belongs to a partner.
         */
        getPartnerByUserEmail(user.getEmail());

        /*
         * job.posted_by contains USER ID.
         */
        return jobRepository
                .findByPostedBy(user.getId())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // UPDATE JOB
    // =====================================================

   
public JobResponseDTO updateJob(
        Long jobId,
        JobRequestDTO request,
        String authenticatedEmail,
        boolean isAdmin
) {

    if (jobId == null) {
        throw new RuntimeException("Job ID is required");
    }

    if (request == null) {
        throw new RuntimeException("Job request cannot be null");
    }

    Job job = jobRepository.findById(jobId)
            .orElseThrow(() ->
                    new RuntimeException("Job not found with ID: " + jobId)
            );

    // Identify logged-in user
    User loggedInUser = getAuthenticatedUser(authenticatedEmail);

    // Partner can update only their own job
    if (!isAdmin &&
            !java.util.Objects.equals(
                    job.getPostedBy(),
                    loggedInUser.getId()
            )) {

        throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.FORBIDDEN,
                "You are not allowed to update this job"
        );
    }

    // Do not allow status changes through PUT
    if (request.getStatus() != null) {
        throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.FORBIDDEN,
                "Please use the job status update endpoint"
        );
    }

    // TITLE
    if (request.getJobTitle() != null &&
            !request.getJobTitle().trim().isEmpty()) {
        job.setJobTitle(request.getJobTitle().trim());
    }

    // DESCRIPTION
    if (request.getJobDescription() != null) {
        job.setJobDescription(cleanString(request.getJobDescription()));
    }

    // LOCATION
    if (request.getLocation() != null &&
            !request.getLocation().trim().isEmpty()) {
        job.setLocation(request.getLocation().trim());
    }

    // EMPLOYEE TYPE
    if (request.getEmployeeType() != null) {
        job.setEmployeeType(cleanString(request.getEmployeeType()));
    }

    // EXPERIENCE
    if (request.getExperienceRequired() != null) {
        job.setExperienceRequired(
                cleanString(request.getExperienceRequired())
        );
    }

    // SALARY MIN
    if (request.getSalaryMin() != null) {
        job.setSalaryMin(request.getSalaryMin());
    }

    // SALARY MAX
    if (request.getSalaryMax() != null) {
        job.setSalaryMax(request.getSalaryMax());
    }

    // SKILLS
    if (request.getSkillsRequired() != null) {
        job.setSkillsRequired(cleanString(request.getSkillsRequired()));
    }

    // VACANCY
    if (request.getVacancy() != null) {
        if (request.getVacancy() <= 0) {
            throw new RuntimeException(
                    "Vacancy must be greater than zero"
            );
        }
        job.setVacancy(request.getVacancy());
    }

    // DEADLINE
    if (request.getApplicationDeadline() != null) {
        job.setApplicationDeadline(request.getApplicationDeadline());
    }

    // SAVE
    Job updatedJob = jobRepository.saveAndFlush(job);

    return convertToResponse(updatedJob);
}

    // =====================================================
    // UPDATE JOB STATUS
    // =====================================================

   
public JobResponseDTO updateJobStatus(
        Long jobId,
        PartnerStatus status,
        String authenticatedEmail,
        boolean isAdmin
) {

    if (jobId == null) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Job ID is required"
        );
    }

    if (status == null) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Status cannot be null"
        );
    }

    // Verify authenticated user
    User loggedInUser = getAuthenticatedUser(authenticatedEmail);

    // Only administrators can change job approval status.
    if (!isAdmin) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only administrators can update job status"
        );
    }

    Job job = jobRepository.findById(jobId)
            .orElseThrow(() ->
                    new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Job not found with ID: " + jobId
                    )
            );

    job.setStatus(status);

    Job updatedJob = jobRepository.saveAndFlush(job);

    return convertToResponse(updatedJob);
}

    // =====================================================
    // DELETE JOB
    // =====================================================

    public void deleteJob(Long jobId) {

        if (jobId == null) {

            throw new RuntimeException(
                    "Job ID is required"
            );
        }

        if (!jobRepository.existsById(jobId)) {

            throw new RuntimeException(
                    "Job not found with ID: " + jobId
            );
        }

        jobRepository.deleteById(jobId);
    }

    // =====================================================
    // SEARCH BY LOCATION
    // =====================================================

    @Transactional(readOnly = true)
    public List<JobResponseDTO> getJobsByLocation(
            String location
    ) {

        if (location == null ||
                location.trim().isEmpty()) {

            return getAllJobs();
        }

        return jobRepository
                .findByLocationIgnoreCase(
                        location.trim()
                )
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // SEARCH BY TITLE
    // =====================================================

    @Transactional(readOnly = true)
    public List<JobResponseDTO> searchJobs(
            String title
    ) {

        if (title == null ||
                title.trim().isEmpty()) {

            return getAllJobs();
        }

        return jobRepository
                .findByJobTitleContainingIgnoreCase(
                        title.trim()
                )
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // GET JOBS BY STATUS
    // =====================================================

    @Transactional(readOnly = true)
    public List<JobResponseDTO> getJobsByStatus(
            PartnerStatus status
    ) {

        if (status == null) {

            return getAllJobs();
        }

        return jobRepository
                .findByStatus(status)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // VALIDATE REQUEST
    // =====================================================

    private void validateRequest(
            JobRequestDTO request
    ) {

        if (request == null) {

            throw new RuntimeException(
                    "Job request cannot be null"
            );
        }

        // -------------------------------------------------
        // USER ID
        // -------------------------------------------------

        if (request.getPostedBy() == null) {

            throw new RuntimeException(
                    "User ID is required"
            );
        }

        // -------------------------------------------------
        // JOB TITLE
        // -------------------------------------------------

        if (request.getJobTitle() == null ||
                request.getJobTitle().trim().isEmpty()) {

            throw new RuntimeException(
                    "Job title is required"
            );
        }

        // -------------------------------------------------
        // LOCATION
        // -------------------------------------------------

        if (request.getLocation() == null ||
                request.getLocation().trim().isEmpty()) {

            throw new RuntimeException(
                    "Job location is required"
            );
        }

        // -------------------------------------------------
        // SALARY
        // -------------------------------------------------

        if (request.getSalaryMin() != null &&
                request.getSalaryMax() != null) {

            if (request.getSalaryMin().compareTo(
                    request.getSalaryMax()
            ) > 0) {

                throw new RuntimeException(
                        "Minimum salary cannot be greater than maximum salary"
                );
            }
        }

        // -------------------------------------------------
        // VACANCY
        // -------------------------------------------------

        if (request.getVacancy() != null &&
                request.getVacancy() <= 0) {

            throw new RuntimeException(
                    "Vacancy must be greater than zero"
            );
        }
    }

    // =====================================================
    // GET USER
    // =====================================================

    private User getUser(Long userId) {

        return userRepository
                .findById(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with ID: " + userId
                        )
                );
    }

    // =====================================================
    // GET PARTNER BY USER EMAIL
    // =====================================================

    private Partner getPartnerByUserEmail(
            String email
    ) {

        if (email == null ||
                email.trim().isEmpty()) {

            throw new RuntimeException(
                    "User email not found"
            );
        }

        String cleanEmail =
                email.trim();

        return partnerRepository
                .findByEmail(cleanEmail)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Partner not found with email: "
                                        + cleanEmail
                        )
                );
    }

    // =====================================================
    // CLEAN STRING
    // =====================================================

    private String cleanString(String value) {

        if (value == null) {
            return null;
        }

        String cleaned =
                value.trim();

        if (cleaned.isEmpty()) {
            return null;
        }

        return cleaned;
    }

    // =====================================================
    // CONVERT ENTITY -> RESPONSE DTO
    // =====================================================

    private JobResponseDTO convertToResponse(Job job) {

        JobResponseDTO response =
                new JobResponseDTO();

        // -------------------------------------------------
        // JOB ID
        // -------------------------------------------------

        response.setJobId(
                job.getJobId()
        );

        // -------------------------------------------------
        // POSTED BY
        // -------------------------------------------------

        response.setPostedBy(
                job.getPostedBy()
        );

        // -------------------------------------------------
        // COMPANY NAME
        // -------------------------------------------------

        if (job.getPostedBy() != null) {

            userRepository
                    .findById(
                            job.getPostedBy()
                    )
                    .ifPresent(user -> {

                        if (user.getEmail() != null &&
                                !user.getEmail()
                                        .trim()
                                        .isEmpty()) {

                            partnerRepository
                                    .findByEmail(
                                            user.getEmail().trim()
                                    )
                                    .ifPresent(
                                            partner ->
                                                    response.setCompanyName(
                                                            partner.getCompanyName()
                                                    )
                                    );
                        }
                    });
        }

        // -------------------------------------------------
        // JOB DATA
        // -------------------------------------------------

        response.setJobTitle(
                job.getJobTitle()
        );

        response.setJobDescription(
                job.getJobDescription()
        );

        response.setLocation(
                job.getLocation()
        );

        response.setEmployeeType(
                job.getEmployeeType()
        );

        response.setExperienceRequired(
                job.getExperienceRequired()
        );

        response.setSalaryMin(
                job.getSalaryMin()
        );

        response.setSalaryMax(
                job.getSalaryMax()
        );

        response.setSkillsRequired(
                job.getSkillsRequired()
        );

        response.setVacancy(
                job.getVacancy()
        );

        response.setApplicationDeadline(
                job.getApplicationDeadline()
        );

        response.setCreatedAt(
                job.getCreatedAt()
        );

        response.setStatus(
                job.getStatus()
        );

        // -------------------------------------------------
        // APPLICATION COUNT
        // -------------------------------------------------

        long applicationCount =
        jobApplicationRepository.countByJobId(job.getJobId());

response.setApplicationCount((int) applicationCount);

        return response;
    }
}
