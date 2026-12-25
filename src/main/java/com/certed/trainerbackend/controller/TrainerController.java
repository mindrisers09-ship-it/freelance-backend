
package com.certed.trainerbackend.controller;
import java.security.Principal;

import com.certed.trainerbackend.entity.PartnerStatus;
import com.certed.trainerbackend.entity.SubscriptionPurchase;
import com.certed.trainerbackend.entity.Trainer;
import org.springframework.http.ContentDisposition;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpHeaders;
import java.time.LocalDateTime;
import com.certed.trainerbackend.entity.Partner;
import com.certed.trainerbackend.repository.PartnerRepository;
import org.springframework.http.MediaType;

import com.certed.trainerbackend.entity.PartnerResumeView;
import java.util.List;

import java.util.Map;
import com.certed.trainerbackend.service.TrainerService;
import com.certed.trainerbackend.service.PartnerResumeDownloadService;
import com.certed.trainerbackend.service.PartnerResumeViewService;
import com.certed.trainerbackend.service.SubscriptionUsageService;
import com.certed.trainerbackend.exception.QuotaExceededException;
import com.certed.trainerbackend.dto.NotificationRequestDTO;
import com.certed.trainerbackend.dto.NotificationResponseDTO;
import com.certed.trainerbackend.entity.NotificationType;
import com.certed.trainerbackend.entity.PartnerResumeView;
import com.certed.trainerbackend.entity.User;
import com.certed.trainerbackend.repository.UserRepository;
import com.certed.trainerbackend.service.NotificationService;
import com.certed.trainerbackend.dto.NotificationRequestDTO;
import com.certed.trainerbackend.entity.NotificationType;
import com.certed.trainerbackend.entity.User;
import com.certed.trainerbackend.service.NotificationService;
import com.certed.trainerbackend.repository.UserRepository;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import java.util.Map;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;
// import java.util.Optional;

import com.certed.trainerbackend.entity.Job;
import com.certed.trainerbackend.entity.JobInvitation;
import com.certed.trainerbackend.repository.JobRepository;
import com.certed.trainerbackend.repository.JobInvitationRepository;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/trainers")
@CrossOrigin(origins = "*")
public class TrainerController {

    @Autowired
    private TrainerService trainerService;

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
private PartnerResumeViewService partnerResumeViewService;

@Autowired
private SubscriptionUsageService subscriptionUsageService;
@Autowired
private PartnerResumeDownloadService partnerResumeDownloadService;
@Autowired
private NotificationService notificationService;

@Autowired
private JobRepository jobRepository;

@Autowired
private JobInvitationRepository jobInvitationRepository;

@Autowired
private UserRepository userRepository;


@Autowired
private PartnerRepository partnerRepository;
    // =====================================================
    // SAVE TRAINER + OPTIONAL RESUME
    // POST /api/trainers/save
    // =====================================================
// =====================================================
// RECORD JOB INVITE
// POST /api/trainers/{id}/invite?partnerUserId=56
// =====================================================
// =====================================================
// DOWNLOAD OWN TRAINER RESUME
// GET /api/trainers/{id}/resume-file
// =====================================================
@GetMapping("/invitations/{invitationId}")
public ResponseEntity<?> getTrainerInvitation(
        @PathVariable Long invitationId,
        @RequestParam Long trainerUserId) {

    return jobInvitationRepository
            .findByIdAndTrainerUserId(
                    invitationId,
                    trainerUserId
            )
            .<ResponseEntity<?>>map(invitation ->
                    ResponseEntity.ok(invitation)
            )
            .orElseGet(() ->
                    ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of(
                                    "success", false,
                                    "message", "Invitation not found"
                            ))
            );
}



@GetMapping("/my-invitations")
public ResponseEntity<?> getMyInvitations(
        @RequestParam Long trainerUserId) {

    try {
        List<JobInvitation> invitations =
                jobInvitationRepository
                        .findByTrainerUserIdOrderByCreatedAtDesc(
                                trainerUserId
                        );

        return ResponseEntity.ok(invitations);

    } catch (Exception e) {
        e.printStackTrace();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "success", false,
                        "message", "Unable to fetch invitations"
                ));
    }
}



//  =====================================================
// SEND TRAINER INVITATION + NOTIFY TRAINER
// POST /api/trainers/{id}/invite?partnerUserId=56
// =====================================================
// PUT /api/trainers/{id}/resume-file

      





@PostMapping("/{id}/invite")
@Transactional
public ResponseEntity<?> sendTrainerInvite(
        @PathVariable Long id,
        @RequestParam Long partnerUserId,
        @RequestParam Long jobId,
        @RequestParam(required = false) String message) {

    try {
        Trainer trainer = trainerService.getTrainerById(id);

        

        if (trainer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false,
                            "message", "Trainer not found"));
        }

        User partnerUser = userRepository.findById(partnerUserId)
                .orElse(null);

        if (partnerUser == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false,
                            "message", "Partner account not found"));
        }

        Job job = jobRepository.findById(jobId).orElse(null);

        if (job == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false,
                            "message", "Selected job not found"));
        }

        if (!partnerUserId.equals(job.getPostedBy())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false,
                            "message", "This job does not belong to the partner"));
        }

        // Prevent invitations after the application deadline.
LocalDateTime deadline = job.getApplicationDeadline();

if (deadline != null && !LocalDateTime.now().isBefore(deadline)) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of(
                    "success", false,
                    "code", "JOB_DEADLINE_PASSED",
                    "message", "The invitation deadline has passed. You can no longer invite trainers for this job."
            ));
}

        // Keep job approval validation unchanged.
        if (job.getStatus() != PartnerStatus.APPROVED) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false,
                            "message", "Only approved jobs can receive invitations"));
        }

        if (trainer.getEmail() == null ||
                trainer.getEmail().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false,
                            "message", "Trainer email is missing"));
        }

        Optional<User> trainerUserOptional =
                userRepository.findByEmail(
                        trainer.getEmail().trim().toLowerCase()
                );

        if (trainerUserOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false,
                            "message", "Trainer login account not found"));
        }

        User trainerUser = trainerUserOptional.get();

        if (jobInvitationRepository.existsByTrainerIdAndJobId(id, jobId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("success", false,
                            "message", "An invitation already exists for this trainer and job"));
        }

        // Save invitation directly as PENDING for trainer response.
        JobInvitation invitation = new JobInvitation();
        invitation.setTrainerId(id);
        invitation.setTrainerUserId(trainerUser.getId());
        invitation.setPartnerUserId(partnerUserId);
        invitation.setJobId(jobId);
        invitation.setInvitationMessage(
                message == null ? "" : message.trim()
        );
        invitation.setStatus("PENDING");

        JobInvitation savedInvitation =
                jobInvitationRepository.saveAndFlush(invitation);

        // Notify trainer immediately. No admin approval required.
        NotificationRequestDTO notification =
                new NotificationRequestDTO();

        notification.setUserId(trainerUser.getId());
        notification.setRole("TRAINER");
        notification.setTitle("New Job Invitation");

        // Fetch partner company details using partner account email.
Partner partner = partnerRepository
        .findByEmailIgnoreCase(partnerUser.getEmail())
        .orElse(null);

// Get company name.
String companyName = "a partner company";

if (partner != null
        && partner.getCompanyName() != null
        && !partner.getCompanyName().isBlank()) {

    companyName = partner.getCompanyName().trim();
}

// Prepare notification message.
String notificationMessage =
        "You have received a new job invitation from "
                + companyName
                + " for: "
                + job.getJobTitle();

// Include optional invitation message.
if (savedInvitation.getInvitationMessage() != null
        && !savedInvitation.getInvitationMessage().isBlank()) {

    notificationMessage += " Message: "
            + savedInvitation.getInvitationMessage();
}

        notification.setMessage(notificationMessage);
        notification.setNotificationType(NotificationType.JOB_INVITE);
        notification.setReferenceId(savedInvitation.getId());
        notification.setReferenceType("JOB_INVITATION");

        notificationService.createNotification(notification);

        // Consume partner invitation quota.
        subscriptionUsageService.incrementUsage(
                partnerUserId,
                SubscriptionPurchase.UserType.PARTNER,
                "JOB_INVITE"
        );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Invitation sent directly to trainer",
                "invitationId", savedInvitation.getId(),
                "status", savedInvitation.getStatus()
        ));

    } catch (QuotaExceededException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                        "success", false,
                        "code", "QUOTA_EXCEEDED",
                        "message", e.getMessage()
                ));

    } catch (Exception e) {
        e.printStackTrace();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "success", false,
                        "error", e.getClass().getSimpleName(),
                        "message", e.getMessage() != null
                                ? e.getMessage()
                                : "Unable to send invitation"
                ));
    }
}

 
@PostMapping(
    value = "/save",
    consumes = MediaType.MULTIPART_FORM_DATA_VALUE
)
public ResponseEntity<?> saveTrainer(
        @RequestPart("trainer") String trainerJson,
        @RequestPart(value = "resume", required = false)
        MultipartFile resume) {

    try {
        Trainer trainer = objectMapper.readValue(
            trainerJson,
            Trainer.class
        );

        trainer.setStatus(PartnerStatus.APPROVED);

        Trainer saved = trainerService.saveTrainer(
            trainer,
            resume
        );

        return ResponseEntity.ok(saved);

    } catch (IllegalArgumentException e) {

        if ("EMAIL_ALREADY_REGISTERED".equals(e.getMessage())) {
            return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of(
                    "success", false,
                    "message", "EMAIL_ALREADY_REGISTERED"
                ));
        }

        return ResponseEntity
            .badRequest()
            .body(Map.of(
                "success", false,
                "message", getErrorMessage(
                    e,
                    "Unable to save trainer"
                )
            ));

    } catch (Exception e) {
        e.printStackTrace();

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(Map.of(
                "success", false,
                "message", getErrorMessage(
                    e,
                    "Unable to save trainer"
                )
            ));
    }
}

    // =====================================================
    // GET ALL TRAINERS
    // GET /api/trainers/all
    // =====================================================

@GetMapping("/recent-views")
public ResponseEntity<?> getRecentViews(Principal principal) {
    try {
        if (principal == null || principal.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "success", false,
                            "message", "Please login first"
                    ));
        }

        // Resolve the authenticated user's account.
        Optional<User> userOptional =
                userRepository.findByEmail(principal.getName());

        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "success", false,
                            "message", "User account not found"
                    ));
        }

        User user = userOptional.get();
        Long partnerUserId = user.getId();

        List<PartnerResumeView> views =
                partnerResumeViewService.getRecentProfileViews(
                        partnerUserId
                );

        List<Map<String, Object>> result = views.stream()
                .map(view -> {
                    Trainer trainer = trainerService.getTrainerById(
                            view.getTrainerId()
                    );

                    if (trainer == null) {
                        return null;
                    }

                    Map<String, Object> item = new java.util.LinkedHashMap<>();
                    item.put("trainerId", trainer.getId());
                    item.put("trainerName", trainer.getName());
                    item.put("skills", trainer.getSkills());
                    item.put("city", trainer.getCity());
                    item.put("state", trainer.getState());
                    item.put("location", String.join(", ",
                            java.util.stream.Stream.of(
                                    trainer.getCity(),
                                    trainer.getState()
                            )
                            .filter(value ->
                                    value != null && !value.isBlank())
                            .toList()
                    ));
                    item.put("viewedAt", view.getViewedAt());

                    return item;
                })
                .filter(java.util.Objects::nonNull)
                .toList();

        return ResponseEntity.ok(result);

    } catch (Exception e) {
        e.printStackTrace();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "success", false,
                        "message", "Unable to fetch recent profile views"
                ));
    }
}

    @GetMapping("/all")
    public ResponseEntity<?> getAllTrainers() {
        try {
            return ResponseEntity.ok(
                trainerService.getAllTrainers()
            );

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "success", false,
                    "message", getErrorMessage(
                        e,
                        "Unable to fetch trainers"
                    )
                ));
        }
    }


    // =====================================================
// GET ONLY APPROVED TRAINERS FOR PUBLIC HOME PAGE
// GET /api/trainers/approved
// =====================================================


@GetMapping("/approved")
public ResponseEntity<?> getApprovedTrainers() {
    try {
        List<Trainer> trainers = trainerService.getAllTrainers()
                .stream()
                .filter(trainer ->
                        trainer.getStatus() == PartnerStatus.APPROVED
                )
                .toList();

        return ResponseEntity.ok(trainers);

    } catch (Exception e) {
        e.printStackTrace();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "success", false,
                        "message", "Unable to fetch approved trainers"
                ));
    }
}

 // =====================================================
    // GET TRAINER BY ID
    // GET /api/trainers/{id}
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getTrainerById(
            @PathVariable Long id) {

        try {
            Trainer trainer = trainerService.getTrainerById(id);

            if (trainer == null) {
                return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                        "success", false,
                        "message", "Trainer not found"
                    ));
            }

            return ResponseEntity.ok(trainer);

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "success", false,
                    "message", getErrorMessage(
                        e,
                        "Unable to fetch trainer"
                    )
                ));
        }
    }
    // =====================================================
// RECORD PARTNER PROFILE VIEW
// POST /api/trainers/{id}/view?partnerUserId=56
// =====================================================

@PostMapping("/{id}/view")
public ResponseEntity<?> recordProfileView(
        @PathVariable Long id,
        @RequestParam Long partnerUserId) {

    try {
        Trainer trainer = trainerService.getTrainerById(id);

        if (trainer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "success", false,
                            "message", "Trainer not found"
                    ));
        }

        boolean newlyRecorded =
                partnerResumeViewService.recordProfileView(
                        partnerUserId, id
                );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "alreadyViewed", !newlyRecorded,
                "message", newlyRecorded
                        ? "Profile view recorded"
                        : "You have already viewed this trainer"
        ));

    } catch (QuotaExceededException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                        "success", false,
                        "code", "QUOTA_EXCEEDED",
                        "message", e.getMessage()
                ));

    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "success", false,
                        "message", getErrorMessage(
                                e, "Unable to record profile view"
                        )
                ));
    }
}

    // =====================================================
    // UPDATE COMPLETE TRAINER
    // PUT /api/trainers/{id}
    // =====================================================
// =====================================================
// RECORD PARTNER PROFILE DOWNLOAD
// POST /api/trainers/{id}/profile-download?partnerUserId=56
// =====================================================

@PostMapping("/{id}/profile-download")
public ResponseEntity<?> recordProfileDownload(
        @PathVariable Long id,
        @RequestParam Long partnerUserId) {

    try {
        Trainer trainer = trainerService.getTrainerById(id);

        if (trainer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "success", false,
                            "message", "Trainer not found"
                    ));
        }

        boolean newlyRecorded =
                partnerResumeDownloadService.recordDownload(
                        partnerUserId,
                        id
                );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "alreadyDownloaded", !newlyRecorded,
                "quotaConsumed", newlyRecorded,
                "message", newlyRecorded
                        ? "Profile download recorded successfully"
                        : "This Profile download was already recorded"
        ));

    } catch (QuotaExceededException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                        "success", false,
                        "code", "QUOTA_EXCEEDED",
                        "message", e.getMessage()
                ));

    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "success", false,
                        "message", getErrorMessage(
                                e,
                                "Unable to record Profile download"
                        )
                ));
    }
}
    @PutMapping(
    value = "/{id}",
    consumes = MediaType.APPLICATION_JSON_VALUE,
    produces = MediaType.APPLICATION_JSON_VALUE
)
public ResponseEntity<?> updateTrainer(
        @PathVariable Long id,
        @RequestBody Trainer trainer) {

    try {
        if (trainer == null) {
            return ResponseEntity.badRequest().body(
                Map.of("success", false, "message", "Trainer data is required")
            );
        }

        Trainer updated = trainerService.updateTrainer(id, trainer);

        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of("success", false, "message", "Trainer not found")
            );
        }

        return ResponseEntity.ok(updated);

    } catch (Exception e) {
        e.printStackTrace();

        return ResponseEntity.badRequest().body(
            Map.of(
                "success", false,
                "message", getErrorMessage(e, "Unable to update trainer")
            )
        );
    }
}
    // =====================================================
    // UPDATE TRAINER STATUS
    // PUT /api/trainers/{id}/status
    // =====================================================

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateTrainerStatus(
            @PathVariable Long id,
            @RequestBody StatusRequest request) {

        try {
            if (request == null || request.getStatus() == null) {
                return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                        "success", false,
                        "message", "Status is required"
                    ));
            }

          Trainer updated = trainerService.updateTrainerStatus(
    id,
    request.getStatus(),
    request.getReason()
);

            if (updated == null) {
                return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                        "success", false,
                        "message", "Trainer not found"
                    ));
            }

            return ResponseEntity.ok(updated);

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .badRequest()
                .body(Map.of(
                    "success", false,
                    "message", getErrorMessage(
                        e,
                        "Invalid trainer status"
                    )
                ));

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                    "success", false,
                    "message", getErrorMessage(
                        e,
                        "Unable to update trainer status"
                    )
                ));
        }
    }

    // =====================================================
    // DOWNLOAD TRAINER RESUME
    // GET /api/trainers/resume/{id}
    // =====================================================

    //get and put
    
    // UPLOAD OR REPLACE TRAINER RESUME
    // PUT /api/trainers/{id}/resume-file

   @PutMapping(
    value = "/{id}/resume-file",
    consumes = MediaType.MULTIPART_FORM_DATA_VALUE
)
public ResponseEntity<?> uploadOwnResume(
        @PathVariable Long id,
        Principal principal,
        @RequestPart("resume") MultipartFile file) {

    try {
        // Verify login
        if (principal == null || principal.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("success", false, "message", "Please login first.")
            );
        }

        // Verify file
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(
                Map.of("success", false, "message", "Please select a resume file.")
            );
        }

        if (file.getSize() > 10L * 1024 * 1024) {
            return ResponseEntity.badRequest().body(
                Map.of("success", false, "message", "Resume must be smaller than 10 MB.")
            );
        }

        String filename = file.getOriginalFilename();

        if (filename == null ||
            !filename.toLowerCase(java.util.Locale.ROOT)
                .matches(".*\\.(pdf|doc|docx)$")) {

            return ResponseEntity.badRequest().body(
                Map.of("success", false, "message",
                    "Only PDF, DOC and DOCX files are allowed.")
            );
        }

        // Find trainer
        Trainer trainer = trainerService.getTrainerById(id);

        if (trainer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of("success", false, "message", "Trainer not found.")
            );
        }

        // Verify that logged-in user owns this trainer profile
        String loggedInEmail = principal.getName().trim();

        if (trainer.getEmail() == null ||
            !trainer.getEmail().trim().equalsIgnoreCase(loggedInEmail)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                Map.of("success", false,
                    "message", "You are not authorized to update this resume.")
            );
        }

        // Update only resume fields
        trainer.setResumeData(file.getBytes());
        trainer.setResumeName(filename);
        trainer.setResumeType(
            file.getContentType() != null
                ? file.getContentType()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE
        );

        trainerService.updateTrainer(id, trainer);

        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Resume uploaded successfully."
        ));

    } catch (Exception e) {
        e.printStackTrace();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            Map.of("success", false, "message", "Unable to upload resume.")
        );
    }
}
    // =====================================================
// DOWNLOAD TRAINER RESUME FOR PARTNER
// GET /api/trainers/resume/{id}?partnerUserId=56
// =====================================================

@GetMapping("/resume/{id}")
public ResponseEntity<?> downloadTrainerResumeForPartner(
        @PathVariable Long id,
        @RequestParam Long partnerUserId) {

    try {
        // 1. Find trainer
        Trainer trainer = trainerService.getTrainerById(id);

        if (trainer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "success", false,
                            "message", "Trainer not found."
                    ));
        }

        // 2. Check whether resume exists
        byte[] resumeData = trainer.getResumeData();

        if (resumeData == null || resumeData.length == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "success", false,
                            "message", "No resume is available for this trainer."
                    ));
        }

        // 3. Record download and check partner quota
        // Existing downloads are not charged again.
        partnerResumeDownloadService.recordDownload(
                partnerUserId,
                id
        );

        // 4. Prepare file details
        String filename = trainer.getResumeName() != null
                ? trainer.getResumeName()
                : "trainer-resume";

        String contentType = trainer.getResumeType() != null
                ? trainer.getResumeType()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        // 5. Return resume file
        return ResponseEntity.ok()
                .contentType(parseMediaTypeSafely(contentType))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(sanitizeFileName(filename))
                                .build()
                                .toString()
                )
                .body(resumeData);

    } catch (QuotaExceededException e) {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                        "success", false,
                        "code", "QUOTA_EXCEEDED",
                        "message", e.getMessage()
                ));

    } catch (Exception e) {
        e.printStackTrace();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "success", false,
                        "message", "Unable to download trainer resume."
                ));
    }
}

    // DOWNLOAD TRAINER RESUME
    // GET /api/trainers/{id}/resume-file

  

@GetMapping("/{id}/resume-file")
public ResponseEntity<?> downloadOwnResume(
        @PathVariable Long id,
        Principal principal) {

    try {
        // 1. Verify authentication
        if (principal == null || principal.getName() == null
                || principal.getName().isBlank()) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "success", false,
                            "message", "Please login first."
                    ));
        }

        // 2. Normalize JWT email
        String loggedInEmail = principal.getName()
                .trim()
                .toLowerCase(java.util.Locale.ROOT);

        // 3. Find trainer
        Trainer trainer = trainerService.getTrainerById(id);

        System.out.println("========== RESUME DOWNLOAD DEBUG ==========");
System.out.println("Requested Trainer ID: " + id);
System.out.println("Logged-in Email: " + principal.getName());

if (trainer != null) {
    System.out.println("Trainer Email: " + trainer.getEmail());
    System.out.println("Resume Name: " + trainer.getResumeName());
    System.out.println("Resume Type: " + trainer.getResumeType());
    System.out.println(
        "Resume Data Available: " +
        (trainer.getResumeData() != null &&
         trainer.getResumeData().length > 0)
    );
    System.out.println(
        "Resume Size: " +
        (trainer.getResumeData() == null
            ? 0
            : trainer.getResumeData().length)
    );
}

System.out.println("============================================");

        if (trainer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "success", false,
                            "message", "Trainer not found."
                    ));
        }

        // 4. Normalize trainer profile email
        String trainerEmail = trainer.getEmail() == null
                ? ""
                : trainer.getEmail()
                    .trim()
                    .toLowerCase(java.util.Locale.ROOT);

        // DEBUG LOGS
        System.out.println("========== RESUME DOWNLOAD DEBUG ==========");
        System.out.println("Trainer ID: " + id);
        System.out.println("JWT Email: " + loggedInEmail);
        System.out.println("Trainer Email: " + trainerEmail);
        System.out.println(
                "Email Match: " + loggedInEmail.equals(trainerEmail)
        );
        System.out.println("============================================");

        // 5. Verify ownership
        if (!loggedInEmail.equals(trainerEmail)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "success", false,
                            "message", "Your logged-in account does not match this trainer profile."
                    ));
        }

        // 6. Check resume availability
        byte[] data = trainer.getResumeData();

        if (data == null || data.length == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "success", false,
                            "message", "No resume is available."
                    ));
        }

        // 7. Prepare file details
        String filename = trainer.getResumeName() != null
                ? trainer.getResumeName()
                : "resume.pdf";

        String contentType = trainer.getResumeType() != null
                ? trainer.getResumeType()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        // 8. Download resume
        return ResponseEntity.ok()
                .contentType(parseMediaTypeSafely(contentType))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(sanitizeFileName(filename))
                                .build()
                                .toString()
                )
                .body(data);

    } catch (Exception e) {
        e.printStackTrace();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "success", false,
                        "message", "Unable to download resume."
                ));
    }
}

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTrainer(
            @PathVariable Long id) {

        try {
            trainerService.deleteTrainer(id);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Trainer deleted successfully"
            ));

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                    "success", false,
                    "message", getErrorMessage(
                        e,
                        "Unable to delete trainer"
                    )
                ));
        }
    }

    // =====================================================
    // SAFE MEDIA TYPE PARSER
    // =====================================================

    private MediaType parseMediaTypeSafely(String resumeType) {
        try {
            return MediaType.parseMediaType(resumeType);
        } catch (Exception e) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    // =====================================================
    // SAFE FILE NAME
    // =====================================================

    private String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return "trainer-resume";
        }

        return fileName
            .replace("\"", "")
            .replace("\r", "")
            .replace("\n", "")
            .replace("/", "_")
            .replace("\\", "_");
    }

    // =====================================================
    // ERROR MESSAGE HELPER
    // =====================================================

    private String getErrorMessage(
            Exception e,
            String fallbackMessage) {

        String message = e.getMessage();

        return message != null && !message.trim().isEmpty()
            ? message
            : fallbackMessage;
    }

    // =====================================================
    // STATUS REQUEST DTO
    // =====================================================

    
public static class StatusRequest {

    private PartnerStatus status;
    private String reason;

    public StatusRequest() {
    }

    public PartnerStatus getStatus() {
        return status;
    }

    public void setStatus(PartnerStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
}
