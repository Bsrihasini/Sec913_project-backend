package mth.services;

import jakarta.annotation.PostConstruct;
import mth.models.mongo.HelpEmbedding;
import mth.models.mongo.InteractionHistory;
import mth.models.mongo.OnboardingLog;
import mth.repository.HelpEmbeddingRepository;
import mth.repository.InteractionHistoryRepository;
import mth.repository.OnboardingLogRepository;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class HelpSearchService {

    private static final int VECTOR_SIZE = 64;
    private static final String VECTOR_INDEX_NAME = "help_embedding_vector_index";

    @Autowired
    private HelpEmbeddingRepository helpEmbeddingRepository;

    @Autowired
    private InteractionHistoryRepository interactionHistoryRepository;

    @Autowired
    private OnboardingLogRepository onboardingLogRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @PostConstruct
    public void seedHelpArticles() {
        if (helpEmbeddingRepository.count() > 0) {
            return;
        }

        List<HelpEmbedding> articles = List.of(
                createArticle(
                        "How to complete onboarding",
                        "📊 1. Open Dashboard and check your progress.\n👤 2. Open User Profile and save your details.\n💬 3. Open Help Center and ask one question.\n🔔 4. Open Preferences and enable alerts.\n🛒 5. Open demo apps and place an order.\n✅ 6. Open Workflow and complete each step.\nIf you have any other query, ask me 🙂",
                        List.of("complete", "onboarding", "workflow", "dashboard", "steps")
                ),
                createArticle(
                        "Steps to configure profile",
                        "👤 1. Open User Profile.\n✍️ 2. Fill your name, email, phone, and delivery notes.\n🖼️ 3. Add a profile photo.\n💾 4. Click Save profile.\n✅ 5. Go back to Workflow and complete the profile step.\nIf you have any other query, ask me 🙂",
                        List.of("profile", "configure", "save", "photo", "details")
                ),
                createArticle(
                        "How to check my orders",
                        "📦 1. Open the left side menu.\n🛒 2. Click Amazon Demo, Blinkit Demo, or Ola Demo.\n📋 3. Look at the order panel on the right side.\n👤 4. If you are admin, open Admin Profile and select the user.\n✅ 5. You can see product name, price, quantity, status, and address.\nIf you have any other query, ask me 🙂",
                        List.of("orders", "order", "check", "product", "status")
                ),
                createArticle(
                        "How to set delivery address",
                        "👤 1. Open User Profile.\n📍 2. Go to Delivery notes and shopping preferences.\n✍️ 3. Type your delivery address or notes.\n💾 4. Click Save profile.\n🛒 5. Use the demo app to place an order.\nIf you have any other query, ask me 🙂",
                        List.of("delivery", "address", "profile", "notes")
                ),
                createArticle(
                        "How to enable notifications",
                        "🔔 1. Open Preferences.\n✅ 2. Click Enable alerts.\n👍 3. Allow notification permission if the browser asks.\n📋 4. Go back to Workflow.\n✅ 5. Complete the preferences step.\nIf you have any other query, ask me 🙂",
                        List.of("notifications", "alerts", "preferences", "enable")
                )
        );

        helpEmbeddingRepository.saveAll(articles);
    }

    public Map<String, Object> search(String query, Long userId, Long currentStepId) {
        List<Double> queryVector = createEmbedding(query);
        List<Map<String, Object>> results = searchWithAtlasVector(queryVector);

        if (results.isEmpty()) {
            results = searchWithLocalCosine(queryVector);
        }

        saveHistory(query, userId, currentStepId, results);
        saveLog(query, userId, currentStepId, results);

        Map<String, Object> response = new HashMap<>();
        response.put("query", query);
        response.put("results", results);
        response.put("source", results.isEmpty() ? "none" : "mongodb");
        return response;
    }

    private HelpEmbedding createArticle(String title, String content, List<String> keywords) {
        HelpEmbedding article = new HelpEmbedding();
        article.setTitle(title);
        article.setContent(content);
        article.setKeywords(keywords);
        article.setEmbedding(createEmbedding(title + " " + content + " " + String.join(" ", keywords)));
        return article;
    }

    private List<Map<String, Object>> searchWithAtlasVector(List<Double> queryVector) {
        try {
            Document vectorSearch = new Document("$vectorSearch", new Document()
                    .append("index", VECTOR_INDEX_NAME)
                    .append("path", "embedding")
                    .append("queryVector", queryVector)
                    .append("numCandidates", 100)
                    .append("limit", 3));

            Document project = new Document("$project", new Document()
                    .append("_id", 0)
                    .append("title", 1)
                    .append("content", 1)
                    .append("keywords", 1)
                    .append("score", new Document("$meta", "vectorSearchScore")));

            return mongoTemplate
                    .getCollection("help_embeddings")
                    .aggregate(List.of(vectorSearch, project))
                    .into(new ArrayList<>())
                    .stream()
                    .map(this::documentToMap)
                    .toList();
        } catch (Exception error) {
            return List.of();
        }
    }

    private List<Map<String, Object>> searchWithLocalCosine(List<Double> queryVector) {
        return helpEmbeddingRepository
                .findAll()
                .stream()
                .map(article -> articleToResult(article, cosine(queryVector, article.getEmbedding())))
                .sorted(Comparator.comparing((Map<String, Object> item) -> (Double) item.get("score")).reversed())
                .limit(3)
                .toList();
    }

    private void saveHistory(String query, Long userId, Long currentStepId, List<Map<String, Object>> results) {
        InteractionHistory history = new InteractionHistory();
        history.setUserId(userId);
        history.setCurrentStepId(currentStepId);
        history.setAction("HELP_SEARCH");
        history.setQuery(query);
        interactionHistoryRepository.save(history);
    }

    private void saveLog(String query, Long userId, Long currentStepId, List<Map<String, Object>> results) {
        OnboardingLog log = new OnboardingLog();
        log.setUserId(userId);
        log.setStepId(currentStepId);
        log.setEventType("HELP_SEARCH");
        log.setMessage("Help search: " + query + ". Results: " + results.size());
        onboardingLogRepository.save(log);
    }

    private Map<String, Object> articleToResult(HelpEmbedding article, double score) {
        Map<String, Object> item = new HashMap<>();
        item.put("title", article.getTitle());
        item.put("content", article.getContent());
        item.put("keywords", article.getKeywords());
        item.put("score", score);
        return item;
    }

    private Map<String, Object> documentToMap(Document document) {
        Map<String, Object> item = new HashMap<>();
        item.put("title", document.getString("title"));
        item.put("content", document.getString("content"));
        item.put("keywords", document.get("keywords"));
        item.put("score", document.getDouble("score"));
        return item;
    }

    private List<Double> createEmbedding(String text) {
        double[] values = new double[VECTOR_SIZE];
        String normalized = text == null ? "" : text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]", " ");
        String[] words = normalized.split("\\s+");

        for (String word : words) {
            if (word.isBlank()) {
                continue;
            }

            int index = Math.abs(word.hashCode()) % VECTOR_SIZE;
            values[index] += 1.0;
        }

        double length = 0.0;
        for (double value : values) {
            length += value * value;
        }

        length = Math.sqrt(length);
        List<Double> embedding = new ArrayList<>();

        for (double value : values) {
            embedding.add(length == 0.0 ? 0.0 : value / length);
        }

        return embedding;
    }

    private double cosine(List<Double> left, List<Double> right) {
        if (left == null || right == null || left.size() != right.size()) {
            return 0.0;
        }

        double score = 0.0;

        for (int index = 0; index < left.size(); index++) {
            score += left.get(index) * right.get(index);
        }

        return score;
    }
}
