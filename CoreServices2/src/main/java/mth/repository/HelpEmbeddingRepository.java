package mth.repository;

import mth.models.mongo.HelpEmbedding;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface HelpEmbeddingRepository extends MongoRepository<HelpEmbedding, String> {
}
