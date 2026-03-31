package com.smartparty.ai;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/admin/ai")
public class AiAdminController {

    private final AiService aiService;

    public AiAdminController(AiService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(aiService.getStats());
    }

    @GetMapping("/knowledge")
    public ResponseEntity<List<Map<String, Object>>> getKnowledgeList() {
        return ResponseEntity.ok(aiService.getKnowledgeList());
    }

    @PostMapping("/knowledge")
    public ResponseEntity<Map<String, Object>> addKnowledge(@RequestBody Map<String, Object> item) {
        return ResponseEntity.ok(aiService.addKnowledge(item));
    }

    @PutMapping("/knowledge")
    public ResponseEntity<Map<String, Object>> updateKnowledge(@RequestBody Map<String, Object> item) {
        return ResponseEntity.ok(aiService.updateKnowledge(item));
    }

    @DeleteMapping("/knowledge/{id}")
    public ResponseEntity<Map<String, Object>> deleteKnowledge(@PathVariable("id") int id) {
        return ResponseEntity.ok(aiService.deleteKnowledge(id));
    }

    @GetMapping("/missed")
    public ResponseEntity<List<Map<String, Object>>> getMissedQuestions() {
        return ResponseEntity.ok(aiService.getMissedQuestions());
    }

    @GetMapping("/feedback")
    public ResponseEntity<List<Map<String, Object>>> getFeedbackList() {
        return ResponseEntity.ok(aiService.getFeedbackList());
    }

    @GetMapping("/audit")
    public ResponseEntity<Map<String, Object>> getAuditLogs() {
        return ResponseEntity.ok(aiService.getAuditLogs());
    }
    
    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getUsersList() {
        return ResponseEntity.ok(aiService.getUsersList());
    }
    
    @GetMapping("/history/{userId}")
    public ResponseEntity<List<Map<String, Object>>> getUserHistory(@PathVariable("userId") int userId) {
        return ResponseEntity.ok(aiService.getUserHistory(userId));
    }

    @GetMapping("/export-blacklist")
    public ResponseEntity<org.springframework.core.io.Resource> exportBlacklist() {
        return aiService.exportBlacklist();
    }
}
