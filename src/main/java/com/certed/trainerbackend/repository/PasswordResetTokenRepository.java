package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.PasswordResetToken;
import com.certed.trainerbackend.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    void deleteByUserAndUsedFalse(User user);
}