package com.smartparty.auth;

import com.smartparty.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final JwtUtil jwtUtil;
    private final com.smartparty.user.UserService userService;

    public AuthController(JwtUtil jwtUtil, com.smartparty.user.UserService userService) {
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        String u = req.getUsername();
        String p = req.getPassword();
        
        com.smartparty.user.User user = userService.findByUsername(u);
        if (user != null) {
            if (user.isDeactivated()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "账号已注销"));
            }
            if (userService.matches(user, p)) {
                String role = user.getRole();
                String token = jwtUtil.generateToken(user.getUsername(), role, user.getId());
                userService.touchLogin(user.getId());
                return ResponseEntity.ok(new AuthResponse(token, user.getUsername(), role, user.getId(), user.isProfileCompleted(), user.getName(), user.getMajor(), user.getClassName()));
            }
        }
        
        // Fallback for hardcoded admin if DB is empty or issues
        if ("admin".equals(u) && "admin123".equals(p)) {
            String token = jwtUtil.generateToken(u, "ADMIN", 1L);
            return ResponseEntity.ok(new AuthResponse(token, u, "ADMIN", 1L, true, "System Administrator", null, null));
        }
        
        if ("user".equals(u) && "user123".equals(p)) {
            String token = jwtUtil.generateToken(u, "USER", 2L);
            return ResponseEntity.ok(new AuthResponse(token, u, "USER", 2L, false, null, null, null));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "invalid credentials"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String username = authentication.getName();
        String role = authentication.getAuthorities().stream().findFirst().map(a -> a.getAuthority().replace("ROLE_", "")).orElse("");
        Object details = authentication.getDetails();
        Long userId = details instanceof Long ? (Long) details : null;
        com.smartparty.user.User u = userService.findById(userId);
        boolean completed = u != null && u.isProfileCompleted();
        return ResponseEntity.ok(Map.of("username", username, "role", role, "userId", userId, "profileCompleted", completed));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body, jakarta.servlet.http.HttpServletRequest req) {
        String sid = body.getOrDefault("studentId", "");
        String name = body.getOrDefault("name", "");
        String major = body.getOrDefault("major", "");
        String className = body.getOrDefault("className", "");
        org.slf4j.LoggerFactory.getLogger(AuthController.class).info("register req sid={}, name={}, major={}, className={}", sid, name, major, className);
        String pwd = body.getOrDefault("password", "");
        String confirm = body.getOrDefault("confirm", "");
        boolean nameOk = name != null && name.trim().matches("[\\p{IsHan}]{2,4}");
        boolean sidOk = sid != null && sid.trim().matches("\\d{11}");
        java.util.List<String> majors = java.util.List.of("计算机","计算机科学与技术","软件工程","网络空间安全");
        boolean majorOk = major != null && majors.contains(major.trim());
        boolean classOk = className != null && className.trim().matches("\\d{4}");
        // Relaxed password requirement: at least 6 characters
        boolean pwdOk = pwd != null && pwd.length() >= 6;
        if (!(nameOk && sidOk && majorOk && classOk && pwdOk && pwd.equals(confirm))) {
            org.slf4j.LoggerFactory.getLogger(AuthController.class).warn("register invalid: nameOk={}, sidOk={}, majorOk={}, classOk={}, pwdOk={}, confirmOk={}", nameOk, sidOk, majorOk, classOk, pwdOk, pwd.equals(confirm));
            return ResponseEntity.badRequest().body(Map.of("message", "invalid register info"));
        }
        if (userService.existsUsername(sid)) {
            org.slf4j.LoggerFactory.getLogger(AuthController.class).warn("Duplicate register attempt sid={} from {}", sid, req.getRemoteAddr());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "该账号已经注册"));
        }
        userService.register(null, sid, name, pwd, major, className);
        return ResponseEntity.ok(Map.of("status", "OK"));
    }

    @GetMapping("/exists")
    public ResponseEntity<?> exists(@RequestParam String studentId) {
        boolean ok = studentId != null && studentId.matches("\\d{11}") && userService.existsUsername(studentId);
        return ResponseEntity.ok(Map.of("exists", ok));
    }
    @PostMapping("/deactivate")
    public ResponseEntity<?> deactivate(Authentication auth, @RequestBody Map<String, String> body) {
        if (auth == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        Object d = auth.getDetails();
        Long id = d instanceof Long ? (Long) d : null;
        String pwd = body.getOrDefault("password", "");
        try { userService.deactivate(id, pwd); } catch (IllegalStateException e) { return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage())); }
        return ResponseEntity.ok(Map.of("status", "OK"));
    }
}
