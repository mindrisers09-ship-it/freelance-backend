package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.JobApplicationRequestDTO;
import com.certed.trainerbackend.dto.JobApplicationResponseDTO;
import com.certed.trainerbackend.dto.NotificationRequestDTO;
import com.certed.trainerbackend.dto.InterviewInviteRequestDTO;
import java.time.format.DateTimeFormatter;
import com.certed.trainerbackend.entity.Interview;
import org.springframework.transaction.annotation.Transactional;
import com.certed.trainerbackend.entity.User;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.certed.trainerbackend.repository.InterviewRepository;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import com.certed.trainerbackend.entity.Interview;
import com.certed.trainerbackend.entity.InterviewStatus;
import com.certed.trainerbackend.entity.Job;
import com.certed.trainerbackend.entity.JobApplication;
import com.certed.trainerbackend.entity.JobApplicationStatus;
import com.certed.trainerbackend.entity.NotificationType;
import com.certed.trainerbackend.entity.Partner;
import com.certed.trainerbackend.entity.Trainer;
import com.certed.trainerbackend.entity.User;

import com.certed.trainerbackend.repository.InterviewRepository;
import com.certed.trainerbackend.repository.JobApplicationRepository;
import com.certed.trainerbackend.repository.JobRepository;
import com.certed.trainerbackend.repository.PartnerRepository;
import com.certed.trainerbackend.repository.TrainerRepository;
import com.certed.trainerbackend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class JobApplicationService {

        private final JobApplicationRepository applicationRepository;
        private final JobRepository jobRepository;
        private final TrainerRepository trainerRepository;
        private final PartnerRepository partnerRepository;
        private final InterviewRepository interviewRepository;
        private final NotificationService notificationService;
        private final UserRepository userRepository;

        private final EmailService emailService;

        public JobApplicationService(
                        JobApplicationRepository applicationRepository,
                        JobRepository jobRepository,
                        TrainerRepository trainerRepository,
                        PartnerRepository partnerRepository,
                        InterviewRepository interviewRepository,
                        NotificationService notificationService,
                        UserRepository userRepository,

                        EmailService emailService) {
                this.applicationRepository = applicationRepository;
                this.jobRepository = jobRepository;
                this.trainerRepository = trainerRepository;
                this.partnerRepository = partnerRepository;
                this.interviewRepository = interviewRepository;

                this.notificationService = notificationService;
                this.userRepository = userRepository;
                this.emailService = emailService;
        }

        // ============================================================
        // APPLY FOR JOB
        // ============================================================

        @Transactional
        public JobApplicationResponseDTO respondToInterview(
                        Long applicationId,
                        Long trainerId,
                        String response) {

                if (response == null ||
                                (!response.equalsIgnoreCase("ACCEPTED")
                                                && !response.equalsIgnoreCase("REJECTED"))) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid interview response.");
                }

                
JobApplication application = applicationRepository.findById(applicationId)
        .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Application not found."));

// DEBUG: Check application and trainer IDs
System.out.println("========== INTERVIEW RESPONSE DEBUG ==========");
System.out.println("APPLICATION ID: " + application.getApplicationId());
System.out.println("REQUEST TRAINER ID: " + trainerId);
System.out.println("APPLICATION TRAINER ID: " + application.getTrainerId());

Interview interview = interviewRepository.findByApplicationId(applicationId)
        .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Interview invitation not found."));

// DEBUG: Check interview trainer ID
System.out.println("INTERVIEW TRAINER ID: " + interview.getTrainerId());

System.out.println("CURRENT INTERVIEW STATUS: " + interview.getInterviewStatus());
System.out.println("INTERVIEW ACTIVE: " + interview.getIsActive());
System.out.println("==============================================");

// OWNERSHIP CHECKS
if (trainerId == null ||
        !trainerId.equals(application.getTrainerId())) {

    throw new ResponseStatusException(
            HttpStatus.FORBIDDEN,
            "You are not authorized to respond to this interview.");
}

if (!trainerId.equals(interview.getTrainerId())) {
    throw new ResponseStatusException(
            HttpStatus.FORBIDDEN,
            "You cannot respond to this interview.");
}


                if (!Boolean.TRUE.equals(interview.getIsActive())) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "This interview is no longer active.");
                }

                if (interview.getInterviewStatus() != InterviewStatus.SCHEDULED
                                && interview.getInterviewStatus() != InterviewStatus.RESCHEDULED) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "You have already responded to this interview.");
                }

                InterviewStatus newStatus = InterviewStatus.valueOf(response.toUpperCase());

                interview.setInterviewStatus(newStatus);
                interview.setUpdatedAt(LocalDateTime.now());

                interviewRepository.save(interview);

                application.setUpdatedAt(LocalDateTime.now());

                JobApplication updatedApplication = applicationRepository.save(application);

                return convertToResponse(updatedApplication);
        }

        public JobApplicationResponseDTO applyForJob(
                        JobApplicationRequestDTO request) {

                System.out.println(
                                "=================================================");

                System.out.println(
                                "JOB APPLICATION REQUEST RECEIVED");

                System.out.println(
                                "=================================================");

                // ========================================================
                // VALIDATE REQUEST
                // ========================================================

                if (request == null) {
                        throw new IllegalArgumentException(
                                        "Application request cannot be null");
                }

                if (request.getJobId() == null) {
                        throw new IllegalArgumentException(
                                        "Job ID is required");
                }

                if (request.getTrainerId() == null) {
                        throw new IllegalArgumentException(
                                        "Trainer ID is required");
                }

                Long jobId = request.getJobId();
                Long trainerId = request.getTrainerId();

                System.out.println(
                                "APPLICATION JOB ID: " + jobId);

                System.out.println(
                                "APPLICATION TRAINER ID: " + trainerId);

                // ========================================================
                // GET JOB
                // ========================================================

                Job job = jobRepository.findById(jobId)
                                .orElseThrow(() -> new RuntimeException(
                                                "Job not found with ID: " + jobId));

                System.out.println(
                                "JOB FOUND: " + job.getJobTitle());

                System.out.println(
                                "JOB POSTED BY VALUE: " + job.getPostedBy());

                // ========================================================
                // VALIDATE JOB POSTED BY
                //
                // IMPORTANT:
                //
                // job.postedBy = USER ID (users.id)
                //
                // NOT Partner ID directly.
                //
                // Resolution:
                // job.postedBy (User ID) -> User.email -> Partner
                // ========================================================

                if (job.getPostedBy() == null) {

                        throw new RuntimeException(
                                        "Posted-by User ID is not assigned to Job ID: "
                                                        + jobId);
                }

                System.out.println(
                                "JOB POSTED BY (USER ID): "
                                                + job.getPostedBy());

                // ========================================================
                // GET PARTNER
                //
                // job.postedBy (User ID) -> User -> email -> Partner
                // ========================================================

                Partner partner = resolvePartnerFromJob(job);

                System.out.println(
                                "PARTNER FOUND:");

                System.out.println(
                                "PARTNER ID: " + partner.getId());

                System.out.println(
                                "PARTNER EMAIL: " + partner.getEmail());

                // ========================================================
                // GET TRAINER
                // ========================================================

                Trainer trainer = trainerRepository.findById(trainerId)
                                .orElseThrow(() -> new RuntimeException(
                                                "Trainer not found with ID: "
                                                                + trainerId));

                System.out.println(
                                "TRAINER FOUND:");

                System.out.println(
                                "TRAINER ID: " + trainer.getId());

                System.out.println(
                                "TRAINER NAME: " + trainer.getName());

                // ========================================================
                // DUPLICATE APPLICATION CHECK
                // ========================================================

                // DUPLICATE APPLICATION CHECK

                boolean alreadyApplied = applicationRepository.existsByJobIdAndTrainerId(
                                jobId,
                                trainerId);

                if (alreadyApplied) {
                        throw new org.springframework.web.server.ResponseStatusException(
                                        org.springframework.http.HttpStatus.CONFLICT,
                                        "You have already applied for this job.");
                }

                // ========================================================
                // CREATE APPLICATION
                // ========================================================

                JobApplication application = new JobApplication();

                application.setJobId(
                                job.getJobId());

                application.setTrainerId(
                                trainer.getId());

                application.setCoverLetter(
                                request.getCoverLetter());

                application.setResumeName(
                                request.getResumeName());

                application.setApplicationStatus(
                                JobApplicationStatus.PENDING);

                application.setAppliedAt(
                                LocalDateTime.now());

                application.setUpdatedAt(
                                LocalDateTime.now());

                application.setRemarks(
                                request.getRemarks());

                application.setIsActive(true);

                // ========================================================
                // SAVE APPLICATION
                // ========================================================

                JobApplication saved = applicationRepository.save(application);

                System.out.println(
                                "APPLICATION SAVED");

                System.out.println(
                                "APPLICATION ID: "
                                                + saved.getApplicationId());

                // ========================================================
                // GENERATE APPLICATION NUMBER
                // ========================================================

                String applicationNumber = String.format(
                                "APP-%s-%05d",
                                saved.getAppliedAt()
                                                .toLocalDate()
                                                .toString()
                                                .replace("-", ""),
                                saved.getApplicationId());

                saved.setApplicationNumber(
                                applicationNumber);

                saved.setUpdatedAt(
                                LocalDateTime.now());

                // ========================================================
                // SAVE AGAIN
                // ========================================================

                saved = applicationRepository.save(saved);

                System.out.println(
                                "APPLICATION NUMBER: "
                                                + saved.getApplicationNumber());

                // ========================================================
                // SEND NOTIFICATIONS
                //
                // Notification errors must NOT rollback
                // successful application creation.
                // ========================================================

                try {

                        sendApplicationNotifications(
                                        saved,
                                        job,
                                        trainer,
                                        partner);

                } catch (Exception e) {

                        System.err.println(
                                        "APPLICATION NOTIFICATION ERROR: "
                                                        + e.getMessage());

                        e.printStackTrace();
                }

                // ========================================================
                // RESPONSE
                // ========================================================

                JobApplicationResponseDTO response = convertToResponse(saved);

                System.out.println(
                                "APPLICATION RESPONSE PARTNER ID: "
                                                + response.getPartnerId());

                System.out.println(
                                "=================================================");

                return response;
        }

        // ============================================================
        // APPLICATION SUBMISSION NOTIFICATIONS
        // ============================================================

        private void sendApplicationNotifications(
                        JobApplication application,
                        Job job,
                        Trainer trainer,
                        Partner partner) {

                // ========================================================
                // TRAINER NOTIFICATION
                // ========================================================

                try {

                        NotificationRequestDTO notification = new NotificationRequestDTO();

                        notification.setUserId(getTrainerUserId(trainer));

                        notification.setRole(
                                        "TRAINER");

                        notification.setTitle(
                                        "Application Submitted");

                        notification.setMessage(
                                        "Your application "
                                                        + application.getApplicationNumber()
                                                        + " for \""
                                                        + job.getJobTitle()
                                                        + "\" has been submitted successfully.");

                        notification.setNotificationType(
                                        NotificationType.JOB_APPLICATION);

                        notification.setReferenceId(
                                        application.getApplicationId());

                        notification.setReferenceType(
                                        "JOB_APPLICATION");

                        notificationService.createNotification(
                                        notification);

                } catch (Exception e) {

                        System.err.println(
                                        "Trainer notification failed: "
                                                        + e.getMessage());

                        e.printStackTrace();
                }

                // ========================================================
                // PARTNER NOTIFICATION
                //
                // IMPORTANT:
                // Notification receives PARTNER ID directly
                // (job.postedBy -> partner.getId()).
                // No lookup via partner.email -> users table anymore.
                // ========================================================

              try {

    if (partner == null) {
        return;
    }

    // Find the Partner's linked login account
    User partnerUser = userRepository
            .findByEmailIgnoreCase(partner.getEmail())
            .orElseThrow(() -> new RuntimeException(
                    "Partner login user not found: " + partner.getEmail()
            ));

    NotificationRequestDTO notification = new NotificationRequestDTO();

    // Use linked User ID, NOT Partner ID
    notification.setUserId(partnerUser.getId());

    notification.setRole("PARTNER");

    notification.setTitle("New Trainer Application");

    notification.setMessage(
            trainer.getName()
                    + " has applied for your job \""
                    + job.getJobTitle()
                    + "\". Application No: "
                    + application.getApplicationNumber()
    );

    notification.setNotificationType(
            NotificationType.JOB_APPLICATION
    );

    notification.setReferenceId(
            application.getApplicationId()
    );

    notification.setReferenceType("JOB_APPLICATION");

    notificationService.createNotification(notification);

} catch (Exception e) {

    System.err.println(
            "Partner notification failed: " + e.getMessage()
    );

    e.printStackTrace();
}
        }

        // ============================================================
        // GET ALL APPLICATIONS
        // ADMIN
        // ============================================================

        @Transactional(readOnly = true)
        public List<JobApplicationResponseDTO> getAllApplications() {

                return applicationRepository.findAll()
                                .stream()
                                .map(this::convertToResponse)
                                .collect(Collectors.toList());
        }

        // ============================================================
        // GET APPLICATIONS BY TRAINER
        // ============================================================

        @Transactional(readOnly = true)
        public List<JobApplicationResponseDTO> getApplicationsByTrainer(
                        Long trainerId) {

                if (trainerId == null) {

                        throw new RuntimeException(
                                        "Trainer ID is required");
                }

                if (!trainerRepository.existsById(trainerId)) {

                        throw new RuntimeException(
                                        "Trainer not found with ID: "
                                                        + trainerId);
                }

                return applicationRepository
                                .findByTrainerIdOrderByAppliedAtDesc(
                                                trainerId)
                                .stream()
                               
                                .map(this::convertToResponse)
                                .collect(Collectors.toList());
        }

        // ============================================================
        // GET APPLICATIONS BY JOB
        // ============================================================

        @Transactional(readOnly = true)
        public List<JobApplicationResponseDTO> getApplicationsByJob(
                        Long jobId) {

                if (jobId == null) {

                        throw new RuntimeException(
                                        "Job ID is required");
                }

                if (!jobRepository.existsById(jobId)) {

                        throw new RuntimeException(
                                        "Job not found with ID: "
                                                        + jobId);
                }

                return applicationRepository
                                .findByJobIdOrderByAppliedAtDesc(
                                                jobId)
                                .stream()
                                .filter(application -> !Boolean.FALSE.equals(
                                                application.getIsActive()))
                                .map(this::convertToResponse)
                                .collect(Collectors.toList());
        }

        // ============================================================
        // GET ALL APPLICATIONS OF PARTNER
        //
        // partnerId = ACTUAL PARTNER ID
        // ============================================================

        @Transactional(readOnly = true)
        public List<JobApplicationResponseDTO> getApplicationsByPartner(
                        Long partnerId) {

                if (partnerId == null) {

                        throw new RuntimeException(
                                        "Partner ID is required");
                }

                if (!partnerRepository.existsById(partnerId)) {

                        throw new RuntimeException(
                                        "Partner not found with ID: "
                                                        + partnerId);
                }

                return applicationRepository.findAll()
                                .stream()
                                .filter(application -> {

                                        if (application == null) {
                                                return false;
                                        }

                                       

                                        if (application.getJobId() == null) {
                                                return false;
                                        }

                                        Job job = jobRepository.findById(
                                                        application.getJobId()).orElse(null);

                                        if (job == null) {
                                                return false;
                                        }

                                        /*
                                         * IMPORTANT:
                                         *
                                         * job.postedBy = USER ID, not Partner ID.
                                         * Resolve the actual Partner via
                                         * postedBy -> User -> email -> Partner,
                                         * then compare Partner IDs.
                                         */

                                        Partner jobPartner = resolvePartnerFromJobSafe(job);

                                        if (jobPartner == null) {
                                                return false;
                                        }

                                        return partnerId.equals(
                                                        jobPartner.getId());
                                })
                                .map(this::convertToResponse)
                                .collect(Collectors.toList());
        }

        // ============================================================
        // GET APPLICATIONS BY PARTNER + JOB
        // ============================================================

        @Transactional(readOnly = true)
        public List<JobApplicationResponseDTO> getApplicationsByPartnerAndJob(
                        Long partnerId,
                        Long jobId) {

                if (partnerId == null) {

                        throw new RuntimeException(
                                        "Partner ID is required");
                }

                if (jobId == null) {

                        throw new RuntimeException(
                                        "Job ID is required");
                }

                // ========================================================
                // VERIFY PARTNER
                // ========================================================

                if (!partnerRepository.existsById(partnerId)) {

                        throw new RuntimeException(
                                        "Partner not found with ID: "
                                                        + partnerId);
                }

                // ========================================================
                // GET JOB
                // ========================================================

                Job job = jobRepository.findById(jobId)
                                .orElseThrow(() -> new RuntimeException(
                                                "Job not found with ID: "
                                                                + jobId));

                // ========================================================
                // OWNERSHIP CHECK
                //
                // job.postedBy = USER ID, not Partner ID.
                // Resolve actual Partner and compare Partner IDs.
                // ========================================================

                Partner jobPartner = resolvePartnerFromJob(job);

                if (!partnerId.equals(
                                jobPartner.getId())) {

                        throw new RuntimeException(
                                        "You are not authorized to view applications for this job");
                }

                return applicationRepository
                                .findByJobIdOrderByAppliedAtDesc(
                                                jobId)
                                .stream()
                                .filter(application -> !Boolean.FALSE.equals(
                                                application.getIsActive()))
                                .map(this::convertToResponse)
                                .collect(Collectors.toList());
        }

        // ============================================================
        // GET APPLICATION BY ID
        // ============================================================

        @Transactional(readOnly = true)
        public JobApplicationResponseDTO getApplicationById(
                        Long applicationId) {

                if (applicationId == null) {

                        throw new RuntimeException(
                                        "Application ID is required");
                }

                JobApplication application = applicationRepository.findById(
                                applicationId).orElseThrow(
                                                () -> new RuntimeException(
                                                                "Application not found with ID: "
                                                                                + applicationId));

                return convertToResponse(application);
        }

        // ============================================================
        // UPDATE APPLICATION STATUS
        // ============================================================

        public JobApplicationResponseDTO updateApplicationStatus(
                        Long applicationId,
                        JobApplicationStatus status,
                        String remarks) {

                if (applicationId == null) {
                        throw new RuntimeException("Application ID is required");
                }

                if (status == null) {
                        throw new RuntimeException("Application status is required");
                }

                JobApplication application = applicationRepository.findById(
                                applicationId).orElseThrow(
                                                () -> new RuntimeException(
                                                                "Application not found with ID: " + applicationId));

                JobApplicationStatus previousStatus = application.getApplicationStatus();

                application.setApplicationStatus(status);

                // ========================================================
                // STATUS HANDLING
                // ========================================================

                switch (status) {

                        case WITHDRAWN:
                                application.setIsActive(false);
                                application.setRemarks(
                                                hasText(remarks) ? remarks : "Application withdrawn");
                                break;

                        case INTERVIEW:
                                application.setIsActive(true);
                                application.setRemarks(
                                                hasText(remarks) ? remarks : "Interview scheduled");
                                break;

                        case SELECTED:
                                application.setIsActive(true);
                                application.setRemarks(
                                                hasText(remarks) ? remarks : "Trainer selected");
                                break;

                        case REJECTED:
                                application.setIsActive(true);
                                application.setRemarks(
                                                hasText(remarks) ? remarks : "Application rejected");
                                break;

                        case PENDING:
                                application.setIsActive(true);
                                if (hasText(remarks)) {
                                        application.setRemarks(remarks);
                                }
                                break;

                        default:
                                application.setIsActive(true);
                                if (hasText(remarks)) {
                                        application.setRemarks(remarks);
                                }
                                break;
                }

                application.setUpdatedAt(LocalDateTime.now());

                JobApplication updatedApplication = applicationRepository.save(application);

                // ========================================================
                // AUTOMATIC INTERVIEW CREATION
                // ========================================================

                if (status == JobApplicationStatus.INTERVIEW
                                && previousStatus != JobApplicationStatus.INTERVIEW) {

                        try {
                                createInterviewAutomatically(updatedApplication);

                        } catch (Exception e) {
                                System.err.println(
                                                "AUTOMATIC INTERVIEW CREATION FAILED: "
                                                                + e.getMessage());
                                e.printStackTrace();
                        }
                }

                // ========================================================
                // STATUS NOTIFICATION
                // ========================================================

                try {
                        sendStatusNotification(updatedApplication, status);

                } catch (Exception e) {
                        System.err.println(
                                        "STATUS NOTIFICATION FAILED: " + e.getMessage());
                        e.printStackTrace();
                }

                // ========================================================
                // APPLICATION STATUS EMAIL
                // ========================================================

                if (previousStatus != status) {

                        try {

                                Job job = jobRepository.findById(
                                                updatedApplication.getJobId()).orElse(null);

                                Trainer trainer = trainerRepository.findById(
                                                updatedApplication.getTrainerId()).orElse(null);

                                if (job != null && trainer != null
                                                && hasText(trainer.getEmail())) {

                                        if (status == JobApplicationStatus.INTERVIEW) {

                                                Interview interview = interviewRepository
                                                                .findByApplicationId(applicationId)
                                                                .orElse(null);

                                                if (interview != null) {

                                                        String interviewDate = interview.getInterviewDate() != null
                                                                        ? interview.getInterviewDate().format(
                                                                                        DateTimeFormatter.ofPattern(
                                                                                                        "dd MMMM yyyy"))
                                                                        : "To be confirmed";

                                                        String interviewTime = interview.getInterviewTime() != null
                                                                        ? interview.getInterviewTime().format(
                                                                                        DateTimeFormatter.ofPattern(
                                                                                                        "hh:mm a"))
                                                                        : "To be confirmed";

                                                        emailService.sendInterviewInvitationEmail(
                                                                        trainer.getEmail(),
                                                                        trainer.getName(),
                                                                        job.getJobTitle(),
                                                                        "CertED Technologies",
                                                                        interviewDate,
                                                                        interviewTime,
                                                                        interview.getInterviewMode(),
                                                                        interview.getMeetingLink(),
                                                                        interview.getInterviewLocation(),
                                                                        interview.getRemarks(),
                                                                        false);

                                                } else {

                                                        System.err.println(
                                                                        "INTERVIEW NOT FOUND FOR APPLICATION: "
                                                                                        + applicationId);
                                                }

                                        } else {

                                                emailService.sendApplicationStatusEmail(
                                                                trainer.getEmail(),
                                                                trainer.getName(),
                                                                job.getJobTitle(),
                                                                status.name(),
                                                                updatedApplication.getRemarks());
                                        }
                                }

                        } catch (Exception e) {

                                System.err.println(
                                                "APPLICATION STATUS EMAIL FAILED: "
                                                                + e.getMessage());

                                e.printStackTrace();
                        }
                }

                return convertToResponse(updatedApplication);
        }

        // ============================================================
        // STATUS NOTIFICATION
        // ============================================================

        private void sendStatusNotification(
                        JobApplication application,
                        JobApplicationStatus status) {

                try {

                        Job job = jobRepository.findById(
                                        application.getJobId()).orElse(null);

                        Trainer trainer = trainerRepository.findById(
                                        application.getTrainerId()).orElse(null);

                        if (job == null || trainer == null) {
                                return;
                        }

                        NotificationType notificationType = null;

                        String title = "Application Status Updated";

                        String message = "Your application "
                                        + application.getApplicationNumber()
                                        + " for \""
                                        + job.getJobTitle()
                                        + "\" has been updated to "
                                        + status.name()
                                        + ".";

                        // ====================================================
                        // SELECTED
                        // ====================================================

                        if (status == JobApplicationStatus.SELECTED) {

                                notificationType = NotificationType.APPLICATION_SELECTED;

                                title = "Application Selected";

                                message = "Congratulations! Your application "
                                                + application.getApplicationNumber()
                                                + " for \""
                                                + job.getJobTitle()
                                                + "\" has been selected.";
                        }

                        // ====================================================
                        // REJECTED
                        // ====================================================
                        else if (status == JobApplicationStatus.REJECTED) {

                                notificationType = NotificationType.APPLICATION_REJECTED;

                                title = "Application Rejected";

                                String rejectionReason = hasText(application.getRemarks())
                                                ? application.getRemarks()
                                                : "No specific reason was provided.";

                                message = "Your application "
                                                + application.getApplicationNumber()
                                                + " for \""
                                                + job.getJobTitle()
                                                + "\" has been rejected. Reason: "
                                                + rejectionReason;
                        }

                        // ====================================================
                        // INTERVIEW
                        // ====================================================

                        else if (status == JobApplicationStatus.INTERVIEW) {

                                notificationType = NotificationType.INTERVIEW_CREATED;

                                title = "Interview Scheduled";

                                message = "An interview has been scheduled for application "
                                                + application.getApplicationNumber()
                                                + " for \""
                                                + job.getJobTitle()
                                                + "\".";
                        }

                        // ====================================================
                        // PENDING
                        // ====================================================

                        else if (status == JobApplicationStatus.PENDING) {

                                notificationType = NotificationType.JOB_APPLICATION;

                                title = "Application Pending";

                                message = "Your application "
                                                + application.getApplicationNumber()
                                                + " for \""
                                                + job.getJobTitle()
                                                + "\" is currently pending.";
                        }

                        if (notificationType == null) {
                                return;
                        }

                        // ====================================================
                        // TRAINER NOTIFICATION
                        // ====================================================

                        try {

                                NotificationRequestDTO trainerNotification = new NotificationRequestDTO();

                                trainerNotification.setUserId(
                                                getTrainerUserId(trainer));

                                trainerNotification.setRole(
                                                "TRAINER");

                                trainerNotification.setTitle(
                                                title);

                                trainerNotification.setMessage(
                                                message);

                                trainerNotification.setNotificationType(
                                                notificationType);

                                trainerNotification.setReferenceId(
                                                application.getApplicationId());

                                trainerNotification.setReferenceType(
                                                "JOB_APPLICATION");

                                notificationService.createNotification(
                                                trainerNotification);

                        } catch (Exception e) {

                                System.err.println(
                                                "Trainer status notification failed: "
                                                                + e.getMessage());
                        }

                        // ====================================================
                        // PARTNER NOTIFICATION
                        //
                        // job.postedBy = USER ID.
                        // Resolve: postedBy -> User -> email -> Partner.
                        // Notification receives the resolved PARTNER ID.
                        // ====================================================

                        if (job.getPostedBy() == null) {
                                return;
                        }

                        Partner partner = resolvePartnerFromJobSafe(job);

                        if (partner == null) {

                                System.err.println(
                                                "Partner not resolved for job.postedBy (User ID) = "
                                                                + job.getPostedBy());

                                return;
                        }

                        NotificationRequestDTO partnerNotification = new NotificationRequestDTO();

                        // Partner ID (NOT a linked User ID)
                        partnerNotification.setUserId(
                                        partner.getId());

                        partnerNotification.setRole(
                                        "PARTNER");

                        partnerNotification.setTitle(
                                        "Application Status Updated");

                        partnerNotification.setMessage(
                                        "Application "
                                                        + application.getApplicationNumber()
                                                        + " of "
                                                        + trainer.getName()
                                                        + " for \""
                                                        + job.getJobTitle()
                                                        + "\" is now "
                                                        + status.name()
                                                        + ".");

                        partnerNotification.setNotificationType(
                                        notificationType);

                        partnerNotification.setReferenceId(
                                        application.getApplicationId());

                        partnerNotification.setReferenceType(
                                        "JOB_APPLICATION");

                        notificationService.createNotification(
                                        partnerNotification);

                } catch (Exception e) {

                        System.err.println(
                                        "Status notification failed: "
                                                        + e.getMessage());

                        e.printStackTrace();
                }
        }

        // ============================================================
        // AUTOMATIC INTERVIEW CREATION
        // ============================================================

        private void createInterviewAutomatically(
                        JobApplication application) {

                if (application == null
                                || application.getApplicationId() == null) {

                        return;
                }

                // ========================================================
                // PREVENT DUPLICATE INTERVIEW
                // ========================================================

                if (interviewRepository.existsByApplicationId(
                                application.getApplicationId())) {

                        return;
                }

                // ========================================================
                // GET JOB
                // ========================================================

                Job job = jobRepository.findById(
                                application.getJobId()).orElseThrow(
                                                () -> new RuntimeException(
                                                                "Job not found with ID: "
                                                                                + application.getJobId()));

                // ========================================================
                // GET TRAINER
                // ========================================================

                Trainer trainer = trainerRepository.findById(
                                application.getTrainerId()).orElseThrow(
                                                () -> new RuntimeException(
                                                                "Trainer not found with ID: "
                                                                                + application.getTrainerId()));

                // ========================================================
                // GET PARTNER
                //
                // job.postedBy = USER ID.
                // Resolve: postedBy -> User -> email -> Partner.
                // ========================================================

                if (job.getPostedBy() == null) {

                        throw new RuntimeException(
                                        "Posted-by User ID not found for Job ID: "
                                                        + job.getJobId());
                }

                Partner partner = resolvePartnerFromJob(job);

                System.out.println(
                                "INTERVIEW PARTNER ID: "
                                                + partner.getId());

                // ========================================================
                // CREATE INTERVIEW
                // ========================================================

                Interview interview = new Interview();

                interview.setApplicationId(
                                application.getApplicationId());

                interview.setJobId(
                                application.getJobId());

                interview.setTrainerId(
                                application.getTrainerId());

                // IMPORTANT:
                // Actual Partner ID
                interview.setPartnerId(
                                partner.getId());

                interview.setInterviewerName(
                                null);

                interview.setInterviewerDesignation(
                                null);

                interview.setInterviewerEmail(
                                null);

                interview.setInterviewerPhone(
                                null);

                // ========================================================
                // DEFAULT INTERVIEW DATE
                // Tomorrow
                // ========================================================

                interview.setInterviewDate(
                                LocalDate.now().plusDays(1));

                // ========================================================
                // DEFAULT INTERVIEW TIME
                // 10:00 AM
                // ========================================================

                interview.setInterviewTime(
                                LocalTime.of(10, 0));

                interview.setInterviewMode(
                                "ONLINE");

                interview.setMeetingLink(
                                null);

                interview.setInterviewLocation(
                                null);

                interview.setInterviewStatus(
                                InterviewStatus.SCHEDULED);

                interview.setRemarks(
                                "Interview automatically created after application status changed to INTERVIEW");

                interview.setIsActive(
                                true);

                LocalDateTime now = LocalDateTime.now();

                interview.setCreatedAt(now);

                interview.setUpdatedAt(now);

                interviewRepository.save(
                                interview);

                System.out.println(
                                "AUTOMATIC INTERVIEW CREATED");

                System.out.println(
                                "APPLICATION ID: "
                                                + application.getApplicationId());

                System.out.println(
                                "PARTNER ID: "
                                                + partner.getId());

                System.out.println(
                                "TRAINER ID: "
                                                + trainer.getId());
        }
        // ============================================================
        // SEND INTERVIEW INVITATION
        // ============================================================

        public JobApplicationResponseDTO sendInterviewInvitation(
                        Long applicationId,
                        InterviewInviteRequestDTO request) {
                if (applicationId == null || request == null) {
                        throw new IllegalArgumentException(
                                        "Application ID and interview details are required.");
                }

                if (request.getTrainerId() == null
                                || request.getPartnerUserId() == null
                                || request.getInterviewDateTime() == null) {
                        throw new IllegalArgumentException(
                                        "Trainer, partner user, and interview date/time are required.");
                }

                if (!request.getInterviewDateTime().isAfter(LocalDateTime.now())) {
                        throw new IllegalArgumentException(
                                        "Interview date and time must be in the future.");
                }

                String mode = request.getMode() == null
                                ? ""
                                : request.getMode().trim().toUpperCase();

                if (!mode.equals("ONLINE") && !mode.equals("OFFLINE")) {
                        throw new IllegalArgumentException(
                                        "Interview mode must be ONLINE or OFFLINE.");
                }

                String meetingLinkOrVenue = request.getMeetingLinkOrVenue() == null
                                ? ""
                                : request.getMeetingLinkOrVenue().trim();

                if (meetingLinkOrVenue.isEmpty()) {
                        throw new IllegalArgumentException(
                                        "A meeting link or venue is required.");
                }

                if (mode.equals("ONLINE")
                                && !meetingLinkOrVenue.matches("(?i)^https?://\\S+")) {
                        throw new IllegalArgumentException(
                                        "For an online interview, provide a valid URL starting with http:// or https://.");
                }

                // 1. Load application.
                JobApplication application = applicationRepository.findById(applicationId)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Application not found: " + applicationId));

                // 2. Verify that the trainer matches the application.
                if (!request.getTrainerId().equals(application.getTrainerId())) {
                        throw new IllegalArgumentException(
                                        "The selected trainer does not match this application.");
                }

                // Do not schedule an interview for a rejected or withdrawn application.
                JobApplicationStatus currentStatus = application.getApplicationStatus();

                if (currentStatus == JobApplicationStatus.REJECTED
                                || currentStatus == JobApplicationStatus.WITHDRAWN) {
                        throw new IllegalArgumentException(
                                        "Rejected or withdrawn applications cannot be scheduled for interview.");
                }

                // 3. Load job and verify that it belongs to the logged-in partner.
                Job job = jobRepository.findById(application.getJobId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Job not found: " + application.getJobId()));

                if (request.getJobId() != null
                                && !request.getJobId().equals(job.getJobId())) {
                        throw new IllegalArgumentException(
                                        "The selected job does not match this application.");
                }

                /*
                 * job.postedBy is the logged-in USER ID, not Partner.id.
                 * Verify ownership using the actual job record.
                 */
                if (job.getPostedBy() == null
                                || !job.getPostedBy().equals(request.getPartnerUserId())) {
                        throw new IllegalArgumentException(
                                        "You are not authorized to schedule an interview for this job.");
                }

                Partner partner = resolvePartnerFromJob(job);

                // If frontend provided partnerId, verify it against the resolved partner.
                if (request.getPartnerId() != null
                                && !request.getPartnerId().equals(partner.getId())) {
                        throw new IllegalArgumentException(
                                        "Partner ID does not match the owner of this job.");
                }

                // 4. Load trainer.
                Trainer trainer = trainerRepository.findById(request.getTrainerId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Trainer not found: " + request.getTrainerId()));

                LocalDateTime now = LocalDateTime.now();
                LocalDateTime interviewDateTime = request.getInterviewDateTime();

                // 5. Load an existing interview if one exists, to avoid duplicates.
                // 5. Load an existing interview if one exists, to avoid duplicates.
                Optional<Interview> existingInterview = interviewRepository.findByApplicationId(applicationId);

                // Check the previous interview schedule before updating it.
                Interview previousInterview = existingInterview.orElse(null);

                boolean wasPreviouslyScheduled = previousInterview != null
                                && Boolean.TRUE.equals(previousInterview.getIsActive())
                                && previousInterview.getInterviewDate() != null
                                && previousInterview.getInterviewTime() != null
                                && hasText(previousInterview.getInterviewMode())
                                && (hasText(previousInterview.getMeetingLink())
                                                || hasText(previousInterview.getInterviewLocation()));

                boolean scheduleChanged = previousInterview == null;

                if (previousInterview != null) {

                        scheduleChanged = !interviewDateTime.toLocalDate().equals(
                                        previousInterview.getInterviewDate())
                                        || !interviewDateTime.toLocalTime().equals(
                                                        previousInterview.getInterviewTime())
                                        || !mode.equalsIgnoreCase(
                                                        previousInterview.getInterviewMode() == null
                                                                        ? ""
                                                                        : previousInterview.getInterviewMode())
                                        || (mode.equals("ONLINE")
                                                        ? !meetingLinkOrVenue.equals(
                                                                        previousInterview.getMeetingLink())
                                                        : !meetingLinkOrVenue.equals(
                                                                        previousInterview.getInterviewLocation()))
                                        || !Boolean.TRUE.equals(previousInterview.getIsActive());
                }

                boolean sendInterviewEmail = scheduleChanged;

                boolean isRescheduled = wasPreviouslyScheduled && scheduleChanged;

                Interview interview;
                if (existingInterview.isPresent()) {
                        interview = existingInterview.get();
                } else {
                        interview = new Interview();

                        interview.setApplicationId(application.getApplicationId());
                        interview.setJobId(application.getJobId());
                        interview.setTrainerId(application.getTrainerId());
                        interview.setPartnerId(partner.getId());
                        interview.setCreatedAt(now);
                }

                // 6. Save the actual details entered in the popup.
                interview.setApplicationId(application.getApplicationId());
                interview.setJobId(application.getJobId());
                interview.setTrainerId(trainer.getId());
                interview.setPartnerId(partner.getId());

                interview.setInterviewDate(interviewDateTime.toLocalDate());
                interview.setInterviewTime(interviewDateTime.toLocalTime());
                interview.setInterviewMode(mode);

                if (mode.equals("ONLINE")) {
                        interview.setMeetingLink(meetingLinkOrVenue);
                        interview.setInterviewLocation(null);
                } else {
                        interview.setMeetingLink(null);
                        interview.setInterviewLocation(meetingLinkOrVenue);
                }

                interview.setInterviewStatus(InterviewStatus.SCHEDULED);
                interview.setRemarks(
                                hasText(request.getMessage())
                                                ? request.getMessage().trim()
                                                : "Interview invitation sent by " + partner.getCompanyName());
                interview.setIsActive(true);
                interview.setUpdatedAt(now);

                interviewRepository.save(interview);

                // 7. Update the application status.
                application.setApplicationStatus(JobApplicationStatus.INTERVIEW);
                application.setIsActive(true);
                application.setUpdatedAt(now);
                application.setRemarks(
                                "Interview scheduled for "
                                                + interviewDateTime.format(
                                                                DateTimeFormatter.ofPattern(
                                                                                "dd MMM yyyy 'at' hh:mm a")));

                JobApplication savedApplication = applicationRepository.save(application);

                // 8. Send the interview details as an in-app trainer notification.
                String formattedDateTime = interviewDateTime.format(
                                DateTimeFormatter.ofPattern("dd MMM yyyy 'at' hh:mm a"));

                String destination = mode.equals("ONLINE")
                                ? "Meeting link: " + meetingLinkOrVenue
                                : "Interview venue: " + meetingLinkOrVenue;

                String message = "You have been invited to interview for \""
                                + job.getJobTitle()
                                + "\" on "
                                + formattedDateTime
                                + " (" + mode + "). "
                                + destination;

                if (hasText(request.getMessage())) {
                        message += " Message from partner: " + request.getMessage().trim();
                }

                NotificationRequestDTO notification = new NotificationRequestDTO();
                notification.setUserId(getTrainerUserId(trainer));
                notification.setRole("TRAINER");
                notification.setTitle("Interview Invitation");
                notification.setMessage(message);
                notification.setNotificationType(NotificationType.INTERVIEW_CREATED);
                notification.setReferenceId(savedApplication.getApplicationId());
                notification.setReferenceType("JOB_APPLICATION");

                // If notification creation fails, let the transaction fail rather than
                // returning success when the invitation was not actually created.
                notificationService.createNotification(notification);
                // ========================================================
                // SEND INTERVIEW INVITATION / RESCHEDULE EMAIL
                // ========================================================

                if (sendInterviewEmail) {

                        try {

                                emailService.sendInterviewInvitationEmail(
                                                trainer.getEmail(),
                                                trainer.getName(),
                                                job.getJobTitle(),
                                                partner.getCompanyName(),

                                                interviewDateTime.toLocalDate().format(
                                                                DateTimeFormatter.ofPattern("dd MMM yyyy")),

                                                interviewDateTime.toLocalTime().format(
                                                                DateTimeFormatter.ofPattern("hh:mm a")),

                                                mode,

                                                mode.equals("ONLINE")
                                                                ? meetingLinkOrVenue
                                                                : null,

                                                mode.equals("OFFLINE")
                                                                ? meetingLinkOrVenue
                                                                : null,

                                                request.getMessage(),

                                                isRescheduled);

                        } catch (Exception e) {

                                System.err.println(
                                                "INTERVIEW INVITATION EMAIL FAILED: "
                                                                + e.getMessage());

                                e.printStackTrace();
                        }
                }
                return convertToResponse(savedApplication);
        }

        // ============================================================
        // WITHDRAW APPLICATION
        // ============================================================

        public JobApplicationResponseDTO withdrawApplication(
                        Long applicationId,
                        Long trainerId) {

                if (applicationId == null) {

                        throw new RuntimeException(
                                        "Application ID is required");
                }

                if (trainerId == null) {

                        throw new RuntimeException(
                                        "Trainer ID is required");
                }

                if (!trainerRepository.existsById(
                                trainerId)) {

                        throw new RuntimeException(
                                        "Trainer not found with ID: "
                                                        + trainerId);
                }

                JobApplication application = applicationRepository.findById(
                                applicationId).orElseThrow(
                                                () -> new RuntimeException(
                                                                "Application not found with ID: "
                                                                                + applicationId));

                // ========================================================
                // OWNERSHIP CHECK
                // ========================================================

                if (!trainerId.equals(
                                application.getTrainerId())) {

                        throw new RuntimeException(
                                        "You can withdraw only your own application");
                }

                // ========================================================
                // ACTIVE CHECK
                // ========================================================

                if (Boolean.FALSE.equals(
                                application.getIsActive())) {

                        throw new RuntimeException(
                                        "Application is already inactive");
                }

                // ========================================================
                // STATUS CHECK
                // ========================================================

                if (application.getApplicationStatus() == JobApplicationStatus.WITHDRAWN) {

                        throw new RuntimeException(
                                        "Application is already withdrawn");
                }

                if (application.getApplicationStatus() == JobApplicationStatus.INTERVIEW) {

                        throw new RuntimeException(
                                        "Application with scheduled interview cannot be withdrawn");
                }

                if (application.getApplicationStatus() == JobApplicationStatus.SELECTED) {

                        throw new RuntimeException(
                                        "Selected application cannot be withdrawn");
                }

                // ========================================================
                // WITHDRAW
                // ========================================================

               application.setApplicationStatus(
        JobApplicationStatus.WITHDRAWN);

application.setIsActive(
        true);

application.setUpdatedAt(
        LocalDateTime.now());

application.setRemarks(
        "Application withdrawn by trainer");

                JobApplication updatedApplication = applicationRepository.save(
                                application);

                // ========================================================
                // NOTIFICATION
                // ========================================================

                try {

                        sendWithdrawNotification(
                                        updatedApplication);

                } catch (Exception e) {

                        System.err.println(
                                        "Withdraw notification failed: "
                                                        + e.getMessage());

                        e.printStackTrace();
                }

                return convertToResponse(
                                updatedApplication);
        }

        // ============================================================
        // WITHDRAW NOTIFICATION
        // ============================================================

        private void sendWithdrawNotification(
                        JobApplication application) {

                try {

                        Job job = jobRepository.findById(
                                        application.getJobId()).orElse(null);

                        Trainer trainer = trainerRepository.findById(
                                        application.getTrainerId()).orElse(null);

                        if (job == null || trainer == null) {
                                return;
                        }

                        // ====================================================
                        // job.postedBy = USER ID.
                        // Resolve: postedBy -> User -> email -> Partner.
                        // ====================================================

                        if (job.getPostedBy() == null) {
                                return;
                        }

                        Partner partner = resolvePartnerFromJobSafe(job);

                        if (partner == null) {

                                System.err.println(
                                                "Partner not resolved for withdraw notification. job.postedBy (User ID) = "
                                                                + job.getPostedBy());

                                return;
                        }

                        // ====================================================
                        // PARTNER NOTIFICATION
                        //
                        // Notification receives the resolved PARTNER ID.
                        // ====================================================

                        NotificationRequestDTO notification = new NotificationRequestDTO();

                        // Partner ID (NOT a linked User ID)
                        notification.setUserId(
                                        partner.getId());

                        notification.setRole(
                                        "PARTNER");

                        notification.setTitle(
                                        "Application Withdrawn");

                        notification.setMessage(
                                        trainer.getName()
                                                        + " has withdrawn application "
                                                        + application.getApplicationNumber()
                                                        + " for \""
                                                        + job.getJobTitle()
                                                        + "\".");

                        notification.setNotificationType(
                                        NotificationType.JOB_APPLICATION);

                        notification.setReferenceId(
                                        application.getApplicationId());

                        notification.setReferenceType(
                                        "JOB_APPLICATION");

                        notificationService.createNotification(
                                        notification);

                } catch (Exception e) {

                        System.err.println(
                                        "Withdraw notification failed: "
                                                        + e.getMessage());

                        e.printStackTrace();
                }
        }

        // ============================================================
        // RESOLVE PARTNER FROM JOB
        //
        // CENTRAL PARTNER RESOLUTION
        //
        // job.postedBy = USER ID (users.id), NOT Partner ID.
        //
        // Resolution chain:
        //
        // job.postedBy (User ID)
        // ↓
        // User user = userRepository.findById(postedBy)
        // ↓
        // user.getEmail()
        // ↓
        // Partner partner = partnerRepository.findByEmail(email)
        // ============================================================

        private Partner resolvePartnerFromJob(
                        Job job) {

                if (job == null) {

                        throw new RuntimeException(
                                        "Job cannot be null");
                }

                if (job.getPostedBy() == null) {

                        throw new RuntimeException(
                                        "Posted-by User ID not found for Job ID: "
                                                        + job.getJobId());
                }

                Long postedByUserId = job.getPostedBy();

                User user = userRepository.findById(postedByUserId)
                                .orElseThrow(() -> new RuntimeException(
                                                "User not found for Job ID: "
                                                                + job.getJobId()
                                                                + ". job.postedBy (User ID) = "
                                                                + postedByUserId));

                if (!hasText(user.getEmail())) {

                        throw new RuntimeException(
                                        "User has no email, cannot resolve Partner. User ID: "
                                                        + user.getId());
                }

                return partnerRepository
                                .findByEmail(user.getEmail())
                                .orElseThrow(() -> new RuntimeException(
                                                "Partner not found for email: "
                                                                + user.getEmail()
                                                                + " (Job ID: "
                                                                + job.getJobId()
                                                                + ", job.postedBy User ID: "
                                                                + postedByUserId
                                                                + ")"));
        }

        // ============================================================
        // RESOLVE PARTNER FROM JOB (SAFE / NON-THROWING)
        //
        // Same resolution as resolvePartnerFromJob(), but used in
        // notification paths where a resolution failure must not
        // break the calling flow.
        // ============================================================

        private Partner resolvePartnerFromJobSafe(
                        Job job) {

                try {

                        return resolvePartnerFromJob(job);

                } catch (Exception e) {

                        System.err.println(
                                        "Partner resolution failed: "
                                                        + e.getMessage());

                        return null;
                }
        }

        private Long getTrainerUserId(Trainer trainer) {

                if (trainer == null || !hasText(trainer.getEmail())) {
                        throw new RuntimeException("Trainer email is missing.");
                }

                User trainerUser = userRepository
                                .findByEmailIgnoreCase(trainer.getEmail().trim())
                                .orElseThrow(() -> new RuntimeException(
                                                "Trainer login account not found: " + trainer.getEmail()));

                if (!"TRAINER".equalsIgnoreCase(trainerUser.getRole())) {
                        throw new RuntimeException("Linked account is not a TRAINER account.");
                }

                return trainerUser.getId();
        }

        // ============================================================
        // TEXT VALIDATION
        // ============================================================

        private boolean hasText(
                        String value) {

                return value != null
                                && !value.trim().isEmpty();
        }

        // ============================================================
        // CONVERT ENTITY TO RESPONSE DTO
        // ============================================================

        @Transactional(readOnly = true)
        private JobApplicationResponseDTO convertToResponse(
                        JobApplication application) {

                JobApplicationResponseDTO response = new JobApplicationResponseDTO();

                // ========================================================
                // APPLICATION DETAILS
                // ========================================================

                response.setApplicationId(
                                application.getApplicationId());

                response.setApplicationNumber(
                                application.getApplicationNumber());

                response.setJobId(
                                application.getJobId());

                response.setTrainerId(
                                application.getTrainerId());

                response.setApplicationStatus(
                                application.getApplicationStatus());

                response.setCoverLetter(
                                application.getCoverLetter());

                response.setResumeName(
                                application.getResumeName());

                response.setAppliedAt(
                                application.getAppliedAt());

                response.setUpdatedAt(
                                application.getUpdatedAt());

                response.setRemarks(
                                application.getRemarks());

                response.setIsActive(
                                application.getIsActive());
                // ========================================================
                // INTERVIEW DETAILS
                // ========================================================

                if (application.getApplicationId() != null) {
                        interviewRepository
                                        .findByApplicationId(application.getApplicationId())
                                        .ifPresent(interview -> {
                                                response.setInterviewDate(
                                                                interview.getInterviewDate());

                                                response.setInterviewTime(
                                                                interview.getInterviewTime());

                                                response.setInterviewMode(
                                                                interview.getInterviewMode());

                                                response.setMeetingLink(
                                                                interview.getMeetingLink());

                                                response.setInterviewLocation(
                                                                interview.getInterviewLocation());

                                                response.setInterviewRemarks(
                                                                interview.getRemarks());

                                                response.setInterviewStatus(
                                                                interview.getInterviewStatus() == null
                                                                                ? null
                                                                                : interview.getInterviewStatus()
                                                                                                .name());
                                        });
                }
                // ========================================================
                // JOB DETAILS
                // ========================================================

                if (application.getJobId() != null) {

                        Job job = jobRepository.findById(
                                        application.getJobId()).orElse(null);

                        if (job != null) {

                                response.setJobTitle(
                                                job.getJobTitle());

                                response.setJobLocation(
                                                job.getLocation());

                                // =================================================
                                // PARTNER
                                //
                                // job.postedBy = USER ID.
                                // Resolve: postedBy -> User -> email -> Partner.
                                // =================================================

                                if (job.getPostedBy() != null) {

                                        Partner partner = resolvePartnerFromJobSafe(job);

                                        if (partner != null) {

                                                // ACTUAL PARTNER ID
                                                response.setPartnerId(
                                                                partner.getId());

                                                response.setCompanyName(
                                                                partner.getCompanyName());
                                        }
                                }
                        }
                }

                // ========================================================
                // TRAINER DETAILS
                // ========================================================

                if (application.getTrainerId() != null) {

                        Trainer trainer = trainerRepository.findById(
                                        application.getTrainerId()).orElse(null);

                        if (trainer != null) {

                                response.setTrainerName(
                                                trainer.getName());

                                response.setTrainerEmail(
                                                trainer.getEmail());

                                response.setTrainerPhone(
                                                trainer.getPhone());
                        }
                }

                return response;
        }
}