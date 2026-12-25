
package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.entity.ContactMessage;
import com.certed.trainerbackend.entity.Employee;
import com.certed.trainerbackend.repository.ContactMessageRepository;
import com.certed.trainerbackend.repository.EmployeeRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/contact-messages")
@CrossOrigin
public class ContactMessageController {

    private static final String CONTACT_MESSAGES_PERMISSION =
            "/admin/contact-messages";

    private final ContactMessageRepository contactMessageRepository;
    private final EmployeeRepository employeeRepository;

    public ContactMessageController(
            ContactMessageRepository contactMessageRepository,
            EmployeeRepository employeeRepository
    ) {
        this.contactMessageRepository = contactMessageRepository;
        this.employeeRepository = employeeRepository;
    }

    // =====================================================
    // ACCESS CHECK
    // =====================================================

    private boolean isAdmin(Authentication authentication) {

        if (authentication == null) {
            return false;
        }

        return authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

    private boolean hasContactMessagesPermission(
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        // Admin has unrestricted access.
        if (isAdmin(authentication)) {
            return true;
        }

        boolean isEmployee = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_EMPLOYEE"::equals);

        if (!isEmployee) {
            return false;
        }

        // JWT principal contains the logged-in user's email.
        String email = authentication.getName();

        if (email == null || email.isBlank()) {
            return false;
        }

        Optional<Employee> optionalEmployee =
                employeeRepository.findByEmailIgnoreCase(email.trim());

        if (optionalEmployee.isEmpty()) {
            return false;
        }

        Employee employee = optionalEmployee.get();

        if (employee.getPermissions() == null) {
            return false;
        }

        return employee.getPermissions()
                .stream()
                .anyMatch(permission ->
                        permission != null
                                && permission.trim().equals(
                                        CONTACT_MESSAGES_PERMISSION
                                )
                );
    }

    private ResponseEntity<?> forbiddenResponse() {

        Map<String, String> response = new HashMap<>();

        response.put(
                "message",
                "You do not have permission to access Contact Messages."
        );

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(response);
    }

    // =====================================================
    // PUBLIC: SUBMIT CONTACT MESSAGE
    // =====================================================

    @PostMapping
    public ResponseEntity<?> submitContactMessage(
            @RequestBody ContactMessage contactMessage
    ) {

        if (contactMessage.getName() == null
                || contactMessage.getName().isBlank()
                || contactMessage.getEmail() == null
                || contactMessage.getEmail().isBlank()
                || contactMessage.getEnquiry() == null
                || contactMessage.getEnquiry().isBlank()
                || contactMessage.getMessage() == null
                || contactMessage.getMessage().isBlank()) {

            Map<String, String> response = new HashMap<>();

            response.put(
                    "message",
                    "Name, email, enquiry and message are required."
            );

            return ResponseEntity
                    .badRequest()
                    .body(response);
        }

        contactMessage.setContactMessageId(null);

        contactMessage.setName(
                contactMessage.getName().trim()
        );

        contactMessage.setEmail(
                contactMessage.getEmail().trim()
        );

        contactMessage.setEnquiry(
                contactMessage.getEnquiry().trim()
        );

        contactMessage.setMessage(
                contactMessage.getMessage().trim()
        );

        contactMessage.setStatus("NEW");

        contactMessage.setCreatedAt(LocalDateTime.now());

        contactMessage.setUpdatedAt(null);

        ContactMessage savedMessage =
                contactMessageRepository.save(contactMessage);

        Map<String, Object> response = new HashMap<>();

        response.put("message", "Contact message submitted successfully.");
        response.put("id", savedMessage.getContactMessageId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =====================================================
    // ADMIN + PERMITTED EMPLOYEE: GET ALL MESSAGES
    // =====================================================

    @GetMapping
    public ResponseEntity<?> getAllContactMessages(
            Authentication authentication
    ) {

        if (!hasContactMessagesPermission(authentication)) {
            return forbiddenResponse();
        }

        List<ContactMessage> messages =
                contactMessageRepository.findAll();

        messages.sort(
                Comparator.comparing(
                        ContactMessage::getCreatedAt,
                        Comparator.nullsLast(
                                Comparator.reverseOrder()
                        )
                )
        );

        return ResponseEntity.ok(messages);
    }

    // =====================================================
    // ADMIN + PERMITTED EMPLOYEE: UPDATE MESSAGE STATUS
    // =====================================================

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateContactMessageStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            Authentication authentication
    ) {

        if (!hasContactMessagesPermission(authentication)) {
            return forbiddenResponse();
        }

        String status = request.get("status");

        if (status == null) {
            Map<String, String> response = new HashMap<>();

            response.put("message", "Status is required.");

            return ResponseEntity
                    .badRequest()
                    .body(response);
        }

        status = status.trim().toUpperCase();

        if (!status.equals("NEW")
                && !status.equals("READ")
                && !status.equals("RESOLVED")) {

            Map<String, String> response = new HashMap<>();

            response.put(
                    "message",
                    "Invalid status. Allowed values: NEW, READ, RESOLVED."
            );

            return ResponseEntity
                    .badRequest()
                    .body(response);
        }

        Optional<ContactMessage> optionalMessage =
                contactMessageRepository.findById(id);

        if (optionalMessage.isEmpty()) {

            Map<String, String> response = new HashMap<>();

            response.put("message", "Contact message not found.");

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        ContactMessage contactMessage =
                optionalMessage.get();

        contactMessage.setStatus(status);

        contactMessage.setUpdatedAt(LocalDateTime.now());

        contactMessageRepository.save(contactMessage);

        Map<String, String> response = new HashMap<>();

        response.put(
                "message",
                "Contact message status updated successfully."
        );

        response.put("status", status);

        return ResponseEntity.ok(response);
    }
}
