package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.entity.Partner;
import com.certed.trainerbackend.entity.PartnerStatus;
import com.certed.trainerbackend.service.PartnerService;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import java.util.Map;
import com.certed.trainerbackend.entity.AccountStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/partners")
@CrossOrigin(origins = "*")
public class PartnerController {

    private final PartnerService partnerService;

    public PartnerController(PartnerService partnerService) {
        this.partnerService = partnerService;
    }


    // =====================================================
    // SAVE PARTNER
    // =====================================================

    
   

@PostMapping("/save")
public ResponseEntity<?> savePartner(
        @RequestBody Partner partner) {

    try {
        Partner savedPartner =
                partnerService.savePartner(partner);

        return ResponseEntity.ok(savedPartner);

    } catch (IllegalArgumentException e) {

        if ("EMAIL_ALREADY_REGISTERED".equals(e.getMessage())) {
            return ResponseEntity
                    .status(org.springframework.http.HttpStatus.CONFLICT)
                    .body(java.util.Map.of(
                            "message", "EMAIL_ALREADY_REGISTERED"
                    ));
        }

        return ResponseEntity
                .badRequest()
                .body(java.util.Map.of(
                        "message", e.getMessage()
                ));
    }
}


@GetMapping("/check-email")
public ResponseEntity<Boolean> checkEmail(
        @RequestParam("email") String email) {

    return ResponseEntity.ok(
        partnerService.isEmailRegistered(email)
    );
}

    // =====================================================
    // GET ALL PARTNERS
    // =====================================================

    @GetMapping("/all")
    public ResponseEntity<List<Partner>> getAllPartners() {

        return ResponseEntity.ok(
                partnerService.getAllPartners()
        );
    }


    // =====================================================
    // GET PARTNER BY ID
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<Partner> getPartnerById(
            @PathVariable Long id) {

        return partnerService
                .getPartnerById(id)
                .map(ResponseEntity::ok)
                .orElse(
                        ResponseEntity.notFound().build()
                );
    }


    // =====================================================
    // UPDATE PARTNER
    // =====================================================

   

@PutMapping("/{id}")
public ResponseEntity<?> updatePartner(
        @PathVariable Long id,
        @RequestBody Partner partner,
        Authentication authentication) {

    try {
        // 1. Verify authentication
        if (authentication == null ||
                !authentication.isAuthenticated()) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "success", false,
                            "message", "Please login first."
                    ));
        }

        // 2. Identify role
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a ->
                        "ROLE_ADMIN".equals(a.getAuthority()));

        boolean isPartner = authentication.getAuthorities().stream()
                .anyMatch(a ->
                        "ROLE_PARTNER".equals(a.getAuthority()));

        if (!isAdmin && !isPartner) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "success", false,
                            "message", "You are not authorized to update partner profiles."
                    ));
        }

        // 3. Find requested partner
        Partner existingPartner = partnerService.getPartnerById(id)
                .orElse(null);

        if (existingPartner == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "success", false,
                            "message", "Partner not found."
                    ));
        }

        // 4. Partner can update only their own profile
        if (isPartner) {

            String loggedInEmail = authentication.getName();

            String partnerEmail = existingPartner.getEmail();

            if (partnerEmail == null ||
                    !partnerEmail.equalsIgnoreCase(loggedInEmail)) {

                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "success", false,
                                "message", "You cannot update another partner's profile."
                        ));
            }
        }

        // 5. Update profile
        Partner updatedPartner =
                partnerService.updatePartner(id, partner);

        return ResponseEntity.ok(updatedPartner);

    } catch (IllegalStateException e) {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                        "success", false,
                        "message", e.getMessage()
                ));

    } catch (RuntimeException e) {

        e.printStackTrace();

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "success", false,
                        "message", e.getMessage() != null
                                ? e.getMessage()
                                : "Unable to update partner profile."
                ));
    }
}



    // =====================================================
    // UPDATE ONLY STATUS
    // =====================================================

   @PutMapping("/{id}/status")
public ResponseEntity<?> updatePartnerStatus(
        @PathVariable Long id,
        @RequestBody StatusRequest request,
        org.springframework.security.core.Authentication authentication) {

    System.out.println("========== PARTNER STATUS UPDATE ==========");
    System.out.println("Partner ID: " + id);
    System.out.println("Requested Status: " + request.getStatus());
    System.out.println("Logged-in User: " +
            (authentication != null ? authentication.getName() : "NULL"));
    System.out.println("Authorities: " +
            (authentication != null ? authentication.getAuthorities() : "NONE"));

    try {
        Partner updatedPartner =
                partnerService.updatePartnerStatus(
                        id,
                        request.getStatus(),
                        request.getReason()
                );

        return ResponseEntity.ok(updatedPartner);

    } catch (IllegalArgumentException e) {
        e.printStackTrace();

        return ResponseEntity.badRequest().body(
                java.util.Map.of("message", e.getMessage())
        );

    } catch (RuntimeException e) {
        e.printStackTrace();

        return ResponseEntity.badRequest().body(
                java.util.Map.of(
                        "message",
                        e.getMessage() != null
                                ? e.getMessage()
                                : "Partner status update failed"
                )
        );
    }
}


    // =====================================================
    // UPDATE PARTNER ACCOUNT ACTIVE / INACTIVE
    // =====================================================

    @PutMapping("/{id}/account-status")
    public ResponseEntity<?> updatePartnerAccountStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            Authentication authentication) {

        try {

            // Only Admin can change account activation.
            if (authentication == null
                    || !authentication.isAuthenticated()
                    || authentication.getAuthorities().stream()
                        .noneMatch(a ->
                            "ROLE_ADMIN".equals(a.getAuthority()))) {

                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "success", false,
                                "message", "Only administrators can change account status."
                        ));
            }

            String statusValue = request.get("accountStatus");

            if (statusValue == null || statusValue.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "success", false,
                                "message", "Account status is required."
                        ));
            }

            AccountStatus accountStatus =
                    AccountStatus.valueOf(
                            statusValue.trim().toUpperCase()
                    );

            Partner updatedPartner =
                    partnerService.updatePartnerAccountStatus(
                            id,
                            accountStatus
                    );

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Partner account status updated successfully.",
                    "partnerId", updatedPartner.getId(),
                    "accountStatus", updatedPartner.getAccountStatus().name()
            ));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "success", false,
                            "message", e.getMessage()
                    ));

        } catch (RuntimeException e) {

            e.printStackTrace();

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "success", false,
                            "message", e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to update partner account status."
                    ));
        }
    }

    // =====================================================
    // DELETE PARTNER
    // =====================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePartner(
            @PathVariable Long id) {

        partnerService.deletePartner(id);

        return ResponseEntity.ok(
                "Partner deleted successfully"
        );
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