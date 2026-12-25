package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.JobApplication;
import com.certed.trainerbackend.entity.JobApplicationStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository
        extends JpaRepository<JobApplication, Long> {


    // =====================================================
    // CHECK DUPLICATE APPLICATION
    // =====================================================

    boolean existsByJobIdAndTrainerId(
            Long jobId,
            Long trainerId
    );


    // =====================================================
    // COUNT APPLICATIONS FOR A JOB
    // =====================================================
    // Example:
    // Job ID 1 -> 5 applications
    // Job ID 2 -> 12 applications

    long countByJobId(Long jobId);


    // =====================================================
    // GET TRAINER'S OWN APPLICATIONS
    // =====================================================

    List<JobApplication> findByTrainerIdOrderByAppliedAtDesc(
            Long trainerId
    );


    // =====================================================
    // GET APPLICATIONS FOR A JOB
    // =====================================================

    List<JobApplication> findByJobIdOrderByAppliedAtDesc(
            Long jobId
    );


    // =====================================================
    // GET BY STATUS
    // =====================================================

    List<JobApplication>
    findByApplicationStatusOrderByAppliedAtDesc(
            JobApplicationStatus status
    );


    // =====================================================
    // GET ACTIVE APPLICATIONS OF TRAINER
    // =====================================================

    List<JobApplication>
    findByTrainerIdAndIsActiveTrueOrderByAppliedAtDesc(
            Long trainerId
    );


    // =====================================================
    // GET ACTIVE APPLICATIONS FOR JOB
    // =====================================================

    List<JobApplication>
    findByJobIdAndIsActiveTrueOrderByAppliedAtDesc(
            Long jobId
    );


    // =====================================================
    // FIND ONE APPLICATION
    // =====================================================

    Optional<JobApplication>
    findByJobIdAndTrainerId(
            Long jobId,
            Long trainerId
    );
}