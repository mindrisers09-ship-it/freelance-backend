
package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.NotificationRequestDTO;
import com.certed.trainerbackend.entity.AccountStatus;
import com.certed.trainerbackend.entity.CompanyDetails;
import com.certed.trainerbackend.repository.EmployeeRepository;
// import com.certed.trainerbackend.service.AuditLogService;
import com.certed.trainerbackend.entity.NotificationType;
import com.certed.trainerbackend.entity.Partner;
import com.certed.trainerbackend.entity.PartnerStatus;
import com.certed.trainerbackend.entity.User;
import com.certed.trainerbackend.repository.CompanyDetailsRepository;
import com.certed.trainerbackend.repository.PartnerRepository;
import com.certed.trainerbackend.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class PartnerService {

    private final PartnerRepository partnerRepository;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final AuditLogService auditLogService;
    private final CompanyDetailsRepository companyDetailsRepository;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

  public PartnerService(
        PartnerRepository partnerRepository,
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        NotificationService notificationService,
        EmailService emailService,
        CompanyDetailsRepository companyDetailsRepository,
        AuditLogService auditLogService,
        EmployeeRepository employeeRepository) {

    this.partnerRepository = partnerRepository;
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.notificationService = notificationService;
    this.emailService = emailService;
    this.companyDetailsRepository = companyDetailsRepository;
    this.auditLogService = auditLogService;
    this.employeeRepository = employeeRepository;
}
  


public Partner savePartner(Partner partner) {

    if (partner == null) {
        throw new IllegalArgumentException(
            "Partner data is required"
        );
    }

    if (partner.getEmail() == null
            || partner.getEmail().isBlank()) {
        throw new IllegalArgumentException(
            "Partner email is required"
        );
    }

    // Normalize email
    String email = partner.getEmail()
        .trim()
        .toLowerCase(java.util.Locale.ROOT);

    partner.setEmail(email);

    // Check duplicate email in all three tables
    boolean existsInUsers =
        userRepository.existsByEmailIgnoreCase(email);

    boolean existsInEmployees =
        employeeRepository.existsByEmailIgnoreCase(email);

    boolean existsInPartners =
        partnerRepository.existsByEmailIgnoreCase(email);

    if (existsInUsers || existsInEmployees || existsInPartners) {
        throw new IllegalArgumentException(
            "EMAIL_ALREADY_REGISTERED"
        );
    }

    // Initial partner status
   
    partner.setStatus(PartnerStatus.PENDING);
partner.setAccountStatus(AccountStatus.INACTIVE);

    // Save partner
    Partner savedPartner = partnerRepository.save(partner);

    // Create linked company details
    if (!companyDetailsRepository.existsByPartner_Id(
            savedPartner.getId())) {

        CompanyDetails details = new CompanyDetails();

        details.setPartner(savedPartner);
        savedPartner.setCompanyDetails(details);

        details.setCompanyLegalName(savedPartner.getCompanyName());
        details.setCompanyDisplayName(savedPartner.getCompanyName());
        details.setOfficialEmail(savedPartner.getEmail());
        details.setOfficialPhone(savedPartner.getMobile());
        details.setOfficialWebsite(savedPartner.getWebsite());
        details.setGstNumber(savedPartner.getGst());
        details.setPanNumber(savedPartner.getPan());
        details.setRemark(savedPartner.getRemark());

        details.setStatus("ACTIVE");
        details.setVerificationStatus("PENDING");

        companyDetailsRepository.save(details);

        System.out.println(
            "Company details created for partner ID: "
                + savedPartner.getId()
        );
    }

    // Notify admins
    sendAdminNotification(
        NotificationType.PARTNER_REGISTERED,
        "New Partner Registered",
        "New partner "
            + savedPartner.getCompanyName()
            + " has registered and is waiting for approval.",
        savedPartner.getId()
    );

    // Send pending approval email
    try {
        emailService.sendPartnerPendingApprovalEmail(
            savedPartner.getEmail(),
            savedPartner.getName()
        );
    } catch (Exception e) {
        System.err.println(
            "Partner pending approval email failed for "
                + savedPartner.getEmail()
                + ": " + e.getMessage()
        );
    }

    return savedPartner;
}

 // =====================================================
    // GET ALL PARTNERS
    // =====================================================

    @Transactional(readOnly = true)
    public List<Partner> getAllPartners() {
        return partnerRepository.findAll();
    }

    // =====================================================
    // GET PARTNER BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public Optional<Partner> getPartnerById(Long id) {
        return partnerRepository.findById(id);
    }

    // =====================================================
    // UPDATE PARTNER
    // =====================================================
@Transactional(readOnly = true)
public boolean isEmailRegistered(String email) {

    if (email == null || email.isBlank()) {
        return false;
    }

    String normalizedEmail = email
            .trim()
            .toLowerCase(java.util.Locale.ROOT);

    return userRepository.existsByEmailIgnoreCase(normalizedEmail)
            || employeeRepository.existsByEmailIgnoreCase(normalizedEmail)
            || partnerRepository.existsByEmailIgnoreCase(normalizedEmail);
}

@Transactional
public Partner updatePartner(Long id, Partner data) {

    if (data == null) {
        throw new IllegalArgumentException(
            "Partner update data is required"
        );
    }

    Partner partner = partnerRepository.findById(id)
        .orElseThrow(() ->
            new RuntimeException(
                "Partner not found with ID: " + id
            )
        );

    // =========================================
    // UPDATE COMPANY DETAILS
    // =========================================

    partner.setCompanyName(data.getCompanyName());
    partner.setCompanyType(data.getCompanyType());
    partner.setWebsite(data.getWebsite());
    partner.setGst(data.getGst());
    partner.setPan(data.getPan());

    // =========================================
    // UPDATE CONTACT DETAILS
    // =========================================

    partner.setName(data.getName());
    partner.setDesignation(data.getDesignation());
    partner.setMobile(data.getMobile());

    // Email is intentionally not changed here.
    // It is linked to the partner's login account.

    // =========================================
    // UPDATE ADDRESS
    // =========================================

    partner.setState(data.getState());
    partner.setCity(data.getCity());
    partner.setAddress(data.getAddress());
    partner.setPincode(data.getPincode());

    // =========================================
    // UPDATE REMARK
    // =========================================

    partner.setRemark(data.getRemark());

    // =========================================
    // SAVE PARTNER
    // =========================================

    Partner updatedPartner = partnerRepository.save(partner);

    // =========================================
    // SYNC COMPANY DETAILS
    // =========================================

   CompanyDetails details =
        ensureCompanyDetailsExists(updatedPartner);

details.setCompanyLegalName(updatedPartner.getCompanyName());
details.setCompanyDisplayName(updatedPartner.getCompanyName());
details.setOfficialEmail(updatedPartner.getEmail());
details.setOfficialPhone(updatedPartner.getMobile());
details.setOfficialWebsite(updatedPartner.getWebsite());
details.setGstNumber(updatedPartner.getGst());
details.setPanNumber(updatedPartner.getPan());
details.setRemark(updatedPartner.getRemark());

companyDetailsRepository.save(details);

    return updatedPartner;
}

    // =====================================================
    // UPDATE ONLY STATUS
    // =====================================================

   public Partner updatePartnerStatus(
        Long id,
        PartnerStatus status,
        String reason) {

    if (status == null) {
        throw new IllegalArgumentException(
            "Status cannot be null"
        );
    }

    if (reason == null || reason.isBlank()) {
        throw new IllegalArgumentException(
            "Reason is required for status change"
        );
    }

    Partner partner = partnerRepository.findById(id)
        .orElseThrow(() ->
            new RuntimeException(
                "Partner not found with ID: " + id
            )
        );

    PartnerStatus oldStatus = partner.getStatus();

    if (oldStatus == status) {
        return partner;
    }

    partner.setStatus(status);

    handleStatusChange(partner, status,reason);

    Partner updatedPartner = partnerRepository.save(partner);

    auditLogService.recordStatusChange(
        "PARTNER",
        partner.getId(),
        oldStatus.name(),
        status.name(),
        reason.trim()
    );

    return updatedPartner;
}
    // =====================================================
    // HANDLE STATUS CHANGE
    // =====================================================

    
// =====================================================
// HANDLE STATUS CHANGE
// =====================================================

private void handleStatusChange(
        Partner partner,
        PartnerStatus status,
        String reason
) {

    if (status == PartnerStatus.APPROVED) {

        // Activate company details.
        activateCompanyDetails(partner.getId());

        // Enable/create partner login.
        handleApprovedPartner(partner);

        sendPartnerNotification(
            partner,
            NotificationType.PARTNER_APPROVED,
            "Partner Approved",
            "Congratulations! Your partner registration has been approved. "
                + "Your login credentials will be sent by email if a new "
                + "login account was created."
        );

        sendAdminNotification(
            NotificationType.PARTNER_APPROVED,
            "Partner Approved",
            "Partner "
                + partner.getCompanyName()
                + " has been approved.",
            partner.getId()
        );

        return;
    }

    if (status == PartnerStatus.REJECTED) {

        handleDisabledPartner(partner);

        sendPartnerNotification(
            partner,
            NotificationType.PARTNER_REJECTED,
            "Partner Rejected",
            "Your partner registration has been rejected. "
                + "Please contact the administrator for further details."
        );

        sendAdminNotification(
            NotificationType.PARTNER_REJECTED,
            "Partner Rejected",
            "Partner "
                + partner.getCompanyName()
                + " has been rejected.",
            partner.getId()
        );

    } else if (status == PartnerStatus.BLOCKED
            || status == PartnerStatus.INACTIVE
            || status == PartnerStatus.ON_HOLD) {

        handleDisabledPartner(partner);

    }

    // Send status update email for every non-approval status.
    try {

        if (partner.getEmail() != null
                && !partner.getEmail().isBlank()) {

            emailService.sendPartnerStatusUpdateEmail(
                partner.getEmail().trim(),
                partner.getName(),
                status.name(),
                reason
            );
        }

    } catch (Exception e) {

        System.err.println(
            "Partner status update email failed for "
                + partner.getEmail()
                + ": " + e.getMessage()
        );
    }
}


private CompanyDetails ensureCompanyDetailsExists(Partner partner) {

    if (partner == null || partner.getId() == null) {
        throw new IllegalArgumentException("Valid partner is required.");
    }

    Optional<CompanyDetails> existing =
            companyDetailsRepository.findByPartner_Id(partner.getId());

    if (existing.isPresent()) {
        return existing.get();
    }

    CompanyDetails details = new CompanyDetails();

    details.setPartner(partner);
    partner.setCompanyDetails(details);

    details.setCompanyLegalName(partner.getCompanyName());
    details.setCompanyDisplayName(partner.getCompanyName());
    details.setOfficialEmail(partner.getEmail());
    details.setOfficialPhone(partner.getMobile());
    details.setOfficialWebsite(partner.getWebsite());
    details.setGstNumber(partner.getGst());
    details.setPanNumber(partner.getPan());
    details.setRemark(partner.getRemark());

    details.setStatus("ACTIVE");
    details.setVerificationStatus("PENDING");

    return companyDetailsRepository.save(details);
}
    // =====================================================
    // ACTIVATE COMPANY DETAILS WHEN PARTNER IS APPROVED
    // =====================================================

    private void activateCompanyDetails(Long partnerId) {

    if (partnerId == null) {
        return;
    }

    Partner partner = partnerRepository.findById(partnerId)
            .orElseThrow(() -> new RuntimeException(
                    "Partner not found with ID: " + partnerId
            ));

    CompanyDetails details = ensureCompanyDetailsExists(partner);

    details.setStatus("ACTIVE");

    // Do not change verification status.
    companyDetailsRepository.save(details);

    System.out.println(
            "Company details ensured and activated for partner ID: "
                    + partnerId
    );
}
    // =====================================================
    // APPROVE PARTNER + CREATE LOGIN + SEND CREDENTIALS
    // =====================================================

    private void handleApprovedPartner(Partner partner) {

        if (partner.getEmail() == null
                || partner.getEmail().isBlank()) {
            throw new IllegalArgumentException(
                "Partner email is required to create login"
            );
        }

        String email = partner.getEmail()
            .trim()
            .toLowerCase();

        Optional<User> existingUser =
    userRepository.findByEmailIgnoreCase(email);

        // Existing account: enable without changing password.
        if (existingUser.isPresent()) {

            User user = existingUser.get();

            user.setFullName(partner.getName());
            user.setRole("PARTNER");
            user.setEnabled(true);

            userRepository.save(user);

            System.out.println(
                "Existing partner account enabled: " + email
            );

            return;
        }

        // Create a new account.
        String generatedPassword = generatePassword();

        User user = new User();

        user.setFullName(partner.getName());
        user.setEmail(email);
        user.setPassword(
            passwordEncoder.encode(generatedPassword)
        );
        user.setRole("PARTNER");
        user.setEnabled(true);

        userRepository.save(user);

        // Send credentials only for the newly created account.
        try {
            emailService.sendPartnerCredentials(
                email,
                partner.getName(),
                generatedPassword
            );

            System.out.println(
                "Partner credentials email sent to: " + email
            );

        } catch (Exception e) {
            System.err.println(
                "Partner credentials email failed for "
                    + email + ": " + e.getMessage()
            );
        }
    }

    // =====================================================
    // DISABLE PARTNER LOGIN
    // =====================================================

    private void handleDisabledPartner(Partner partner) {

        if (partner.getEmail() == null
                || partner.getEmail().isBlank()) {
            return;
        }

        String email = partner.getEmail()
            .trim()
            .toLowerCase();

        Optional<User> existingUser =
            userRepository.findByEmail(email);

        if (existingUser.isPresent()) {

            User user = existingUser.get();

            user.setEnabled(false);

            userRepository.save(user);

            System.out.println(
                "Partner login disabled: " + email
            );

        } else {
            System.out.println(
                "No user found for partner: " + email
            );
        }
    }

    // =====================================================
    // PARTNER NOTIFICATION
    // =====================================================

    private void sendPartnerNotification(
            Partner partner,
            NotificationType notificationType,
            String title,
            String message) {

        try {

            if (partner.getEmail() == null
                    || partner.getEmail().isBlank()) {
                return;
            }

            String email = partner.getEmail()
                .trim()
                .toLowerCase();

            Optional<User> user =
                userRepository.findByEmail(email);

            if (user.isEmpty()) {
                System.out.println(
                    "Partner notification skipped: account not found: "
                        + email
                );
                return;
            }

            NotificationRequestDTO request =
                new NotificationRequestDTO();

            request.setUserId(user.get().getId());
            request.setRole("PARTNER");
            request.setTitle(title);
            request.setMessage(message);
            request.setNotificationType(notificationType);
            request.setReferenceId(partner.getId());
            request.setReferenceType("PARTNER");

            notificationService.createNotification(request);

        } catch (Exception e) {
            System.err.println(
                "Partner notification failed: " + e.getMessage()
            );
        }
    }

    // =====================================================
    // ADMIN NOTIFICATION
    // =====================================================

    private void sendAdminNotification(
            NotificationType notificationType,
            String title,
            String message,
            Long referenceId) {

        try {

            List<User> adminUsers =
                userRepository.findByRole("ADMIN");

            if (adminUsers == null || adminUsers.isEmpty()) {
                System.out.println("No admin users found.");
                return;
            }

            for (User admin : adminUsers) {

                if (admin.getId() == null) {
                    continue;
                }

                NotificationRequestDTO request =
                    new NotificationRequestDTO();

                request.setUserId(admin.getId());
                request.setRole("ADMIN");
                request.setTitle(title);
                request.setMessage(message);
                request.setNotificationType(notificationType);
                request.setReferenceId(referenceId);
                request.setReferenceType("PARTNER");

                notificationService.createNotification(request);
            }

        } catch (Exception e) {
            System.err.println(
                "Admin notification failed: " + e.getMessage()
            );
        }
    }

    // =====================================================
    // GENERATE TEMPORARY PASSWORD
    // =====================================================

    private String generatePassword() {
        return "Certed@"
            + UUID.randomUUID().toString().substring(0, 8);
    }

public Partner updatePartnerAccountStatus(
        Long id,
        AccountStatus accountStatus
) {

    if (accountStatus == null) {
        throw new IllegalArgumentException(
            "Account status is required."
        );
    }

    Partner partner = partnerRepository.findById(id)
        .orElseThrow(() ->
            new RuntimeException("Partner not found with ID: " + id)
        );

    if (accountStatus == AccountStatus.ACTIVE
            && partner.getStatus() != PartnerStatus.APPROVED) {
        throw new IllegalArgumentException(
            "Only approved partners can be activated."
        );
    }

    if (accountStatus == AccountStatus.ACTIVE) {
        handleApprovedPartner(partner);
    } else {
        handleDisabledPartner(partner);
    }

    partner.setAccountStatus(accountStatus);

    return partnerRepository.save(partner);
}

    // =====================================================
    // DELETE PARTNER
    // =====================================================

    public void deletePartner(Long id) {

        if (!partnerRepository.existsById(id)) {
            throw new RuntimeException(
                "Partner not found with ID: " + id
            );
        }

        partnerRepository.deleteById(id);
    }

    
}
