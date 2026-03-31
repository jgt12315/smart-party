package com.smartparty.ai;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;
    private final com.smartparty.user.UserService userService;

    public AiController(AiService aiService, com.smartparty.user.UserService userService) {
        this.aiService = aiService;
        this.userService = userService;
    }

    @PostMapping("/ask")
    public ResponseEntity<?> ask(Authentication auth, @RequestBody Map<String, String> body) {
        if (auth == null) return ResponseEntity.status(401).build();
        
        String username = auth.getName();
        com.smartparty.user.User u = userService.findByUsername(username);
        if (u == null) return ResponseEntity.status(404).build();
        
        String question = body.get("question");
        if (question == null || question.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "问题不能为空"));
        }
        
        return ResponseEntity.ok(aiService.ask(u.getId(), question));
    }
    
    @PostMapping("/feedback")
    public ResponseEntity<?> feedback(Authentication auth, @RequestBody Map<String, Object> body) {
        if (auth == null) return ResponseEntity.status(401).build();
        
        Long qaId = ((Number) body.get("qa_id")).longValue();
        int isHelpful = ((Number) body.get("is_helpful")).intValue();
        String comment = (String) body.getOrDefault("comment", "");
        
        return ResponseEntity.ok(aiService.feedback(qaId, isHelpful, comment));
    }
}
