package com.smartparty.ai;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import java.util.Map;

@Service
public class AiService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String AI_SERVICE_URL = "http://ai-service:8000";

    public Map<String, Object> ask(Long userId, String question) {
        try {
            Map<String, Object> request = Map.of("user_id", userId, "question", question);
            ResponseEntity<Map> response = restTemplate.postForEntity(AI_SERVICE_URL + "/ask", request, Map.class);
            return response.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("answer", "AI服务暂时不可用，请稍后再试。", "source", "系统错误");
        }
    }



    public ResponseEntity<org.springframework.core.io.Resource> exportBlacklist() {
        try {
            // 1. 获取字节数组
            ResponseEntity<byte[]> response = restTemplate.getForEntity(AI_SERVICE_URL + "/admin/export-blacklist", byte[].class);
            
            // 2. 包装为 ByteArrayResource
            if (response.getBody() == null) {
                return ResponseEntity.noContent().build();
            }
            
            ByteArrayResource resource = new ByteArrayResource(response.getBody());

            // 3. 重新构建响应，确保 Header 正确
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                    .contentType(MediaType.parseMediaType("text/csv;charset=utf-8"))
                    .body(resource);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    public Map<String, Object> feedback(Long qaId, int isHelpful, String comment) {
        try {
            Map<String, Object> request = Map.of("qa_id", qaId, "is_helpful", isHelpful, "comment", comment);
            ResponseEntity<Map> response = restTemplate.postForEntity(AI_SERVICE_URL + "/feedback", request, Map.class);
            return response.getBody();
        } catch (Exception e) {
            return Map.of("status", "error", "msg", e.getMessage());
        }
    }

    // --- Admin & Stats Proxies ---

    public Map<String, Object> getStats() {
        return restTemplate.getForObject(AI_SERVICE_URL + "/api/stats", Map.class);
    }

    public java.util.List<Map<String, Object>> getKnowledgeList() {
        return restTemplate.getForObject(AI_SERVICE_URL + "/admin/list", java.util.List.class);
    }

    public Map<String, Object> addKnowledge(Map<String, Object> item) {
        return restTemplate.postForObject(AI_SERVICE_URL + "/admin/add", item, Map.class);
    }

    public Map<String, Object> updateKnowledge(Map<String, Object> item) {
        return restTemplate.postForObject(AI_SERVICE_URL + "/admin/update", item, Map.class);
    }

    public Map<String, Object> deleteKnowledge(int id) {
        try {
            restTemplate.delete(AI_SERVICE_URL + "/admin/delete/" + id);
            return Map.of("success", true, "msg", "删除成功");
        } catch (Exception e) {
            return Map.of("success", false, "msg", "删除失败: " + e.getMessage());
        }
    }

    public java.util.List<Map<String, Object>> getMissedQuestions() {
        return restTemplate.getForObject(AI_SERVICE_URL + "/admin/missed", java.util.List.class);
    }

    public java.util.List<Map<String, Object>> getFeedbackList() {
        return restTemplate.getForObject(AI_SERVICE_URL + "/admin/feedback_list", java.util.List.class);
    }

    public Map<String, Object> getAuditLogs() {
        return restTemplate.getForObject(AI_SERVICE_URL + "/admin/audit-logs", Map.class);
    }
    
    public java.util.List<Map<String, Object>> getUsersList() {
        return restTemplate.getForObject(AI_SERVICE_URL + "/api/users_list", java.util.List.class);
    }
    
    public java.util.List<Map<String, Object>> getUserHistory(int userId) {
        return restTemplate.getForObject(AI_SERVICE_URL + "/api/user_history/" + userId, java.util.List.class);
    }
}
