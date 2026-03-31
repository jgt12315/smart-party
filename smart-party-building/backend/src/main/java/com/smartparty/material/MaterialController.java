package com.smartparty.material;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/materials")
public class MaterialController {
    private final MaterialService service;
    private final com.smartparty.user.UserService userService;
    private final AiDetectionService aiDetectionService;
    private final com.smartparty.growth.GrowthRecordService growthService;
    @Value("${upload.path}")
    private String uploadPath;

    public MaterialController(MaterialService service, 
                              com.smartparty.user.UserService userService, 
                              AiDetectionService aiDetectionService,
                              com.smartparty.growth.GrowthRecordService growthService) {
        this.service = service;
        this.userService = userService;
        this.aiDetectionService = aiDetectionService;
        this.growthService = growthService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(Authentication auth,
                                    @RequestParam("type") String type,
                                    @RequestParam("file") MultipartFile file) {
        try {
            if (auth == null) return ResponseEntity.status(401).build();
            String username = auth.getName();
            // ... existing logic for user retrieval ...
            com.smartparty.user.User u = userService.findByUsername(username);
            Long userId = u != null ? u.getId() : null;

            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("status","FAIL","message","未选择文件"));
            }
            // ... existing validation logic ...
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest().body(Map.of("status","FAIL","message","文件大小超过10MB限制"));
            }

            // File saving logic
            String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
            String filename = UUID.randomUUID().toString().replace("-", "") + (ext != null ? ("." + ext) : "");
            File dir = new File(uploadPath);
            if (!dir.exists()) dir.mkdirs();
            File target = new File(dir, filename);
            try (FileOutputStream fos = new FileOutputStream(target)) { fos.write(file.getBytes()); }

            Material m = new Material();
            m.setUsername(username);
            m.setUserId(userId);
            m.setType(type);
            m.setUrl(filename); // Store relative filename
            m.setStatus("待审");
            m.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            
            // AI Detection Init
            m.setAiCheckStatus("CHECKING");
            service.save(m);
            
            // Trigger Async AI Detection
            aiDetectionService.detectAiProbability(filename).thenAccept(rate -> {
                if (rate >= 0) {
                    m.setAiRate(rate);
                    m.setAiCheckStatus("DONE");
                } else {
                    m.setAiCheckStatus("FAILED");
                }
                service.save(m); // Update DB
            });

            return ResponseEntity.ok(Map.of(
                    "status", "OK",
                    "message", "上传成功，AI检测中...",
                    "fileUrl", "/api/public/files/" + filename,
                    "id", m.getId()
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "上传失败: " + e.getMessage()));
        }
    }

    @GetMapping("/my")
    public List<Material> my(Authentication auth) {
        return service.listByUser(auth.getName());
    }

    private boolean checkAdmin(Authentication auth) {
        if (auth == null) return false;
        // Debug logging
        System.out.println("DEBUG: Auth check for " + auth.getName() + ", authorities: " + auth.getAuthorities());
        return auth.getAuthorities().stream().anyMatch(a -> {
            String role = a.getAuthority();
            return "ROLE_ADMIN".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role) || "ROLE_admin".equalsIgnoreCase(role);
        });
    }

    @GetMapping("/pending")
    public ResponseEntity<?> pending(Authentication auth) {
        if (!checkAdmin(auth)) return ResponseEntity.status(403).body(Map.of("message", "权限不足"));
        List<Material> list = service.listPending();
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (Material m : list) {
            String branch = "";
            com.smartparty.user.User u = userService.findByUsername(m.getUsername());
            if (u != null && u.getBranch() != null) branch = u.getBranch();
            result.add(Map.of(
                "id", m.getId(),
                "type", m.getType(),
                "username", m.getUsername(),
                "status", m.getStatus(),
                "url", m.getUrl(),
                "createdAt", m.getCreatedAt().getTime(),
                "branch", branch,
                "aiRate", m.getAiRate() != null ? m.getAiRate() : 0.0,
                "aiCheckStatus", m.getAiCheckStatus() != null ? m.getAiCheckStatus() : "PENDING"
            ));
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approve(Authentication auth, @PathVariable("id") Long id, @RequestBody Map<String, Object> body) {
        try {
            if (!checkAdmin(auth)) {
                 return ResponseEntity.status(403).body(Map.of("message", "权限不足，仅管理员可操作"));
            }
            
            Material m = service.get(id);
            if (m == null) return ResponseEntity.status(404).body(Map.of("message", "该材料不存在或已被删除"));
            m.setStatus("通过");
            Object scoreObj = body.getOrDefault("score", 0);
            int score = scoreObj instanceof Number ? ((Number) scoreObj).intValue() : 0;
            m.setScore(score);
            m.setComment((String) body.getOrDefault("comment", ""));
            service.update(m);
            
            // Update Growth Profile
            if (m.getUserId() != null) {
                growthService.updateIdeologicalScore(m.getUserId(), m.getAiRate());
            }
            
            return ResponseEntity.ok(Map.of("ok", true));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "审核失败: " + e.getMessage()));
        }
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<?> reject(Authentication auth, @PathVariable("id") Long id, @RequestBody Map<String, String> body) {
        try {
            if (!checkAdmin(auth)) {
                 return ResponseEntity.status(403).body(Map.of("message", "权限不足，仅管理员可操作"));
            }
    
            Material m = service.get(id);
            if (m == null) return ResponseEntity.status(404).body(Map.of("message", "该材料不存在或已被删除"));
            m.setStatus("不通过");
            m.setComment(body.getOrDefault("comment", ""));
            service.update(m);
            return ResponseEntity.ok(Map.of("ok", true));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "审核失败: " + e.getMessage()));
        }
    }
}
