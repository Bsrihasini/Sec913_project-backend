package mth.controller;

import mth.models.OnboardingStep;
import mth.models.ProgressTracking;
import mth.services.OnboardingService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/onboarding")
@CrossOrigin("*")
public class OnboardingController {

    @Autowired
    private OnboardingService onboardingService;

    @GetMapping("/steps")
    public List<OnboardingStep> getSteps() {

        return onboardingService.getAllSteps();
    }

    @PostMapping("/complete")
    public ProgressTracking completeStep(
            @RequestBody Map<String, Long> req
    ) {

        return onboardingService.completeStep(
                req.get("userId"),
                req.get("stepId")
        );
    }

    @GetMapping("/progress/{userId}")
    public List<ProgressTracking> progress(
            @PathVariable Long userId
    ) {

        return onboardingService.getProgress(userId);
    }

    @DeleteMapping("/progress/{userId}")
    public Map<String, Object> resetProgress(
            @PathVariable Long userId
    ) {

        onboardingService.resetProgress(userId);

        return Map.of(
                "code", 200,
                "message", "Progress reset"
        );
    }
}
