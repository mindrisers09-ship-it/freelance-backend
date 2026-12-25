package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.*;
import com.certed.trainerbackend.entity.*;
import com.certed.trainerbackend.service.TrainerProfileService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/trainers")
@CrossOrigin(origins = "*")
public class TrainerProfileController {

    private final TrainerProfileService profileService;

    public TrainerProfileController(
            TrainerProfileService profileService
    ) {
        this.profileService = profileService;
    }

    // =====================================================
    // COMPLETE TRAINER PROFILE
    // =====================================================

    @GetMapping("/{trainerId}/profile")
    public ResponseEntity<TrainerProfileResponse> getProfile(
            @PathVariable Long trainerId
    ) {

        return ResponseEntity.ok(
                profileService.getTrainerProfile(trainerId)
        );
    }

    // =====================================================
    // SAVE / UPDATE TRAINER DETAILS
    // =====================================================

    @PostMapping("/{trainerId}/details")
    public ResponseEntity<TrainerDetails> saveDetails(
            @PathVariable Long trainerId,
            @RequestBody TrainerDetailsRequest request
    ) {

        return ResponseEntity.ok(
                profileService.saveOrUpdateDetails(
                        trainerId,
                        request
                )
        );
    }

    @PutMapping("/{trainerId}/details")
    public ResponseEntity<TrainerDetails> updateDetails(
            @PathVariable Long trainerId,
            @RequestBody TrainerDetailsRequest request
    ) {

        return ResponseEntity.ok(
                profileService.saveOrUpdateDetails(
                        trainerId,
                        request
                )
        );
    }

    // =====================================================
    // PROFILE PICTURE
    // Stored in trainer_details table
    // =====================================================
// =====================================================
// DOWNLOAD OWN TRAINER RESUME
// =====================================================


// =====================================================
// UPLOAD / UPDATE OWN TRAINER RESUME
// =====================================================


  @PostMapping(
            value = "/{trainerId}/details/profile-picture",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<String> uploadProfilePicture(
            @PathVariable Long trainerId,
            @RequestParam("profilePicture") MultipartFile file
    ) {

        try {

            profileService.uploadProfilePicture(
                    trainerId,
                    file
            );

            return ResponseEntity.ok(
                    "Profile picture uploaded successfully"
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity.internalServerError()
                    .body("Failed to upload profile picture: "
                            + e.getMessage());
        }
    }

    // =====================================================
    // GET PROFILE PICTURE
    // =====================================================

    @GetMapping("/{trainerId}/details/profile-picture")
    public ResponseEntity<byte[]> getProfilePicture(
            @PathVariable Long trainerId
    ) {

        TrainerDetails details =
                profileService.getProfilePicture(trainerId);

        if (details == null ||
                details.getProfilePicture() == null ||
                details.getProfilePicture().length == 0) {

            return ResponseEntity.notFound().build();
        }

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;

        if (details.getProfilePictureType() != null &&
                !details.getProfilePictureType().isBlank()) {

            try {

                mediaType = MediaType.parseMediaType(
                        details.getProfilePictureType()
                );

            } catch (Exception ignored) {
                // Keep application/octet-stream
            }
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(details.getProfilePicture());
    }

    // =====================================================
    // DELETE PROFILE PICTURE
    // =====================================================

    @DeleteMapping("/{trainerId}/details/profile-picture")
    public ResponseEntity<String> deleteProfilePicture(
            @PathVariable Long trainerId
    ) {

        try {

            profileService.deleteProfilePicture(trainerId);

            return ResponseEntity.ok(
                    "Profile picture deleted successfully"
            );

        } catch (Exception e) {

            return ResponseEntity.internalServerError()
                    .body("Failed to delete profile picture: "
                            + e.getMessage());
        }
    }

    // =====================================================
    // EDUCATION
    // =====================================================

    @PostMapping("/{trainerId}/education")
    public ResponseEntity<TrainerEducation> addEducation(
            @PathVariable Long trainerId,
            @RequestBody TrainerEducationRequest request
    ) {

        return ResponseEntity.ok(
                profileService.addEducation(
                        trainerId,
                        request
                )
        );
    }

    @PutMapping("/education/{educationId}")
    public ResponseEntity<TrainerEducation> updateEducation(
            @PathVariable Long educationId,
            @RequestBody TrainerEducationRequest request
    ) {

        return ResponseEntity.ok(
                profileService.updateEducation(
                        educationId,
                        request
                )
        );
    }

    @DeleteMapping("/education/{educationId}")
    public ResponseEntity<String> deleteEducation(
            @PathVariable Long educationId
    ) {

        profileService.deleteEducation(educationId);

        return ResponseEntity.ok(
                "Education deleted successfully"
        );
    }

    // =====================================================
    // EXPERIENCE
    // =====================================================

    @PostMapping("/{trainerId}/experience")
    public ResponseEntity<TrainerExperience> addExperience(
            @PathVariable Long trainerId,
            @RequestBody TrainerExperienceRequest request
    ) {

        return ResponseEntity.ok(
                profileService.addExperience(
                        trainerId,
                        request
                )
        );
    }

    @PutMapping("/experience/{experienceId}")
    public ResponseEntity<TrainerExperience> updateExperience(
            @PathVariable Long experienceId,
            @RequestBody TrainerExperienceRequest request
    ) {

        return ResponseEntity.ok(
                profileService.updateExperience(
                        experienceId,
                        request
                )
        );
    }

    @DeleteMapping("/experience/{experienceId}")
    public ResponseEntity<String> deleteExperience(
            @PathVariable Long experienceId
    ) {

        profileService.deleteExperience(experienceId);

        return ResponseEntity.ok(
                "Experience deleted successfully"
        );
    }
}