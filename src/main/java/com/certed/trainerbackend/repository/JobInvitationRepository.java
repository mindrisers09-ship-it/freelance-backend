
package com.certed.trainerbackend.repository;
import java.util.Optional;
import com.certed.trainerbackend.entity.JobInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobInvitationRepository
        extends JpaRepository<JobInvitation, Long> {

    List<JobInvitation> findByTrainerUserIdOrderByCreatedAtDesc(
            Long trainerUserId
    );
    Optional<JobInvitation> findByIdAndTrainerUserId(
    Long id,
    Long trainerUserId
);
List<JobInvitation> findByStatusOrderByCreatedAtDesc(
        String status
);


List<JobInvitation> findAllByOrderByCreatedAtDesc();
    boolean existsByTrainerIdAndJobId(
            Long trainerId,
            Long jobId
    );
}
