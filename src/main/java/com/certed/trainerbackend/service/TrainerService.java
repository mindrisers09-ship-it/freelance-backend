
package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.NotificationRequestDTO;
import com.certed.trainerbackend.entity.NotificationType;
import com.certed.trainerbackend.entity.PartnerStatus;
import com.certed.trainerbackend.entity.Trainer;
import com.certed.trainerbackend.entity.User;
import com.certed.trainerbackend.repository.TrainerRepository;
import com.certed.trainerbackend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class TrainerService {

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private EmailService emailService;

    // =====================================================
    // SAVE TRAINER + SEND PENDING APPROVAL EMAIL
    // =====================================================

   
public Trainer saveTrainer(
        Trainer trainer,
        MultipartFile resume
) throws IOException {

    if (trainer == null) {
        throw new IllegalArgumentException(
            "Trainer data is required"
        );
    }

    if (trainer.getEmail() == null
            || trainer.getEmail().isBlank()) {
        throw new IllegalArgumentException(
            "Trainer email is required"
        );
    }

    // Normalize email before checking for duplicates.
    String email = trainer.getEmail()
        .trim()
        .toLowerCase(java.util.Locale.ROOT);

    trainer.setEmail(email);

    // Check User table for an existing email.
    if (userRepository.existsByEmailIgnoreCase(email)) {
        throw new IllegalArgumentException(
            "EMAIL_ALREADY_REGISTERED"
        );
    }

    // Check Trainer table for an existing email.
    

    if (trainer.getPhone() != null) {
        trainer.setPhone(trainer.getPhone().trim());
    }

    // Every new trainer registration starts as PENDING.
    trainer.setStatus(PartnerStatus.PENDING);

    // Preserve optional resume upload.
    if (resume != null && !resume.isEmpty()) {

        trainer.setResumeName(
            sanitizeFileName(resume.getOriginalFilename())
        );

        String contentType = resume.getContentType();

        trainer.setResumeType(
            contentType != null && !contentType.isBlank()
                ? contentType
                : "application/octet-stream"
        );

        trainer.setResumeData(resume.getBytes());
    }

    // Save trainer profile.
    Trainer savedTrainer = trainerRepository.save(trainer);

    // Notify administrators about the new registration.
    sendTrainerRegisteredNotification(savedTrainer);

    // Send pending approval email without failing registration
    // if the email service encounters an error.
    try {
        emailService.sendTrainerPendingApprovalEmail(
            savedTrainer.getEmail(),
            savedTrainer.getName()
        );
    } catch (Exception e) {
        System.err.println(
            "Trainer pending approval email failed for "
                + savedTrainer.getEmail()
                + ": " + e.getMessage()
        );
    }

    return savedTrainer;
}

    // =====================================================
    // ADMIN NOTIFICATION: NEW TRAINER
    // =====================================================

    private void sendTrainerRegisteredNotification(
            Trainer trainer
    ) {

        try {
            List<User> admins =
                userRepository.findByRole("ADMIN");

            for (User admin : admins) {

                NotificationRequestDTO notification =
                    new NotificationRequestDTO();

                notification.setUserId(admin.getId());
                notification.setRole("ADMIN");
                notification.setTitle("New Trainer Registered");
                notification.setMessage(
                    trainer.getName()
                        + " has registered as a trainer."
                );
                notification.setNotificationType(
                    NotificationType.TRAINER_REGISTERED
                );
                notification.setReferenceId(trainer.getId());
                notification.setReferenceType("TRAINER");

                notificationService.createNotification(
                    notification
                );
            }

        } catch (Exception e) {
            System.err.println(
                "Trainer registration notification failed: "
                    + e.getMessage()
            );
        }
    }

    // =====================================================
    // GET ALL TRAINERS
    // =====================================================

    @Transactional(readOnly = true)
    public List<Trainer> getAllTrainers() {
        return trainerRepository.findAll();
    }

    // =====================================================
    // GET TRAINER BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public Trainer getTrainerById(Long id) {

        return trainerRepository.findById(id)
            .orElseThrow(
                () -> new RuntimeException(
                    "Trainer not found with ID: " + id
                )
            );
    }

    // =====================================================
    // UPDATE COMPLETE TRAINER
    // =====================================================

    public Trainer updateTrainer(
            Long id,
            Trainer data
    ) {

        if (data == null) {
            throw new IllegalArgumentException(
                "Trainer update data is required"
            );
        }

        Trainer trainer = trainerRepository.findById(id)
            .orElseThrow(
                () -> new RuntimeException(
                    "Trainer not found with ID: " + id
                )
            );

        // BASIC DETAILS
        if (data.getName() != null) {
            trainer.setName(data.getName().trim());
        }

        if (data.getPhone() != null) {
            trainer.setPhone(data.getPhone().trim());
        }

        if (data.getSecondaryPhone() != null) {
            trainer.setSecondaryPhone(data.getSecondaryPhone());
        }

        if (data.getEmail() != null) {

            if (data.getEmail().isBlank()) {
                throw new IllegalArgumentException(
                    "Trainer email cannot be blank"
                );
            }

            trainer.setEmail(
                data.getEmail().trim().toLowerCase()
            );
        }

        if (data.getSecondaryEmail() != null) {
            trainer.setSecondaryEmail(data.getSecondaryEmail());
        }

        // AGE AND EXPERIENCE
        if (data.getAge() != null) {
            trainer.setAge(data.getAge());
        }

        if (data.getExperience() != null) {
            trainer.setExperience(data.getExperience());
        }

        // ADDRESS
        if (data.getState() != null) {
            trainer.setState(data.getState());
        }

        if (data.getCity() != null) {
            trainer.setCity(data.getCity());
        }

        if (data.getPincode() != null) {
            trainer.setPincode(data.getPincode());
        }

        // PROFESSIONAL DETAILS
        if (data.getSkills() != null) {
            trainer.setSkills(data.getSkills());
        }

        if (data.getProfessionalType() != null) {
            trainer.setProfessionalType(
                data.getProfessionalType()
            );
        }

        if (data.getSubjects() != null) {
            trainer.setSubjects(data.getSubjects());
        }

        if (data.getClasses() != null) {
            trainer.setClasses(data.getClasses());
        }

        if (data.getEducation() != null) {
            trainer.setEducation(data.getEducation());
        }
        // PROFESSIONAL SUMMARY
if (data.getProfessionalSummary() != null) {
    trainer.setProfessionalSummary(
        data.getProfessionalSummary()
    );
}

// EXPERIENCE DETAILS
if (data.getExperienceDetails() != null) {
    trainer.setExperienceDetails(
        data.getExperienceDetails()
    );
}

// EDUCATION DETAILS
if (data.getEducationDetails() != null) {
    trainer.setEducationDetails(
        data.getEducationDetails()
    );
}

        if (data.getBoard() != null) {
            trainer.setBoard(data.getBoard());
        }

        if (data.getTeachingMode() != null) {
            trainer.setTeachingMode(data.getTeachingMode());
        }

        if (data.getExamSpecialization() != null) {
            trainer.setExamSpecialization(
                data.getExamSpecialization()
            );
        }

        // OTHER DETAILS
        if (data.getSource() != null) {
            trainer.setSource(data.getSource());
        }

        if (data.getRate() != null) {
            trainer.setRate(data.getRate());
        }

        if (data.getRemark() != null) {
            trainer.setRemark(data.getRemark());
        }

        // RESUME METADATA
        if (data.getResumeName() != null) {
            trainer.setResumeName(data.getResumeName());
        }

        if (data.getResumeType() != null) {
            trainer.setResumeType(data.getResumeType());
        }

        if (data.getResumeData() != null
                && data.getResumeData().length > 0) {
            trainer.setResumeData(data.getResumeData());
        }

        // STATUS CHANGES
        if (data.getStatus() != null
                && data.getStatus() != trainer.getStatus()) {

            trainer.setStatus(data.getStatus());

           if (data.getStatus() == PartnerStatus.REJECTED) {
    throw new IllegalArgumentException(
        "Use the status update endpoint with a rejection reason."
    );
}

handleTrainerStatus(
    trainer,
    data.getStatus(),
    null
);
        }

        return trainerRepository.save(trainer);
    }

    // =====================================================
    // UPDATE ONLY TRAINER STATUS
    // =====================================================

   
public Trainer updateTrainerStatus(
        Long id,
        PartnerStatus status,
        String reason
) {

    if (status == null) {
        throw new IllegalArgumentException(
            "Status cannot be null"
        );
    }

    if (status == PartnerStatus.REJECTED
            && (reason == null || reason.isBlank())) {
        throw new IllegalArgumentException(
            "Rejection reason is required"
        );
    }

    Trainer trainer = trainerRepository.findById(id)
        .orElseThrow(
            () -> new RuntimeException(
                "Trainer not found with ID: " + id
            )
        );

    boolean statusChanged =
        trainer.getStatus() != status;

    if (statusChanged) {

        trainer.setStatus(status);

        if (status == PartnerStatus.REJECTED) {
            trainer.setRejectionReason(reason.trim());
        }

        handleTrainerStatus(
            trainer,
            status,
            status == PartnerStatus.REJECTED
                ? reason.trim()
                : null
        );
    }

    return trainerRepository.save(trainer);
}

    // =====================================================
    // HANDLE STATUS CHANGES
    // =====================================================

    // =====================================================
// HANDLE STATUS CHANGES
// =====================================================

private void handleTrainerStatus(
        Trainer trainer,
        PartnerStatus status,
        String reason
) {

    if (status == PartnerStatus.APPROVED) {

        createOrEnableTrainerUser(trainer);
        sendTrainerApprovedNotification(trainer);
        return;
    }

    if (status == PartnerStatus.REJECTED) {

        disableTrainerUser(trainer);
        sendTrainerRejectedNotification(trainer, reason);
    }

    if (status == PartnerStatus.BLOCKED
            || status == PartnerStatus.INACTIVE) {

        disableTrainerUser(trainer);
    }

    // Send status update email.
    try {
        if (trainer.getEmail() != null
                && !trainer.getEmail().isBlank()) {

            emailService.sendTrainerStatusUpdateEmail(
                trainer.getEmail().trim(),
                trainer.getName(),
                status.name(),
                status == PartnerStatus.REJECTED
                        ? reason
                        : null
            );
        }

    } catch (Exception e) {
        System.err.println(
            "Trainer status update email failed for "
                + trainer.getEmail()
                + ": " + e.getMessage()
        );
    }
}

   // APPROVED NOTIFICATION
    // =====================================================

    private void sendTrainerApprovedNotification(
            Trainer trainer
    ) {

        if (trainer.getEmail() == null
                || trainer.getEmail().isBlank()) {
            return;
        }

        Optional<User> user = userRepository.findByEmailIgnoreCase(
    trainer.getEmail().trim()
);

        if (user.isEmpty()) {
            return;
        }

        try {
            NotificationRequestDTO notification =
                new NotificationRequestDTO();

            notification.setUserId(user.get().getId());
            notification.setRole("TRAINER");
            notification.setTitle("Trainer Profile Approved");
            notification.setMessage(
                "Congratulations! Your trainer profile has been approved."
            );
            notification.setNotificationType(
                NotificationType.TRAINER_APPROVED
            );
            notification.setReferenceId(trainer.getId());
            notification.setReferenceType("TRAINER");

            notificationService.createNotification(notification);

        } catch (Exception e) {
            System.err.println(
                "Trainer approval notification failed: "
                    + e.getMessage()
            );
        }
    }

    // =====================================================
    // REJECTED NOTIFICATION
    // =====================================================

  
private void sendTrainerRejectedNotification(
        Trainer trainer,
        String reason
) {

    if (trainer.getEmail() == null
            || trainer.getEmail().isBlank()) {
        return;
    }

    Optional<User> user = userRepository.findByEmailIgnoreCase(
        trainer.getEmail().trim()
    );

    if (user.isEmpty()) {
        return;
    }

    try {
        NotificationRequestDTO notification =
            new NotificationRequestDTO();

        notification.setUserId(user.get().getId());
        notification.setRole("TRAINER");
        notification.setTitle("Trainer Profile Rejected");

        notification.setMessage(
            "Your trainer profile has been rejected. "
                + "Reason: " + reason
        );

        notification.setNotificationType(
            NotificationType.TRAINER_REJECTED
        );
        notification.setReferenceId(trainer.getId());
        notification.setReferenceType("TRAINER");

        notificationService.createNotification(notification);

    } catch (Exception e) {
        System.err.println(
            "Trainer rejection notification failed: "
                + e.getMessage()
        );
    }
}

    // =====================================================
    // CREATE OR ENABLE TRAINER LOGIN
    // =====================================================

private void createOrEnableTrainerUser(Trainer trainer) {

    if (trainer.getEmail() == null || trainer.getEmail().isBlank()) {
        throw new IllegalArgumentException(
            "Trainer email is required to create login"
        );
    }

    String email = trainer.getEmail().trim().toLowerCase(
        java.util.Locale.ROOT
    );

    Optional<User> existingUser =
        userRepository.findByEmailIgnoreCase(email);

    String generatedPassword = generatePassword();

    if (existingUser.isPresent()) {

        User user = existingUser.get();

        user.setEnabled(true);
        user.setRole("TRAINER");
        user.setFullName(trainer.getName());
        user.setPassword(
            passwordEncoder.encode(generatedPassword)
        );

        userRepository.save(user);

    } else {

        User user = new User();

        user.setFullName(trainer.getName());
        user.setEmail(email);
        user.setPassword(
            passwordEncoder.encode(generatedPassword)
        );
        user.setRole("TRAINER");
        user.setEnabled(true);

        userRepository.save(user);
    }

    try {
        emailService.sendTrainerCredentials(
            email,
            trainer.getName(),
            generatedPassword
        );
    } catch (Exception e) {
        System.err.println(
            "Trainer credentials email failed for "
                + email + ": " + e.getMessage()
        );
    }
}

    // =====================================================
    // DISABLE TRAINER LOGIN
    // =====================================================

    private void disableTrainerUser(
            Trainer trainer
    ) {

        if (trainer.getEmail() == null
                || trainer.getEmail().isBlank()) {
            return;
        }

        String email = trainer.getEmail()
            .trim()
            .toLowerCase();

        Optional<User> existingUser =
            userRepository.findByEmail(email);

        if (existingUser.isPresent()) {

            User user = existingUser.get();

            user.setEnabled(false);

            userRepository.save(user);
        }
    }

    // =====================================================
    // GENERATE TEMPORARY PASSWORD
    // =====================================================

    private String generatePassword() {
        return "Certed@"
            + UUID.randomUUID().toString().substring(0, 8);
    }

    // =====================================================
    // DELETE TRAINER
    // =====================================================

    public void deleteTrainer(Long id) {

        if (!trainerRepository.existsById(id)) {
            throw new RuntimeException(
                "Trainer not found with ID: " + id
            );
        }

        trainerRepository.deleteById(id);
    }

    // =====================================================
    // FILE NAME SANITIZATION
    // =====================================================

    private String sanitizeFileName(String fileName) {

        if (fileName == null || fileName.isBlank()) {
            return "trainer-resume";
        }

        return fileName
            .replace("\"", "")
            .replace("\r", "")
            .replace("\n", "")
            .replace("/", "_")
            .replace("\\", "_");
    }
}
