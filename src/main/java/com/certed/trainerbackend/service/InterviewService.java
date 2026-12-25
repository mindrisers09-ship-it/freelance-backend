package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.InterviewRequestDTO;
import com.certed.trainerbackend.dto.InterviewResponseDTO;
import com.certed.trainerbackend.entity.Interview;
import com.certed.trainerbackend.entity.InterviewStatus;
import com.certed.trainerbackend.entity.Job;
import com.certed.trainerbackend.entity.JobApplication;
import com.certed.trainerbackend.entity.Partner;
import com.certed.trainerbackend.entity.Trainer;
import com.certed.trainerbackend.repository.InterviewRepository;
import com.certed.trainerbackend.repository.JobApplicationRepository;
import com.certed.trainerbackend.repository.JobRepository;
import com.certed.trainerbackend.repository.PartnerRepository;
import com.certed.trainerbackend.repository.TrainerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final TrainerRepository trainerRepository;
    private final PartnerRepository partnerRepository;

    public InterviewService(
            InterviewRepository interviewRepository,
            JobApplicationRepository applicationRepository,
            JobRepository jobRepository,
            TrainerRepository trainerRepository,
            PartnerRepository partnerRepository
    ) {
        this.interviewRepository = interviewRepository;
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.trainerRepository = trainerRepository;
        this.partnerRepository = partnerRepository;
    }

    // =====================================================
    // AUTOMATICALLY CREATE INTERVIEW
    // =====================================================

    public InterviewResponseDTO createInterviewFromApplication(
            Long applicationId
    ) {

        JobApplication application =
                applicationRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Application not found with ID: "
                                                + applicationId
                                )
                        );

        // Prevent duplicate interview
        if (interviewRepository.existsByApplicationId(applicationId)) {

            return convertToResponse(
                    interviewRepository
                            .findByApplicationId(applicationId)
                            .get()
            );
        }

        Job job =
                jobRepository.findById(
                        application.getJobId()
                ).orElseThrow(() ->
                        new RuntimeException(
                                "Job not found"
                        )
                );

        Trainer trainer =
                trainerRepository.findById(
                        application.getTrainerId()
                ).orElseThrow(() ->
                        new RuntimeException(
                                "Trainer not found"
                        )
                );

        Partner partner =
                partnerRepository.findById(
                        job.getPostedBy()
                ).orElseThrow(() ->
                        new RuntimeException(
                                "Partner not found"
                        )
                );

        Interview interview =
                new Interview();

        interview.setApplicationId(
                application.getApplicationId()
        );

        interview.setJobId(
                job.getJobId()
        );

        interview.setTrainerId(
                trainer.getId()
        );

        interview.setPartnerId(
                partner.getId()
        );

        // Schedule will be filled later by partner/admin
        interview.setInterviewStatus(
                InterviewStatus.SCHEDULED
        );

        interview.setIsActive(true);

        interview.setCreatedAt(
                LocalDateTime.now()
        );

        Interview saved =
                interviewRepository.save(interview);

        return convertToResponse(saved);
    }

    // =====================================================
    // GET ALL
    // =====================================================

    @Transactional(readOnly = true)
    public List<InterviewResponseDTO> getAllInterviews() {

        return interviewRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // GET BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public InterviewResponseDTO getInterviewById(
            Long interviewId
    ) {

        Interview interview =
                interviewRepository.findById(interviewId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Interview not found with ID: "
                                                + interviewId
                                )
                        );

        return convertToResponse(interview);
    }

    // =====================================================
    // TRAINER INTERVIEWS
    // =====================================================

    @Transactional(readOnly = true)
    public List<InterviewResponseDTO> getTrainerInterviews(
            Long trainerId
    ) {

        if (!trainerRepository.existsById(trainerId)) {
            throw new RuntimeException(
                    "Trainer not found with ID: " + trainerId
            );
        }

        return interviewRepository
                .findByTrainerIdOrderByInterviewDateDesc(
                        trainerId
                )
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // PARTNER INTERVIEWS
    // =====================================================

    @Transactional(readOnly = true)
    public List<InterviewResponseDTO> getPartnerInterviews(
            Long partnerId
    ) {

        if (!partnerRepository.existsById(partnerId)) {
            throw new RuntimeException(
                    "Partner not found with ID: " + partnerId
            );
        }

        return interviewRepository
                .findByPartnerIdOrderByInterviewDateDesc(
                        partnerId
                )
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // JOB INTERVIEWS
    // =====================================================

    @Transactional(readOnly = true)
    public List<InterviewResponseDTO> getJobInterviews(
            Long jobId
    ) {

        return interviewRepository
                .findByJobIdOrderByInterviewDateDesc(
                        jobId
                )
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // UPDATE INTERVIEW
    // =====================================================

    public InterviewResponseDTO updateInterview(
            Long interviewId,
            InterviewRequestDTO request
    ) {

        Interview interview =
                interviewRepository.findById(
                        interviewId
                ).orElseThrow(() ->
                        new RuntimeException(
                                "Interview not found"
                        )
                );

        if (request.getInterviewerName() != null) {
            interview.setInterviewerName(
                    request.getInterviewerName()
            );
        }

        if (request.getInterviewerDesignation() != null) {
            interview.setInterviewerDesignation(
                    request.getInterviewerDesignation()
            );
        }

        if (request.getInterviewerEmail() != null) {
            interview.setInterviewerEmail(
                    request.getInterviewerEmail()
            );
        }

        if (request.getInterviewerPhone() != null) {
            interview.setInterviewerPhone(
                    request.getInterviewerPhone()
            );
        }

        if (request.getInterviewDate() != null) {
            interview.setInterviewDate(
                    request.getInterviewDate()
            );
        }

        if (request.getInterviewTime() != null) {
            interview.setInterviewTime(
                    request.getInterviewTime()
            );
        }

        if (request.getInterviewMode() != null) {
            interview.setInterviewMode(
                    request.getInterviewMode()
            );
        }

        if (request.getMeetingLink() != null) {
            interview.setMeetingLink(
                    request.getMeetingLink()
            );
        }

        if (request.getInterviewLocation() != null) {
            interview.setInterviewLocation(
                    request.getInterviewLocation()
            );
        }

        if (request.getInterviewStatus() != null) {
            interview.setInterviewStatus(
                    request.getInterviewStatus()
            );
        }

        if (request.getRemarks() != null) {
            interview.setRemarks(
                    request.getRemarks()
            );
        }

        if (request.getIsActive() != null) {
            interview.setIsActive(
                    request.getIsActive()
            );
        }

        interview.setUpdatedAt(
                LocalDateTime.now()
        );

        return convertToResponse(
                interviewRepository.save(interview)
        );
    }

    // =====================================================
    // DELETE / DEACTIVATE
    // =====================================================

    public void deactivateInterview(
            Long interviewId
    ) {

        Interview interview =
                interviewRepository.findById(
                        interviewId
                ).orElseThrow(() ->
                        new RuntimeException(
                                "Interview not found"
                        )
                );

        interview.setIsActive(false);

        interview.setInterviewStatus(
                InterviewStatus.CANCELLED
        );

        interview.setUpdatedAt(
                LocalDateTime.now()
        );

        interviewRepository.save(interview);
    }

    // =====================================================
    // CONVERT
    // =====================================================

    private InterviewResponseDTO convertToResponse(
            Interview interview
    ) {

        InterviewResponseDTO response =
                new InterviewResponseDTO();

        response.setInterviewId(
                interview.getInterviewId()
        );

        response.setApplicationId(
                interview.getApplicationId()
        );

        response.setJobId(
                interview.getJobId()
        );

        response.setTrainerId(
                interview.getTrainerId()
        );

        response.setPartnerId(
                interview.getPartnerId()
        );

        response.setInterviewerName(
                interview.getInterviewerName()
        );

        response.setInterviewerDesignation(
                interview.getInterviewerDesignation()
        );

        response.setInterviewerEmail(
                interview.getInterviewerEmail()
        );

        response.setInterviewerPhone(
                interview.getInterviewerPhone()
        );

        response.setInterviewDate(
                interview.getInterviewDate()
        );

        response.setInterviewTime(
                interview.getInterviewTime()
        );

        response.setInterviewMode(
                interview.getInterviewMode()
        );

        response.setMeetingLink(
                interview.getMeetingLink()
        );

        response.setInterviewLocation(
                interview.getInterviewLocation()
        );

        response.setInterviewStatus(
                interview.getInterviewStatus()
        );

        response.setRemarks(
                interview.getRemarks()
        );

        response.setCreatedAt(
                interview.getCreatedAt()
        );

        response.setUpdatedAt(
                interview.getUpdatedAt()
        );

        response.setIsActive(
                interview.getIsActive()
        );

        // =================================================
        // JOB
        // =================================================

        if (interview.getJobId() != null) {

            jobRepository.findById(
                    interview.getJobId()
            ).ifPresent(job -> {

                response.setJobTitle(
                        job.getJobTitle()
                );

                response.setJobLocation(
                        job.getLocation()
                );

                if (job.getPostedBy() != null) {

                    partnerRepository.findById(
                            job.getPostedBy()
                    ).ifPresent(partner -> {

                        response.setCompanyName(
                                partner.getCompanyName()
                        );
                    });
                }
            });
        }

        // =================================================
        // TRAINER
        // =================================================

        if (interview.getTrainerId() != null) {

            trainerRepository.findById(
                    interview.getTrainerId()
            ).ifPresent(trainer -> {

                response.setTrainerName(
                        trainer.getName()
                );

                response.setTrainerEmail(
                        trainer.getEmail()
                );

                response.setTrainerPhone(
                        trainer.getPhone()
                );
            });
        }

        return response;
    }
}