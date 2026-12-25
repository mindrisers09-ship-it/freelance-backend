package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.TrainerEducation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrainerEducationRepository
        extends JpaRepository<TrainerEducation, Long> {

    List<TrainerEducation> findByTrainerIdOrderByStartYearDesc(
            Long trainerId
    );

    List<TrainerEducation> findByTrainerId(Long trainerId);
}