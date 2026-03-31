package com.smartparty.portrait;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/growth/portrait")
public class StudentPortraitController {
    private final StudentPortraitService studentPortraitService;

    public StudentPortraitController(StudentPortraitService studentPortraitService) {
        this.studentPortraitService = studentPortraitService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> currentUserPortrait(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }
        Object details = authentication.getDetails();
        Long userId = details instanceof Long ? (Long) details : null;
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        try {
            Map<String, Object> portrait = studentPortraitService.getCurrentUserPortrait(userId);
            if (portrait == null) {
                return ResponseEntity.ok(Map.of("empty", true));
            }
            return ResponseEntity.ok(portrait);
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }
}
