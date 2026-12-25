
package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.TrainingRequirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrainingRequirementRepository
        extends JpaRepository<TrainingRequirement, Long> {

    List<TrainingRequirement> findByStatusIgnoreCase(String status);
}