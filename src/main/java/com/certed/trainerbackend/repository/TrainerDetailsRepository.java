package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.TrainerDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrainerDetailsRepository
        extends JpaRepository<TrainerDetails, Long> {

    Optional<TrainerDetails> findByTrainerId(Long trainerId);

    boolean existsByTrainerId(Long trainerId);
}