
package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.entity.User;
import com.certed.trainerbackend.entity.Partner;
import com.certed.trainerbackend.repository.PartnerRepository;
import com.certed.trainerbackend.service.UserService;
import com.certed.trainerbackend.service.PasswordResetService;
import com.certed.trainerbackend.service.JwtService;
import com.certed.trainerbackend.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private PartnerRepository partnerRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
private NotificationService notificationService;

    @Autowired
private PasswordResetService passwordResetService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            userService.registerUser(user);
            return ResponseEntity.ok(
                    Map.of("message", "User registered successfully")
            );
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(
                    Map.of("message", "User registration failed")
            );
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        try {
            String email = user.getEmail() == null
                    ? ""
                    : user.getEmail().trim();

            User existingUser = userService.findByEmail(email);

            if (existingUser == null) {
                return ResponseEntity.badRequest().body(
                        Map.of("message", "Invalid Email or Password")
                );
            }

            boolean passwordMatch = userService.checkPassword(
                    user.getPassword(),
                    existingUser.getPassword()
            );

            if (!passwordMatch) {
                return ResponseEntity.badRequest().body(
                        Map.of("message", "Invalid Email or Password")
                );
            }

            // Reject disabled accounts before generating a JWT.
if (!Boolean.TRUE.equals(existingUser.getEnabled())) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
            Map.of(
                    "message",
                    "Your account is inactive. Please contact the administrator."
            )
    );
}

            String role = existingUser.getRole()
                    .trim()
                    .toUpperCase();


                    System.out.println("LOGIN USER: " + existingUser.getEmail());
System.out.println("LOGIN ROLE: [" + role + "]");
            Map<String, Object> response = new HashMap<>();

            response.put("message", "Login Successful");
            response.put("id", existingUser.getId());
            response.put("name", existingUser.getFullName());
            response.put("email", existingUser.getEmail());
            response.put("role", role);

            // Verify partner record and status before issuing a token
            if ("PARTNER".equals(role)) {

    Partner partner = partnerRepository
            .findByEmail(existingUser.getEmail().trim())
            .orElse(null);

    if (partner == null) {
        return ResponseEntity.badRequest().body(
                Map.of("message", "Partner record not found")
        );
    }

    String partnerStatus = partner.getStatus() == null
            ? "PENDING"
            : partner.getStatus().name();

    response.put("status", partnerStatus);

    // Create welcome notification only once
    notificationService.createPartnerWelcomeNotification(
            existingUser.getId()
    );
}
          // Generate JWT after successful credential validation
            String token = jwtService.generateToken(
                    existingUser.getEmail(),
                    role
            );

            response.put("token", token);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
    e.printStackTrace();

    if (e.getMessage() != null &&
            e.getMessage().contains("account is disabled")) {

        return ResponseEntity.status(403).body(
                Map.of(
                        "message",
                        "Your account has been disabled. Please contact the administrator."
                )
        );
    }

    return ResponseEntity.badRequest().body(
            Map.of(
                    "message",
                    "Unable to login. Please check your credentials."
            )
    );
}
    }



// =====================================================
// VALIDATE CURRENT LOGIN SESSION
// =====================================================

@GetMapping("/me")
public ResponseEntity<?> getCurrentUser(Authentication authentication) {

    try {
        if (authentication == null ||
                !authentication.isAuthenticated()) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid session"));
        }

        // Fetch the current user from the database.
        // UserService also checks whether the account is disabled.
        User existingUser = userService.findByEmail(
                authentication.getName()
        );

        if (existingUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User account not found"));
        }

        String role = existingUser.getRole()
                .trim()
                .toUpperCase();

        Map<String, Object> response = new HashMap<>();

        response.put("id", existingUser.getId());
        response.put("name", existingUser.getFullName());
        response.put("email", existingUser.getEmail());
        response.put("role", role);

        // Include current partner status.
        if ("PARTNER".equals(role)) {
            Partner partner = partnerRepository
                    .findByEmail(existingUser.getEmail().trim())
                    .orElse(null);

            if (partner != null) {
                response.put(
                        "status",
                        partner.getStatus() == null
                                ? "PENDING"
                                : partner.getStatus().name()
                );
            }
        }

        return ResponseEntity.ok(response);

    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Session is invalid or expired"));
    }
}

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }


    // =====================================================
// FORGOT PASSWORD
// =====================================================

@PostMapping("/forgot-password")
public ResponseEntity<?> forgotPassword(
        @RequestBody Map<String, String> request
) {
    try {
        String email = request.get("email");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Email address is required")
            );
        }
        System.out.println("DEBUG: AuthController received forgot password for: " + email);

        passwordResetService.requestPasswordReset(email);

        // Same response whether account exists or not
        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "If an account exists with this email, a password reset link will be sent."
                )
        );

    } catch (Exception e) {
        e.printStackTrace();

        return ResponseEntity.internalServerError().body(
                Map.of(
                        "message",
                        "Unable to process your request right now. Please try again later."
                )
        );
    }
} // =====================================================
// RESET PASSWORD
// =====================================================

@PostMapping("/reset-password")
public ResponseEntity<?> resetPassword(
        @RequestBody Map<String, String> request
) {
    try {
        String token = request.get("token");
        String newPassword = request.get("newPassword");

        if (token == null || token.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Reset token is required")
            );
        }

        if (newPassword == null || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "New password is required")
            );
        }

        passwordResetService.resetPassword(
                token,
                newPassword
        );

        return ResponseEntity.ok(
                Map.of("message", "Password reset successfully")
        );

    } catch (org.springframework.web.server.ResponseStatusException e) {

        return ResponseEntity
                .status(e.getStatusCode())
                .body(Map.of("message", e.getReason()));

    } catch (Exception e) {
        e.printStackTrace();

        return ResponseEntity.internalServerError().body(
                Map.of(
                        "message",
                        "Unable to reset password. Please try again."
                )
        );
    }
}
}
