package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.TrainerDetailsRequest;
import com.certed.trainerbackend.dto.TrainerDetailsResponse;
import com.certed.trainerbackend.dto.TrainerEducationRequest;
import com.certed.trainerbackend.dto.TrainerEducationResponse;
import com.certed.trainerbackend.dto.TrainerExperienceRequest;
import com.certed.trainerbackend.dto.TrainerExperienceResponse;
import com.certed.trainerbackend.dto.TrainerProfileResponse;
import com.certed.trainerbackend.dto.TrainerProfileTrainerResponse;
import com.certed.trainerbackend.entity.Trainer;
import com.certed.trainerbackend.entity.TrainerDetails;
import com.certed.trainerbackend.entity.TrainerEducation;
import com.certed.trainerbackend.entity.TrainerExperience;

import com.certed.trainerbackend.repository.TrainerDetailsRepository;
import com.certed.trainerbackend.repository.TrainerEducationRepository;
import com.certed.trainerbackend.repository.TrainerExperienceRepository;
import com.certed.trainerbackend.repository.TrainerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class TrainerProfileService {

    private final TrainerRepository trainerRepository;
    private final TrainerDetailsRepository detailsRepository;
    private final TrainerEducationRepository educationRepository;
    private final TrainerExperienceRepository experienceRepository;

    public TrainerProfileService(
            TrainerRepository trainerRepository,
            TrainerDetailsRepository detailsRepository,
            TrainerEducationRepository educationRepository,
            TrainerExperienceRepository experienceRepository) {

        this.trainerRepository = trainerRepository;
        this.detailsRepository = detailsRepository;
        this.educationRepository = educationRepository;
        this.experienceRepository = experienceRepository;
    }

    // =========================================================
    // GET COMPLETE TRAINER PROFILE
    // =========================================================

    @Transactional(readOnly = true)
    public TrainerProfileResponse getTrainerProfile(Long trainerId) {

    validateTrainerId(trainerId);

    Trainer trainer = trainerRepository.findById(trainerId)
            .orElseThrow(() ->
                    new RuntimeException(
                            "Trainer not found with id: " + trainerId
                    )
            );

    TrainerProfileResponse response = new TrainerProfileResponse();

    // =====================================================
    // TRAINER BASIC DETAILS + SAVED RESUME DATA
    // =====================================================

    TrainerProfileTrainerResponse trainerResponse =
            new TrainerProfileTrainerResponse();

    trainerResponse.setId(trainer.getId());

    trainerResponse.setProfessionalSummary(
            trainer.getProfessionalSummary()
    );

    trainerResponse.setEducationDetails(
            trainer.getEducationDetails()
    );

    trainerResponse.setExperienceDetails(
            trainer.getExperienceDetails()
    );

    response.setTrainer(trainerResponse);

    // =====================================================
    // DETAILS
    // =====================================================

    TrainerDetails details =
            detailsRepository.findByTrainerId(trainerId)
                    .orElse(null);

    if (details != null) {
        response.setDetails(mapDetails(details));
    } else {
        response.setDetails(null);
    }

    // =====================================================
    // EDUCATION
    // =====================================================

    List<TrainerEducation> educationList =
            educationRepository
                    .findByTrainerIdOrderByStartYearDesc(trainerId);

    if (educationList == null) {
        educationList = Collections.emptyList();
    }

    List<TrainerEducationResponse> educationResponse =
            educationList.stream()
                    .map(this::mapEducation)
                    .toList();

    response.setEducation(educationResponse);

    // =====================================================
    // EXPERIENCE
    // =====================================================

    List<TrainerExperience> experienceList =
            experienceRepository
                    .findByTrainerIdOrderByStartDateDesc(trainerId);

    if (experienceList == null) {
        experienceList = Collections.emptyList();
    }

    List<TrainerExperienceResponse> experienceResponse =
            experienceList.stream()
                    .map(this::mapExperience)
                    .toList();

    response.setExperience(experienceResponse);

    return response;
}
    // =========================================================
    // SAVE / UPDATE TRAINER DETAILS
    // =========================================================

    public TrainerDetails saveOrUpdateDetails(
            Long trainerId,
            TrainerDetailsRequest request) {

        validateTrainerId(trainerId);

        if (request == null) {
            throw new IllegalArgumentException(
                    "Trainer details request cannot be null"
            );
        }

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Trainer not found with id: " + trainerId
                        )
                );

        TrainerDetails details =
                detailsRepository.findByTrainerId(trainerId)
                        .orElse(null);

        if (details == null) {
            details = new TrainerDetails();
            details.setTrainer(trainer);
        }

        // =====================================================
        // BASIC PROFESSIONAL DETAILS
        // =====================================================

        details.setProfessionalTitle(
                request.getProfessionalTitle()
        );

        details.setProfileSummary(
                request.getProfileSummary()
        );

        details.setCurrentOrganization(
                request.getCurrentOrganization()
        );

        details.setCurrentDesignation(
                request.getCurrentDesignation()
        );

        // =====================================================
        // EXPERIENCE
        // =====================================================

        details.setTotalExperience(
                request.getTotalExperience()
        );

        details.setTrainingExperience(
                request.getTrainingExperience()
        );

        details.setIndustryExperience(
                request.getIndustryExperience()
        );

        // =====================================================
        // TECHNICAL SKILLS
        // =====================================================

        details.setTechnicalSkills(
                request.getTechnicalSkills()
        );

        details.setProgrammingLanguages(
                request.getProgrammingLanguages()
        );

        details.setFrameworks(
                request.getFrameworks()
        );

        details.setDatabaseTechnologies(
                request.getDatabaseTechnologies()
        );

        details.setCloudTools(
                request.getCloudTools()
        );

        details.setDevopsTools(
                request.getDevopsTools()
        );

        // =====================================================
        // CERTIFICATIONS
        // =====================================================

        details.setCertifications(
                request.getCertifications()
        );

        // =====================================================
        // ACHIEVEMENTS / PROJECTS
        // =====================================================

        details.setAchievements(
                request.getAchievements()
        );

        details.setNotableProjects(
                request.getNotableProjects()
        );

        // =====================================================
        // PROFESSIONAL LINKS
        // =====================================================

        details.setLinkedinUrl(
                request.getLinkedinUrl()
        );

        details.setGithubUrl(
                request.getGithubUrl()
        );

        details.setPortfolioUrl(
                request.getPortfolioUrl()
        );

        // =====================================================
        // OTHER INFORMATION
        // =====================================================

        details.setLanguagesKnown(
                request.getLanguagesKnown()
        );

        details.setTeachingMode(
                request.getTeachingMode()
        );

        details.setPreferredLocations(
                request.getPreferredLocations()
        );

        /*
         * IMPORTANT:
         *
         * Profile picture ko yahan set nahi kar rahe.
         *
         * Profile picture separate upload API se save hogi.
         *
         * Isliye details update karne par existing picture
         * delete/overwrite nahi hogi.
         */

        return detailsRepository.save(details);
    }

    // =========================================================
    // UPLOAD / UPDATE PROFILE PICTURE
    // =========================================================

    public TrainerDetails uploadProfilePicture(
            Long trainerId,
            MultipartFile file) throws IOException {

        validateTrainerId(trainerId);

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Profile picture cannot be empty"
            );
        }

        // =====================================================
        // FILE TYPE VALIDATION
        // =====================================================

        String contentType = file.getContentType();

        if (contentType == null ||
                !contentType.equalsIgnoreCase("image/jpeg") &&
                !contentType.equalsIgnoreCase("image/png") &&
                !contentType.equalsIgnoreCase("image/webp")) {

            throw new IllegalArgumentException(
                    "Only JPG, PNG and WEBP images are allowed"
            );
        }

        // =====================================================
        // FILE SIZE VALIDATION
        // Maximum 5 MB
        // =====================================================

        long maxSize = 5 * 1024 * 1024;

        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException(
                    "Profile picture size must be less than 5 MB"
            );
        }

        // =====================================================
        // FIND TRAINER
        // =====================================================

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Trainer not found with id: " + trainerId
                        )
                );

        // =====================================================
        // FIND / CREATE TRAINER DETAILS
        // =====================================================

        TrainerDetails details =
                detailsRepository.findByTrainerId(trainerId)
                        .orElse(null);

        if (details == null) {
            details = new TrainerDetails();
            details.setTrainer(trainer);
        }

        // =====================================================
        // SAVE IMAGE INTO trainer_details
        // =====================================================

        details.setProfilePicture(
                file.getBytes()
        );

        details.setProfilePictureType(
                contentType
        );

        return detailsRepository.save(details);
    }

    // =========================================================
    // GET PROFILE PICTURE
    // =========================================================

    @Transactional(readOnly = true)
    public TrainerDetails getProfilePicture(Long trainerId) {

        validateTrainerId(trainerId);

        TrainerDetails details =
                detailsRepository.findByTrainerId(trainerId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Trainer details not found for trainer id: "
                                                + trainerId
                                )
                        );

        if (details.getProfilePicture() == null ||
                details.getProfilePicture().length == 0) {

            throw new RuntimeException(
                    "Profile picture not found for trainer id: "
                            + trainerId
            );
        }

        return details;
    }

    // =========================================================
    // DELETE PROFILE PICTURE
    // =========================================================

    public void deleteProfilePicture(Long trainerId) {

        validateTrainerId(trainerId);

        TrainerDetails details =
                detailsRepository.findByTrainerId(trainerId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Trainer details not found for trainer id: "
                                                + trainerId
                                )
                        );

        details.setProfilePicture(null);
        details.setProfilePictureType(null);

        detailsRepository.save(details);
    }

    // =========================================================
    // ADD EDUCATION
    // =========================================================

    public TrainerEducation addEducation(
            Long trainerId,
            TrainerEducationRequest request) {

        validateTrainerId(trainerId);

        if (request == null) {
            throw new IllegalArgumentException(
                    "Education request cannot be null"
            );
        }

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Trainer not found with id: " + trainerId
                        )
                );

        TrainerEducation education =
                new TrainerEducation();

        education.setTrainer(trainer);

        education.setDegree(
                request.getDegree()
        );

        education.setSpecialization(
                request.getSpecialization()
        );

        education.setUniversity(
                request.getUniversity()
        );

        education.setCollege(
                request.getCollege()
        );

        education.setStartYear(
                request.getStartYear()
        );

        education.setEndYear(
                request.getEndYear()
        );

        education.setPercentage(
                request.getPercentage()
        );

        education.setCgpa(
                request.getCgpa()
        );

        education.setEducationType(
                request.getEducationType()
        );

        education.setDescription(
                request.getDescription()
        );

        return educationRepository.save(
                education
        );
    }

    // =========================================================
    // UPDATE EDUCATION
    // =========================================================

    public TrainerEducation updateEducation(
            Long educationId,
            TrainerEducationRequest request) {

        if (educationId == null || educationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid education ID: " + educationId
            );
        }

        if (request == null) {
            throw new IllegalArgumentException(
                    "Education request cannot be null"
            );
        }

        TrainerEducation education =
                educationRepository.findById(educationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Education record not found with id: "
                                                + educationId
                                )
                        );

        education.setDegree(
                request.getDegree()
        );

        education.setSpecialization(
                request.getSpecialization()
        );

        education.setUniversity(
                request.getUniversity()
        );

        education.setCollege(
                request.getCollege()
        );

        education.setStartYear(
                request.getStartYear()
        );

        education.setEndYear(
                request.getEndYear()
        );

        education.setPercentage(
                request.getPercentage()
        );

        education.setCgpa(
                request.getCgpa()
        );

        education.setEducationType(
                request.getEducationType()
        );

        education.setDescription(
                request.getDescription()
        );

        return educationRepository.save(
                education
        );
    }

    // =========================================================
    // DELETE EDUCATION
    // =========================================================

    public void deleteEducation(Long educationId) {

        if (educationId == null || educationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid education ID: " + educationId
            );
        }

        if (!educationRepository.existsById(educationId)) {

            throw new RuntimeException(
                    "Education record not found with id: "
                            + educationId
            );
        }

        educationRepository.deleteById(
                educationId
        );
    }

    // =========================================================
    // ADD EXPERIENCE
    // =========================================================

    public TrainerExperience addExperience(
            Long trainerId,
            TrainerExperienceRequest request) {

        validateTrainerId(trainerId);

        if (request == null) {
            throw new IllegalArgumentException(
                    "Experience request cannot be null"
            );
        }

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Trainer not found with id: "
                                        + trainerId
                        )
                );

        TrainerExperience experience =
                new TrainerExperience();

        experience.setTrainer(trainer);

        setExperienceData(
                experience,
                request
        );

        return experienceRepository.save(
                experience
        );
    }

    // =========================================================
    // UPDATE EXPERIENCE
    // =========================================================

    public TrainerExperience updateExperience(
            Long experienceId,
            TrainerExperienceRequest request) {

        if (experienceId == null || experienceId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid experience ID: "
                            + experienceId
            );
        }

        if (request == null) {
            throw new IllegalArgumentException(
                    "Experience request cannot be null"
            );
        }

        TrainerExperience experience =
                experienceRepository.findById(experienceId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Experience record not found with id: "
                                                + experienceId
                                )
                        );

        setExperienceData(
                experience,
                request
        );

        return experienceRepository.save(
                experience
        );
    }

    // =========================================================
    // DELETE EXPERIENCE
    // =========================================================

    public void deleteExperience(Long experienceId) {

        if (experienceId == null || experienceId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid experience ID: "
                            + experienceId
            );
        }

        if (!experienceRepository.existsById(experienceId)) {

            throw new RuntimeException(
                    "Experience record not found with id: "
                            + experienceId
            );
        }

        experienceRepository.deleteById(
                experienceId
        );
    }

    // =========================================================
    // EXPERIENCE SETTER
    // =========================================================

    private void setExperienceData(
            TrainerExperience experience,
            TrainerExperienceRequest request) {

        experience.setCompanyName(
                request.getCompanyName()
        );

        experience.setDesignation(
                request.getDesignation()
        );

        experience.setEmploymentType(
                request.getEmploymentType()
        );

        experience.setLocation(
                request.getLocation()
        );

        experience.setStartDate(
                request.getStartDate()
        );

        experience.setEndDate(
                request.getEndDate()
        );

        experience.setIsCurrent(
                request.getIsCurrent()
        );

        experience.setExperienceYears(
                request.getExperienceYears()
        );

        experience.setJobDescription(
                request.getJobDescription()
        );

        experience.setResponsibilities(
                request.getResponsibilities()
        );

        experience.setTechnologiesUsed(
                request.getTechnologiesUsed()
        );
    }

    // =========================================================
    // DETAILS MAPPER
    // =========================================================

    private TrainerDetailsResponse mapDetails(
            TrainerDetails details) {

        TrainerDetailsResponse response =
                new TrainerDetailsResponse();

        response.setId(
                details.getId()
        );

        response.setProfessionalTitle(
                details.getProfessionalTitle()
        );

        response.setProfileSummary(
                details.getProfileSummary()
        );

        response.setCurrentOrganization(
                details.getCurrentOrganization()
        );

        response.setCurrentDesignation(
                details.getCurrentDesignation()
        );

        response.setTotalExperience(
                details.getTotalExperience()
        );

        response.setTrainingExperience(
                details.getTrainingExperience()
        );

        response.setIndustryExperience(
                details.getIndustryExperience()
        );

        response.setTechnicalSkills(
                details.getTechnicalSkills()
        );

        response.setProgrammingLanguages(
                details.getProgrammingLanguages()
        );

        response.setFrameworks(
                details.getFrameworks()
        );

        response.setDatabaseTechnologies(
                details.getDatabaseTechnologies()
        );

        response.setCloudTools(
                details.getCloudTools()
        );

        response.setDevopsTools(
                details.getDevopsTools()
        );

        // =====================================================
        // CERTIFICATIONS
        // =====================================================

        response.setCertifications(
                details.getCertifications()
        );

        response.setAchievements(
                details.getAchievements()
        );

        response.setNotableProjects(
                details.getNotableProjects()
        );

        response.setLinkedinUrl(
                details.getLinkedinUrl()
        );

        response.setGithubUrl(
                details.getGithubUrl()
        );

        response.setPortfolioUrl(
                details.getPortfolioUrl()
        );

        response.setLanguagesKnown(
                details.getLanguagesKnown()
        );

        response.setTeachingMode(
                details.getTeachingMode()
        );

        response.setPreferredLocations(
                details.getPreferredLocations()
        );

        /*
         * Profile picture bytes intentionally NOT added
         * to TrainerDetailsResponse.
         *
         * Picture will be served through separate endpoint.
         */

        return response;
    }

    // =========================================================
    // EDUCATION MAPPER
    // =========================================================

    private TrainerEducationResponse mapEducation(
            TrainerEducation education) {

        TrainerEducationResponse response =
                new TrainerEducationResponse();

        response.setId(
                education.getId()
        );

        response.setDegree(
                education.getDegree()
        );

        response.setSpecialization(
                education.getSpecialization()
        );

        response.setUniversity(
                education.getUniversity()
        );

        response.setCollege(
                education.getCollege()
        );

        response.setStartYear(
                education.getStartYear()
        );

        response.setEndYear(
                education.getEndYear()
        );

        response.setPercentage(
                education.getPercentage()
        );

        response.setCgpa(
                education.getCgpa()
        );

        response.setEducationType(
                education.getEducationType()
        );

        response.setDescription(
                education.getDescription()
        );

        return response;
    }

    // =========================================================
    // EXPERIENCE MAPPER
    // =========================================================

    private TrainerExperienceResponse mapExperience(
            TrainerExperience experience) {

        TrainerExperienceResponse response =
                new TrainerExperienceResponse();

        response.setId(
                experience.getId()
        );

        response.setCompanyName(
                experience.getCompanyName()
        );

        response.setDesignation(
                experience.getDesignation()
        );

        response.setEmploymentType(
                experience.getEmploymentType()
        );

        response.setLocation(
                experience.getLocation()
        );

        response.setStartDate(
                experience.getStartDate()
        );

        response.setEndDate(
                experience.getEndDate()
        );

        response.setIsCurrent(
                experience.getIsCurrent()
        );

        response.setExperienceYears(
                experience.getExperienceYears()
        );

        response.setJobDescription(
                experience.getJobDescription()
        );

        response.setResponsibilities(
                experience.getResponsibilities()
        );

        response.setTechnologiesUsed(
                experience.getTechnologiesUsed()
        );

        return response;
    }

    // =========================================================
    // GET TRAINER DETAILS FOR RESUME DOWNLOAD
    // =========================================================

    @Transactional(readOnly = true)
    public TrainerDetails getTrainerDetailsForResume(Long trainerId) {

        validateTrainerId(trainerId);

        return detailsRepository.findByTrainerId(trainerId)
                .orElse(null);
    }

    // =========================================================
    // UPLOAD / UPDATE TRAINER RESUME
    // =========================================================

    public TrainerDetails uploadTrainerResume(
            Long trainerId,
            MultipartFile file) throws IOException {

        validateTrainerId(trainerId);

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a resume file."
            );
        }

        // Allow PDF and common Word documents.
        String contentType = file.getContentType();

        boolean allowedType =
                contentType != null &&
                (
                    contentType.equalsIgnoreCase("application/pdf") ||
                    contentType.equalsIgnoreCase(
                            "application/msword") ||
                    contentType.equalsIgnoreCase(
                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                );

        if (!allowedType) {
            throw new IllegalArgumentException(
                    "Only PDF, DOC and DOCX resumes are allowed."
            );
        }

        // Maximum file size: 5 MB.
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Resume size must not exceed 5 MB."
            );
        }

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Trainer not found with id: " + trainerId
                        )
                );

        TrainerDetails details =
                detailsRepository.findByTrainerId(trainerId)
                        .orElse(null);

        if (details == null) {
            details = new TrainerDetails();
            details.setTrainer(trainer);
        }

        details.setResumeData(file.getBytes());
        details.setResumeType(contentType);

        return detailsRepository.save(details);
    }

    // =========================================================
    // VALIDATE TRAINER ID
    // =========================================================

    private void validateTrainerId(Long trainerId) {

        if (trainerId == null || trainerId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid trainer ID: " + trainerId
            );
        }
    }
}