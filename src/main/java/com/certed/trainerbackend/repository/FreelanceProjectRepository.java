package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.FreelanceProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FreelanceProjectRepository
        extends JpaRepository<FreelanceProject, Long> {

    List<FreelanceProject> findByStatus(String status);

    List<FreelanceProject> findByCategory(String category);

    List<FreelanceProject> findByLocationType(String locationType);
}