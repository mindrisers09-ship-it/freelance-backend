package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.Job;
import com.certed.trainerbackend.entity.PartnerStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    // Jobs by Partner
    List<Job> findByPostedBy(Long postedBy);

    // Search by Location
    List<Job> findByLocationIgnoreCase(String location);

    // Search by Job Title
    List<Job> findByJobTitleContainingIgnoreCase(String title);

    // Jobs by Status
    List<Job> findByStatus(PartnerStatus status);

    // Jobs by Partner and Status
    List<Job> findByPostedByAndStatus(
            Long postedBy,
            PartnerStatus status
    );
}