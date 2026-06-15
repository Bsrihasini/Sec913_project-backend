package mth.repository;

import mth.models.OnboardingStep;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OnboardingRepository
        extends JpaRepository<OnboardingStep, Long> {
}