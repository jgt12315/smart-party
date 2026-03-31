package com.smartparty.material;

import org.apache.tika.Tika;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class AiDetectionService {

    private final Tika tika = new Tika();
    private final RestTemplate restTemplate = new RestTemplate();
    private final String AI_DETECTION_SERVICE_URL = "http://ai-detection-service:8000/detect";

    /**
     * AI Content Detection Service.
     * Upgraded to use AIGC_text_detector(zhv2) via Python Microservice.
     */
    @Async
    public CompletableFuture<Double> detectAiProbability(String relativePath) {
        try {
            // 1. Extract text from file (Pre-processing)
            String filename = relativePath.substring(relativePath.lastIndexOf("/") + 1);
            File file = Paths.get("uploads", filename).toFile();
            
            String content = "";
            if (file.exists()) {
                content = tika.parseToString(file);
                // Log extracted content preview for debugging
                String preview = content.length() > 100 ? content.substring(0, 100).replace('\n', ' ') + "..." : content;
                System.out.println("Extracted text from " + filename + " (Length: " + content.length() + "): " + preview);
            } else {
                // Fallback if file not found locally
                System.err.println("File not found for AI detection: " + filename);
                return CompletableFuture.completedFuture(0.0);
            }

            if (content == null || content.trim().isEmpty()) {
                return CompletableFuture.completedFuture(0.0);
            }

            // 2. Call AI Detection Service (Inference)
            Map<String, String> request = Map.of("text", content);
            try {
                ResponseEntity<Map> response = restTemplate.postForEntity(AI_DETECTION_SERVICE_URL, request, Map.class);
                
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    Map<String, Object> body = response.getBody();
                    if (body.containsKey("ai_probability")) {
                        Object probObj = body.get("ai_probability");
                        double aiRate = 0.0;
                        if (probObj instanceof Number) {
                            aiRate = ((Number) probObj).doubleValue();
                        }
                        return CompletableFuture.completedFuture(aiRate);
                    }
                }
                
                System.err.println("AI Detection Service returned unexpected response: " + response);
                return CompletableFuture.completedFuture(0.0); // Fail safe

            } catch (Exception e) {
                System.err.println("Failed to call AI Detection Service: " + e.getMessage());
                // Fallback or error? User said "downgrade to return empty/null".
                // But method signature returns Double. Returning 0.0 or -1.0 is appropriate.
                // Existing code returned -1.0 on error.
                return CompletableFuture.completedFuture(-1.0);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return CompletableFuture.completedFuture(-1.0); // Error code
        }
    }
}
