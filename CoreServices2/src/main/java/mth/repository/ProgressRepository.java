package mth.repository;

import mth.models.ProgressTracking;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProgressRepository
        extends JpaRepository<ProgressTracking, Long> {

    List<ProgressTracking> findByUserId(Long userId);

    Optional<ProgressTracking> findByUserIdAndStepId(Long userId, Long stepId);

    void deleteByUserId(Long userId);
}
