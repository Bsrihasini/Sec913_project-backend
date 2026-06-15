package mth.repository;

import mth.models.mongo.OnboardingLog;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OnboardingLogRepository extends MongoRepository<OnboardingLog, String> {
}
