package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.TrainerExperience;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrainerExperienceRepository
        extends JpaRepository<TrainerExperience, Long> {

    List<TrainerExperience> findByTrainerIdOrderByStartDateDesc(
            Long trainerId
    );

    List<TrainerExperience> findByTrainerId(Long trainerId);
}