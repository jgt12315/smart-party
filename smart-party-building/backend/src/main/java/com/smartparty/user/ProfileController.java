package com.smartparty.user;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final UserService service;
    private final ProfileModificationApplicationService appService;
    private final ObjectMapper objectMapper;

    public ProfileController(UserService service, ProfileModificationApplicationService appService, ObjectMapper objectMapper) {
        this.service = service;
        this.appService = appService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body(java.util.Map.of("error","unauthorized"));
        Object d = auth.getDetails();
        Long id = d instanceof Long ? (Long) d : null;
        User u = service.findById(id);
        if (u == null) return ResponseEntity.status(404).body(java.util.Map.of("error","not_found"));
        String masked = "";
        if (u.getStudentNumberHash() != null) masked = "已提交"; // 避免返回明文，展示状态
        return ResponseEntity.ok(Map.of(
                "id", u.getId(),
                "username", u.getUsername(),
                "studentNo", u.getUsername(),
                "name", u.getName(),
                "major", u.getMajor(),
                "className", u.getClassName(),
                "branch", u.getBranch(),
                "politic", u.getPolitic(),
                "studentNumberStatus", masked,
                "profileCompleted", u.isProfileCompleted()
        ));
    }

    @GetMapping("/registration")
    public ResponseEntity<?> registration(@RequestParam String username) {
        if (username == null || username.isBlank()) return ResponseEntity.badRequest().body(java.util.Map.of("error","bad_request","message","username required"));
        User u = service.findByUsername(username);
        if (u == null) return ResponseEntity.status(404).body(java.util.Map.of("error","not_found","message","user not found"));
        return ResponseEntity.ok(Map.of(
                "username", u.getUsername(),
                "name", u.getName(),
                "major", u.getMajor(),
                "className", u.getClassName()
        ));
    }

    @GetMapping("/details")
    public ResponseEntity<?> getDetails(Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body(java.util.Map.of("error","unauthorized"));
        Object d0 = auth.getDetails();
        Long id = d0 instanceof Long ? (Long) d0 : null;
        java.util.Optional<UserDetails> opt = service.findDetailsByUserId(id);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(java.util.Map.of("error","not_found"));
        UserDetails det = opt.get();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("gender", det.getGender());
        result.put("nation", det.getNation());
        result.put("province", det.getNativeProvince());
        result.put("city", det.getNativeCity());
        result.put("district", det.getNativeDistrict());
        result.put("idCard", det.getIdCard());
        result.put("birthday", det.getBirthday());
        result.put("phone", det.getPhone());
        result.put("homeAddress", det.getHomeAddress());
        result.put("leagueMember", Boolean.TRUE.equals(det.getLeagueMember()));
        result.put("partyPost", det.getPartyPost());
        result.put("joinPartyTime", det.getJoinPartyTime());
        result.put("extraInfo", parseExtraInfo(det.getExtraInfo()));
        return ResponseEntity.ok(result);
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submit(Authentication auth, @RequestBody Map<String, String> body) {
        if (auth == null) return ResponseEntity.status(401).build();
        Object d = auth.getDetails();
        Long id = d instanceof Long ? (Long) d : null;
        String studentNo = body.getOrDefault("studentNo", "");
        String name = body.getOrDefault("name", "");
        String major = body.getOrDefault("major", "");
        String className = body.getOrDefault("className", "");
        String branch = body.getOrDefault("branch", "");
        String politic = body.getOrDefault("politic", "");
        java.util.List<String> branches = java.util.List.of("计算机学生党支部","软件工程学生第一党支部","软件工程学生第二党支部","网络（安全）学生党支部","数据挖掘实验室学生党支部","研究生党支部");
        java.util.List<String> stages = java.util.List.of("入党申请人","积极分子","发展对象","预备党员","正式党员");
        if (!studentNo.matches("\\d{11}") || !name.matches("[\\p{IsHan}]{2,4}") || !className.matches("\\d{4}") || !java.util.List.of("计算机","计算机科学与技术","软件工程","网络空间安全").contains(major) || !branches.contains(branch) || !stages.contains(politic)) {
            return ResponseEntity.badRequest().body(Map.of("message", "invalid profile info"));
        }
        try { service.submitProfile(id, studentNo, name, major, className, branch, politic); }
        catch (IllegalStateException e) { return ResponseEntity.status(409).body(Map.of("message", e.getMessage())); }
        return ResponseEntity.ok(Map.of("status", "OK"));
    }

    @PostMapping("/details")
    public ResponseEntity<?> details(Authentication auth, @RequestBody Map<String, Object> body) {
        if (auth == null) return ResponseEntity.status(401).build();
        Object d0 = auth.getDetails();
        Long id = d0 instanceof Long ? (Long) d0 : null;
        UserDetails d = new UserDetails();
        d.setGender(String.valueOf(body.getOrDefault("gender", "")));
        d.setNation(String.valueOf(body.getOrDefault("nation", "")));
        d.setNativeProvince(String.valueOf(body.getOrDefault("province", "")));
        d.setNativeCity(String.valueOf(body.getOrDefault("city", "")));
        d.setNativeDistrict(String.valueOf(body.getOrDefault("district", "")));
        d.setIdCard(String.valueOf(body.getOrDefault("idCard", "")));
        d.setBirthday(String.valueOf(body.getOrDefault("birthday", "")));
        d.setPhone(String.valueOf(body.getOrDefault("phone", "")));
        d.setHomeAddress(String.valueOf(body.getOrDefault("homeAddress", "")));
        Object lm = body.getOrDefault("leagueMember", false);
        d.setLeagueMember(lm instanceof Boolean ? (Boolean) lm : Boolean.valueOf(String.valueOf(lm)));
        if (!(d.getGender().matches("男|女") && d.getIdCard().matches("\\d{17}[0-9Xx]") && d.getPhone().matches("1\\d{10}") && !d.getHomeAddress().isBlank())) {
            return ResponseEntity.badRequest().body(Map.of("message", "invalid details"));
        }
        service.submitProfileDetails(id, d);
        return ResponseEntity.ok(Map.of("status", "OK"));
    }

    @PostMapping("/update")
    public ResponseEntity<?> update(Authentication auth, @RequestBody ProfileModificationSubmitRequest body) {
        if (auth == null) return ResponseEntity.status(401).build();
        Object d = auth.getDetails();
        Long id = d instanceof Long ? (Long) d : null;
        try {
            appService.submitApplication(id, body);
            return ResponseEntity.ok(Map.of("ok", true, "message", "Application submitted successfully"));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/applications")
    public ResponseEntity<?> getApplications(Authentication auth,
                                             @RequestParam(name = "page", defaultValue = "0") int page,
                                             @RequestParam(name = "size", defaultValue = "10") int size) {
        if (auth == null) return ResponseEntity.status(401).build();
        Long id = (Long) auth.getDetails();
        return ResponseEntity.ok(appService.getUserApplications(id, PageRequest.of(page, size, Sort.by("applyTime").descending())));
    }

    @PostMapping("/applications/{appId}/withdraw")
    public ResponseEntity<?> withdrawApplication(Authentication auth, @PathVariable("appId") Long appId) {
        if (auth == null) return ResponseEntity.status(401).build();
        Long id = (Long) auth.getDetails();
        try {
            appService.withdrawApplication(id, appId);
            return ResponseEntity.ok(Map.of("ok", true));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    private Map<String, String> parseExtraInfo(String extraInfo) {
        if (extraInfo == null || extraInfo.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(extraInfo, new TypeReference<>() {});
        } catch (Exception ex) {
            return Map.of();
        }
    }
}
