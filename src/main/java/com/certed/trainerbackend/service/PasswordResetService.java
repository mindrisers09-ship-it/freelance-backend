
package com.certed.trainerbackend.service;

import com.certed.trainerbackend.entity.PasswordResetToken;
import com.certed.trainerbackend.entity.User;
import com.certed.trainerbackend.repository.PasswordResetTokenRepository;
import com.certed.trainerbackend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final int TOKEN_EXPIRY_MINUTES = 15;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService
    ) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // =====================================================
    // REQUEST PASSWORD RESET
    // =====================================================

    
@Transactional
public void requestPasswordReset(String email) {

    System.out.println("DEBUG: Password reset requested");

    if (email == null || email.isBlank()) {
        System.out.println("DEBUG: Email is empty");
        return;
    }

    String cleanEmail = email.trim();

    System.out.println("DEBUG: Looking for email: " + cleanEmail);

    var optionalUser =
            userRepository.findByEmailIgnoreCase(cleanEmail);

    if (optionalUser.isEmpty()) {
        System.out.println("DEBUG: USER NOT FOUND");
        return;
    }

    User user = optionalUser.get();

    System.out.println("DEBUG: USER FOUND");
    System.out.println("DEBUG: User enabled = " + user.getEnabled());

    if (!Boolean.TRUE.equals(user.getEnabled())) {
        System.out.println("DEBUG: USER ACCOUNT IS NOT ENABLED");
        return;
    }

    // Invalidate previous unused tokens
    tokenRepository.deleteByUserAndUsedFalse(user);

    // Generate secure random token
    byte[] randomBytes = new byte[32];
    SECURE_RANDOM.nextBytes(randomBytes);

    String rawToken = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(randomBytes);

    // Store only the SHA-256 hash
    String tokenHash = hashToken(rawToken);

    LocalDateTime expiryDate =
            LocalDateTime.now().plusMinutes(TOKEN_EXPIRY_MINUTES);

    PasswordResetToken resetToken =
            new PasswordResetToken(user, tokenHash, expiryDate);

    tokenRepository.save(resetToken);

    String baseUrl = frontendUrl.replaceAll("/+$", "");

    String resetLink = baseUrl
            + "/reset-password?token="
            + rawToken;

    System.out.println("DEBUG: Calling EmailService");

    emailService.sendPasswordResetEmail(
            user.getEmail(),
            user.getFullName(),
            resetLink
    );

    System.out.println("DEBUG: EmailService call completed");
}

    // =====================================================
    // RESET PASSWORD
    // =====================================================

    @Transactional
    public void resetPassword(
            String rawToken,
            String newPassword
    ) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid or expired password reset link"
            );
        }

        if (newPassword == null || newPassword.length() < 8) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must contain at least 8 characters"
            );
        }

        // BCrypt supports a maximum of 72 UTF-8 bytes
        if (newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password is too long"
            );
        }

        // Hash the received token before database lookup
        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken =
                tokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid or expired password reset link"
                                )
                        );

        // Check whether token was already used
        if (resetToken.isUsed()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This password reset link has already been used"
            );
        }

        // Check expiration
        if (!resetToken.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password reset link has expired"
            );
        }

        User user = resetToken.getUser();

        // Encode and update password
        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        // Mark current token as used
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        // Invalidate any other unused reset tokens
        tokenRepository.deleteByUserAndUsedFalse(user);
    }

    // =====================================================
    // SHA-256 TOKEN HASH
    // =====================================================

    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to process password reset token",
                    e
            );
        }
    }
}
