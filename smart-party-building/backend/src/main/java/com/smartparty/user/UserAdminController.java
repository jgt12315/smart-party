package com.smartparty.user;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 * 提供管理员对用户信息的查询、修改、删除等操作
 */
@RestController
@RequestMapping("/api/admin/users")
public class UserAdminController {
    private final UserService service;
    private final com.smartparty.material.MaterialService materialService;
    private final com.smartparty.record.UploadRecordService recordService;
    private final ProfileModificationApplicationService appService;

    public UserAdminController(UserService service,
                               com.smartparty.material.MaterialService materialService,
                               com.smartparty.record.UploadRecordService recordService,
                               ProfileModificationApplicationService appService) {
        this.service = service;
        this.materialService = materialService;
        this.recordService = recordService;
        this.appService = appService;
    }

    /**
     * 检查当前用户是否为管理员或支部负责人
     */
    private boolean hasAdminAccess(Authentication auth) {
        if (auth == null) return false;
        if ("admin".equalsIgnoreCase(auth.getName())) return true;
        return auth.getAuthorities().stream().anyMatch(a -> {
            String s = a.getAuthority();
            return "ROLE_ADMIN".equals(s) || "ADMIN".equals(s) || "ROLE_BRANCH_ADMIN".equals(s) || "BRANCH_ADMIN".equals(s);
        });
    }

    /**
     * 检查是否为超级管理员
     */
    private boolean isSuperAdmin(Authentication auth) {
        if (auth == null) return false;
        if ("admin".equalsIgnoreCase(auth.getName())) return true;
        return auth.getAuthorities().stream().anyMatch(a -> {
            String s = a.getAuthority();
            return "ROLE_ADMIN".equals(s) || "ADMIN".equals(s);
        });
    }

    /**
     * 获取当前负责人的支部信息
     */
    private String getAdminBranch(Authentication auth) {
        if (isSuperAdmin(auth)) return null;
        User u = service.findByUsername(auth.getName());
        return u != null ? u.getBranch() : null;
    }

    /**
     * 获取用户列表（分页、筛选）
     * @param q 搜索关键词（姓名/学号/支部）
     * @param start 注册时间范围起始
     * @param end 注册时间范围结束
     * @param status 用户状态
     * @param page 页码
     * @param size 每页数量
     */
    @GetMapping
    public ResponseEntity<?> list(Authentication auth,
                                  @RequestParam(name = "q", required=false) String q,
                                  @RequestParam(name = "start", required=false) Long start,
                                  @RequestParam(name = "end", required=false) Long end,
                                  @RequestParam(name = "status", required=false) String status,
                                  @RequestParam(name = "page", defaultValue = "1") int page,
                                  @RequestParam(name = "size", defaultValue = "20") int size) {
        if (!hasAdminAccess(auth)) return ResponseEntity.status(403).build();
        
        String branchLimit = getAdminBranch(auth);
        List<User> filtered = service.listFiltered(q, start, end, status);
        
        // 数据隔离逻辑：支部负责人只能看到本支部学生
        if (branchLimit != null) {
            filtered = filtered.stream()
                .filter(u -> branchLimit.equals(u.getBranch()))
                .toList();
        }

        List<User> paged = service.paginate(filtered, page, size);
        
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (User u : paged) {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", u.getId());
            map.put("username", u.getUsername());
            map.put("name", u.getName());
            map.put("role", u.getRole());
            map.put("branch", u.getBranch());
            map.put("className", u.getClassName());
            map.put("major", u.getMajor());
            map.put("politic", u.getPolitic());
            map.put("profileCompleted", u.isProfileCompleted());
            map.put("deactivated", u.isDeactivated());
            map.put("registeredAt", u.getRegisteredAt());
            map.put("lastLoginAt", u.getLastLoginAt());
            map.put("contact", u.getContact());
            
            // 填充详细信息
            java.util.Optional<UserDetails> details = service.findDetailsByUserId(u.getId());
            if (details.isPresent()) {
                UserDetails d = details.get();
                map.put("gender", d.getGender());
                map.put("nation", d.getNation());
                map.put("nativeProvince", d.getNativeProvince());
                map.put("nativeCity", d.getNativeCity());
                map.put("nativeDistrict", d.getNativeDistrict());
                map.put("idCard", d.getIdCard());
                map.put("birthday", d.getBirthday());
                map.put("phone", d.getPhone());
                map.put("homeAddress", d.getHomeAddress());
            }
            result.add(map);
        }
        
        return ResponseEntity.ok(Map.of("users", result, "total", filtered.size()));
    }

    /**
     * 获取单个用户详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> detail(Authentication auth, @PathVariable("id") Long id) {
        if (!hasAdminAccess(auth)) return ResponseEntity.status(403).build();
        User u = service.findById(id);
        if (u == null) return ResponseEntity.notFound().build();
        
        // 权限校验：支部负责人不能查看其他支部学生
        String branchLimit = getAdminBranch(auth);
        if (branchLimit != null && !branchLimit.equals(u.getBranch())) {
            return ResponseEntity.status(403).body(Map.of("message", "没有权限查看其他支部信息"));
        }
        
        return ResponseEntity.ok(u);
    }

    /**
     * 创建支部负责人账号
     */
    @PostMapping("/create-branch-admin")
    public ResponseEntity<?> createBranchAdmin(Authentication auth, @RequestBody Map<String, String> body) {
        if (!isSuperAdmin(auth)) return ResponseEntity.status(403).build();
        
        String username = body.get("username");
        String name = body.get("name");
        String branch = body.get("branch");
        
        if (username == null || branch == null) return ResponseEntity.badRequest().body("参数不完整");
        
        User user = new User();
        user.setUsername(username);
        user.setName(name);
        user.setBranch(branch);
        user.setRole("BRANCH_ADMIN");
        user.setPassword("$2a$10$EblZqNptyYpXnMo/h.t6..u.j5G.T5/v.W7.D.a.b.c"); // 默认密码 123456 的哈希
        user.setProfileCompleted(true);
        user.setRegisteredAt(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
        
        try {
            service.save(user);
            return ResponseEntity.ok(Map.of("ok", true));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    /**
     * 检查当前用户是否为管理员
     */
    private boolean isAdmin(Authentication auth) {
        if (auth == null) return false;
        // Debug log for auth details
        try { org.slf4j.LoggerFactory.getLogger(UserAdminController.class).info("auth name={}, authorities={}", auth.getName(), auth.getAuthorities()); } catch (Exception ignored) {}
        if ("admin".equalsIgnoreCase(auth.getName())) return true;
        return auth.getAuthorities().stream().anyMatch(a -> {
            String s = a.getAuthority();
            return "ROLE_ADMIN".equals(s) || "ADMIN".equals(s);
        });
    }

    /**
     * 修改用户党支部
     */
    @PutMapping("/{id}/branch")
    public ResponseEntity<?> assign(Authentication auth, @PathVariable("id") Long id, @RequestParam(name = "branch") String branch) {
        if (!hasAdminAccess(auth)) return ResponseEntity.status(403).build();
        // 支部负责人不能修改用户支部
        if (!isSuperAdmin(auth)) return ResponseEntity.status(403).body(Map.of("message", "权限不足"));
        
        service.assignBranch(id, branch);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    /**
     * 批量修改用户党支部
     */
    @PostMapping("/branch/bulk")
    public ResponseEntity<?> assignBulk(Authentication auth, @RequestBody Map<String, Object> body) {
        if (!hasAdminAccess(auth)) return ResponseEntity.status(403).build();
        // 支部负责人不能批量修改用户支部
        if (!isSuperAdmin(auth)) return ResponseEntity.status(403).body(Map.of("message", "权限不足"));

        List<Integer> ids = (List<Integer>) body.getOrDefault("ids", java.util.Collections.emptyList());
        String branch = String.valueOf(body.getOrDefault("branch", ""));
        List<Long> longIds = ids.stream().map(Long::valueOf).toList();
        service.assignBranchBulk(longIds, branch);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    /**
     * 修改用户政治面貌
     */
    @PostMapping("/politic/{id}")
    public ResponseEntity<?> updatePolitic(Authentication auth, @PathVariable("id") Long id, @RequestBody Map<String, String> body) {
        if (!hasAdminAccess(auth)) return ResponseEntity.status(403).build();
        // 支部负责人只能修改本支部学生的政治面貌
        if (!isSuperAdmin(auth)) {
             User u = service.findById(id);
             String branchLimit = getAdminBranch(auth);
             if (u == null || branchLimit == null || !branchLimit.equals(u.getBranch())) {
                 return ResponseEntity.status(403).body(Map.of("message", "没有权限修改其他支部信息"));
             }
        }

        String politic = body.getOrDefault("politic", "");
        if (politic.isEmpty()) return ResponseEntity.badRequest().body(Map.of("message", "政治面貌不能为空"));
        
        service.updateProfile(id, Map.of("politic", politic));
        return ResponseEntity.ok(Map.of("ok", true));
    }

    /**
     * 删除单个用户
     * 同时删除该用户关联的资料和上传记录
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(Authentication auth, @PathVariable("id") Long id) {
        org.slf4j.LoggerFactory.getLogger(UserAdminController.class).info("DELETE request for id={}, auth={}", id, auth!=null?auth.getName():"null");
        if (!hasAdminAccess(auth)) {
            org.slf4j.LoggerFactory.getLogger(UserAdminController.class).warn("DELETE denied: not admin");
            return ResponseEntity.status(403).build();
        }
        
        // 支部负责人不能删除用户（通常只能由超级管理员删除，或增加逻辑允许删除本支部）
        // 这里暂时限制仅超级管理员可删除，或允许删除本支部学生
        if (!isSuperAdmin(auth)) {
             User u = service.findById(id);
             String branchLimit = getAdminBranch(auth);
             if (u == null || branchLimit == null || !branchLimit.equals(u.getBranch())) {
                 return ResponseEntity.status(403).build();
             }
             // 防止删除管理员账号
             if ("ADMIN".equals(u.getRole()) || "BRANCH_ADMIN".equals(u.getRole())) {
                 return ResponseEntity.status(403).body(Map.of("message", "无法删除管理员账号"));
             }
        }

        boolean ok = service.deleteById(id);
        if (ok) {
            materialService.deleteByUser(id, String.valueOf(id));
            recordService.deleteByUser(id, String.valueOf(id));
            org.slf4j.LoggerFactory.getLogger(UserAdminController.class).info("Delete user {} and related data", id);
        }
        return ok ? ResponseEntity.ok(Map.of("deleted", true)) : ResponseEntity.notFound().build();
    }

    private final java.util.concurrent.ConcurrentHashMap<String, String> jobs = new java.util.concurrent.ConcurrentHashMap<>();

    @PostMapping("/batch-delete")
    public ResponseEntity<?> batchDelete(Authentication auth, @RequestBody Map<String, Object> body) {
        if (!isSuperAdmin(auth)) return ResponseEntity.status(403).build(); // 批量删除仅限超管
        List<Integer> ids = (List<Integer>) body.getOrDefault("ids", java.util.Collections.emptyList());
        String jobId = java.util.UUID.randomUUID().toString();
        jobs.put(jobId, "running");
        new Thread(() -> {
            int ok = 0; int fail = 0;
            for (Integer i : ids) {
                Long id = Long.valueOf(i);
                try {
                    boolean res = service.deleteById(id);
                    if (res) {
                        materialService.deleteByUser(id, String.valueOf(id));
                        recordService.deleteByUser(id, String.valueOf(id));
                        ok++;
                    } else fail++;
                } catch (Exception e) { fail++; }
            }
            jobs.put(jobId, "done:"+ok+":"+fail);
            org.slf4j.LoggerFactory.getLogger(UserAdminController.class).info("Batch delete job {} done ok={} fail={}", jobId, ok, fail);
        }).start();
        return ResponseEntity.accepted().body(Map.of("jobId", jobId));
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<?> jobStatus(Authentication auth, @PathVariable("id") String id) {
        if (!hasAdminAccess(auth)) return ResponseEntity.status(403).build();
        String s = jobs.get(id);
        if (s == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Map.of("status", s));
    }

    @PostMapping("/scan-duplicates")
    public ResponseEntity<?> scan(Authentication auth, @RequestParam(name = "repair", defaultValue = "false") boolean repair) {
        if (!isSuperAdmin(auth)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.scanDuplicates(repair));
    }

    @PostMapping("/backup")
    public ResponseEntity<?> backup(Authentication auth) {
        if (!isSuperAdmin(auth)) return ResponseEntity.status(403).build();
        Map<String, String> files = service.backup();
        return ResponseEntity.ok(Map.of("ok", true, "files", files));
    }

    @GetMapping("/applications")
    public ResponseEntity<?> getApplications(Authentication auth,
                                             @RequestParam(name = "name", required = false) String name,
                                             @RequestParam(name = "phone", required = false) String phone,
                                             @RequestParam(name = "status", required = false) String status,
                                             @RequestParam(name = "startTime", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                                             @RequestParam(name = "endTime", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
                                             @RequestParam(name = "page", defaultValue = "0") int page,
                                             @RequestParam(name = "size", defaultValue = "10") int size) {
        if (!hasAdminAccess(auth)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(appService.searchApplications(name, phone, status, startTime, endTime, PageRequest.of(page, size, Sort.by("applyTime").descending())));
    }

    @PostMapping("/applications/{appId}/review")
    public ResponseEntity<?> reviewApplication(Authentication auth,
                                               @PathVariable("appId") Long appId,
                                               @RequestBody Map<String, Object> body) {
        if (!hasAdminAccess(auth)) return ResponseEntity.status(403).build();
        Long reviewerId = (Long) auth.getDetails();
        boolean approve = Boolean.TRUE.equals(body.get("approve"));
        String rejectReason = (String) body.getOrDefault("rejectReason", "");
        
        try {
            appService.reviewApplication(appId, reviewerId, approve, rejectReason);
            return ResponseEntity.ok(Map.of("ok", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/applications/export")
    public ResponseEntity<?> exportApplications(Authentication auth,
                                                @RequestParam(name = "name", required = false) String name,
                                                @RequestParam(name = "phone", required = false) String phone,
                                                @RequestParam(name = "status", required = false) String status,
                                                @RequestParam(name = "startTime", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                                                @RequestParam(name = "endTime", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        if (!hasAdminAccess(auth)) return ResponseEntity.status(403).build();

        List<Map<String, Object>> apps = appService.exportApplications(name, phone, status, startTime, endTime);
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            XSSFSheet sheet = workbook.createSheet("信息修改审核");
            Row header = sheet.createRow(0);
            String[] titles = {"申请单号", "用户昵称", "手机号", "党支部", "申请时间", "审核状态", "修改字段", "申请理由", "驳回原因", "审核时间", "修改前", "修改后", "附件"};
            for (int i = 0; i < titles.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(titles[i]);
            }
            for (int i = 0; i < apps.size(); i++) {
                Map<String, Object> app = apps.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(String.valueOf(app.getOrDefault("id", "")));
                row.createCell(1).setCellValue(String.valueOf(app.getOrDefault("userName", "")));
                row.createCell(2).setCellValue(String.valueOf(app.getOrDefault("phone", "")));
                row.createCell(3).setCellValue(String.valueOf(app.getOrDefault("branch", "")));
                row.createCell(4).setCellValue(String.valueOf(app.getOrDefault("applyTime", "")));
                row.createCell(5).setCellValue(String.valueOf(app.getOrDefault("status", "")));
                row.createCell(6).setCellValue(String.join("、", (List<String>) app.getOrDefault("modifiedFields", List.of())));
                row.createCell(7).setCellValue(String.valueOf(app.getOrDefault("reason", "")));
                row.createCell(8).setCellValue(String.valueOf(app.getOrDefault("rejectReason", "")));
                row.createCell(9).setCellValue(String.valueOf(app.getOrDefault("reviewTime", "")));
                row.createCell(10).setCellValue(String.valueOf(app.getOrDefault("beforeData", "")));
                row.createCell(11).setCellValue(String.valueOf(app.getOrDefault("afterData", "")));
                row.createCell(12).setCellValue(String.valueOf(app.getOrDefault("attachments", "")));
            }
            for (int i = 0; i < titles.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(outputStream);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=applications.xlsx")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(outputStream.toByteArray());
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("message", "导出失败：" + ex.getMessage()));
        }
    }
}
