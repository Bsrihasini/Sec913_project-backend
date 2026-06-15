package mth.services;

import mth.models.OnboardingStep;
import mth.models.ProgressTracking;
import mth.repository.OnboardingRepository;
import mth.repository.ProgressRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OnboardingService {

    @Autowired
    private OnboardingRepository onboardingRepository;

    @Autowired
    private ProgressRepository progressRepository;

    public List<OnboardingStep> getAllSteps() {

        return onboardingRepository.findAll()
                .stream()
                .sorted((a, b) -> {
                    Integer first = a.getStepOrder() == null ? 0 : a.getStepOrder();
                    Integer second = b.getStepOrder() == null ? 0 : b.getStepOrder();
                    return first.compareTo(second);
                })
                .toList();
    }

    public ProgressTracking completeStep(
            Long userId,
            Long stepId
    ) {

        ProgressTracking progress =
                progressRepository.findByUserIdAndStepId(userId, stepId)
                        .orElseGet(ProgressTracking::new);

        progress.setUserId(userId);
        progress.setStepId(stepId);

        progress.setStatus("COMPLETED");

        progress.setCompletedAt(
                LocalDateTime.now()
        );

        return progressRepository.save(progress);
    }

    public List<ProgressTracking> getProgress(
            Long userId
    ) {

        return progressRepository.findByUserId(userId);
    }

    @Transactional
    public void resetProgress(
            Long userId
    ) {

        progressRepository.deleteByUserId(userId);
    }
}
