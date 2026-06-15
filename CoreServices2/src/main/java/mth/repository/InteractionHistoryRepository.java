package mth.repository;

import mth.models.mongo.InteractionHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface InteractionHistoryRepository extends MongoRepository<InteractionHistory, String> {
}
