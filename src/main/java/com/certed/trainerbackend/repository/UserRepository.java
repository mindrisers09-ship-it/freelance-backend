package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by email
    Optional<User> findByEmail(String email);
    boolean existsByEmailIgnoreCase(String email);
    Optional<User> findByEmailIgnoreCase(String email);
    
    
    

    // Check email already exists
    boolean existsByEmail(String email);

    // Find users by role
    List<User> findByRole(String role);
}