package com.smartparty.portrait;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/student-portraits")
public class StudentPortraitAdminController {
    private final StudentPortraitService studentPortraitService;

    public StudentPortraitAdminController(StudentPortraitService studentPortraitService) {
        this.studentPortraitService = studentPortraitService;
    }

    @PostMapping("/import")
    public ResponseEntity<?> importExcel(Authentication authentication, @RequestParam("file") MultipartFile file) {
        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }
        try {
            return ResponseEntity.ok(studentPortraitService.importExcel(file));
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> pagePortraits(Authentication authentication,
                                          @RequestParam(name = "keyword", required = false) String keyword,
                                          @RequestParam(name = "page", defaultValue = "0") int page,
                                          @RequestParam(name = "size", defaultValue = "10") int size) {
        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(studentPortraitService.pagePortraits(keyword, PageRequest.of(page, size)));
    }

    @GetMapping("/{portraitId}")
    public ResponseEntity<?> portraitDetail(Authentication authentication, @PathVariable("portraitId") Long portraitId) {
        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }
        try {
            return ResponseEntity.ok(studentPortraitService.getPortraitDetail(portraitId));
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @GetMapping("/weights")
    public ResponseEntity<?> weights(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(studentPortraitService.getWeightSettings());
    }

    @PutMapping("/weights")
    public ResponseEntity<?> updateWeights(Authentication authentication, @RequestBody List<Map<String, Object>> body) {
        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }
        try {
            studentPortraitService.updateWeights(body);
            return ResponseEntity.ok(Map.of("message", "权重已更新并立即生效"));
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }
}
