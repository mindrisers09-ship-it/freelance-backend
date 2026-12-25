package com.certed.trainerbackend.repository;
import com.certed.trainerbackend.entity.Interview;
// import java.util.Optional;

// import com.certed.trainerbackend.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    List<Interview> findByTrainerIdOrderByInterviewDateDesc(Long trainerId);

    List<Interview> findByPartnerIdOrderByInterviewDateDesc(Long partnerId);

    List<Interview> findByJobIdOrderByInterviewDateDesc(Long jobId);

    Optional<Interview> findByApplicationId(Long applicationId);

    boolean existsByApplicationId(Long applicationId);
}