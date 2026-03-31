package com.smartparty.record;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/records")
public class UploadRecordController {
    private final UploadRecordService service;
    public UploadRecordController(UploadRecordService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<?> add(Authentication auth, @RequestBody Map<String, Object> body) {
        if (auth == null) return ResponseEntity.status(401).build();
        String username = auth.getName();
        Object details = auth.getDetails();
        Long userId = details instanceof Long ? (Long) details : null;
        if (userId == null || username == null || username.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "invalid user association"));
        }
        String filename = String.valueOf(body.getOrDefault("filename", ""));
        long size = ((Number) body.getOrDefault("size", 0)).longValue();
        String status = String.valueOf(body.getOrDefault("status", "失败"));
        String type = String.valueOf(body.getOrDefault("type", ""));
        String url = String.valueOf(body.getOrDefault("url", ""));
        service.add(userId, username, filename, size, status, type, url);
        return ResponseEntity.ok(Map.of("status", "OK"));
    }

    @GetMapping("/my")
    public ResponseEntity<?> my(Authentication auth,
                                @RequestParam(required = false) String status,
                                @RequestParam(required = false) String type,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) Long start,
                                @RequestParam(required = false) Long end,
                                @RequestParam(defaultValue = "1") int page,
                                @RequestParam(defaultValue = "20") int size) {
        if (auth == null) return ResponseEntity.status(401).build();
        Object details = auth.getDetails();
        Long userId = details instanceof Long ? (Long) details : null;
        java.util.List<UploadRecord> records = service.pageMy(userId, auth.getName(), status, type, keyword, start, end, page, size);
        long total = service.listAdmin(userId, auth.getName(), status, type, keyword, start, end).size();
        return ResponseEntity.ok(Map.of("records", records, "total", total));
    }

    @GetMapping("/admin/search")
    public ResponseEntity<?> admin(Authentication auth,
                                   @RequestParam(required = false) Long userId,
                                   @RequestParam(required = false) String username,
                                   @RequestParam(required = false) String status,
                                   @RequestParam(required = false) String type,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) Long start,
                                   @RequestParam(required = false) Long end,
                                   @RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "20") int size) {
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) return ResponseEntity.status(403).build();
        java.util.List<UploadRecord> records = service.pageAdmin(userId, username, status, type, keyword, start, end, page, size);
        long total = service.listAdmin(userId, username, status, type, keyword, start, end).size();
        return ResponseEntity.ok(Map.of("records", records, "total", total));
    }

    @GetMapping("/admin/export")
    public ResponseEntity<?> export(Authentication auth,
                                    @RequestParam(required = false) Long userId,
                                    @RequestParam(required = false) String username,
                                    @RequestParam(required = false) String status,
                                    @RequestParam(required = false) String type,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Long start,
                                    @RequestParam(required = false) Long end) {
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) return ResponseEntity.status(403).build();
        List<UploadRecord> list = service.listAdmin(userId, username, status, type, keyword, start, end);
        String header = "userId,username,filename,size,status,type,url,time\n";
        String body = list.stream().map(r -> String.join(",",
                String.valueOf(r.getUserId()),
                safe(r.getUsername()),
                safe(r.getFilename()),
                String.valueOf(r.getSize()),
                safe(r.getStatus()),
                safe(r.getType()),
                safe(r.getUrl()),
                r.getTime() != null ? r.getTime().toString() : ""
        )).collect(Collectors.joining("\n"));
        byte[] bytes = (header + body).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        ByteArrayResource res = new ByteArrayResource(bytes);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=upload_records.csv")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(res);
    }

    @PostMapping("/admin/backfill-userid")
    public ResponseEntity<?> backfill(Authentication auth, com.smartparty.user.UserService userService) {
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) return ResponseEntity.status(403).build();
        int updated = service.backfillUserId(userService);
        return ResponseEntity.ok(Map.of("updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> remove(Authentication auth, @PathVariable Long id) {
        if (auth == null) return ResponseEntity.status(401).build();
        String username = auth.getName();
        boolean ok = service.removeOwn(id, username);
        return ok ? ResponseEntity.ok(Map.of("deleted", true)) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<?> removeAdmin(Authentication auth, @PathVariable Long id) {
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) return ResponseEntity.status(403).build();
        boolean ok = service.removeAdmin(id);
        return ok ? ResponseEntity.ok(Map.of("deleted", true)) : ResponseEntity.notFound().build();
    }

    private String safe(String s) { return s == null ? "" : s.replace("\n", " ").replace(",", " "); }
}
