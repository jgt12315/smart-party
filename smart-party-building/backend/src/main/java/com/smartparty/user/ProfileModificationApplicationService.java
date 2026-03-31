package com.smartparty.user;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartparty.common.LockService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Service
public class ProfileModificationApplicationService {
    private final ProfileModificationApplicationRepository repository;
    private final UserService userService;
    private final LockService lockService;
    private final ObjectMapper objectMapper;
    private final UserDetailsRepository userDetailsRepository;
    private final DataSyncLogRepository dataSyncLogRepository;
    private final ProfileReviewMessageService reviewMessageService;

    public ProfileModificationApplicationService(ProfileModificationApplicationRepository repository,
                                                 UserService userService,
                                                 LockService lockService,
                                                 ObjectMapper objectMapper,
                                                 UserDetailsRepository userDetailsRepository,
                                                 DataSyncLogRepository dataSyncLogRepository,
                                                 ProfileReviewMessageService reviewMessageService) {
        this.repository = repository;
        this.userService = userService;
        this.lockService = lockService;
        this.objectMapper = objectMapper;
        this.userDetailsRepository = userDetailsRepository;
        this.dataSyncLogRepository = dataSyncLogRepository;
        this.reviewMessageService = reviewMessageService;
    }

    @Transactional
    public void submitApplication(Long userId, ProfileModificationSubmitRequest request) {
        String lockKey = "profile_modify_" + userId;
        boolean acquired = lockService.tryLock(lockKey);
        if (!acquired) {
            throw new IllegalStateException("请勿重复提交");
        }
        try {
            Map<String, String> changes = sanitizeChanges(request == null ? null : request.getChanges());
            if (changes.isEmpty()) {
                throw new IllegalStateException("请至少填写一个修改字段");
            }
            User user = userService.findById(userId);
            if (user == null) throw new IllegalStateException("用户不存在");
            if (repository.existsByUserIdAndStatus(userId, "PENDING")) {
                throw new IllegalStateException("您已有待审核申请，请勿重复提交");
            }
            UserDetails details = userService.findDetailsByUserId(userId).orElse(new UserDetails());
            Map<String, String> before = buildBeforeSnapshot(user, details, changes);
            ProfileModificationApplication app = new ProfileModificationApplication();
            app.setUserId(userId);
            app.setApplyTime(LocalDateTime.now());
            app.setStatus("PENDING");
            app.setReason(request == null ? "" : safeTrim(request.getReason()));
            app.setRejectReason("");
            try {
                app.setBeforeData(objectMapper.writeValueAsString(before));
                app.setAfterData(objectMapper.writeValueAsString(changes));
                app.setAttachments(objectMapper.writeValueAsString(normalizeAttachments(request == null ? null : request.getAttachments())));
            } catch (Exception e) {
                throw new RuntimeException("JSON error", e);
            }
            repository.save(app);
        } finally {
            lockService.unlock(lockKey);
        }
    }

    public Page<Map<String, Object>> getUserApplications(Long userId, Pageable pageable) {
        Page<ProfileModificationApplication> page = repository.findByUserIdOrderByApplyTimeDesc(userId, pageable);
        return toViewPage(page);
    }

    @Transactional
    public void withdrawApplication(Long userId, Long appId) {
        ProfileModificationApplication app = repository.findById(appId)
                .orElseThrow(() -> new IllegalStateException("Application not found"));
        if (!app.getUserId().equals(userId)) {
            throw new IllegalStateException("Unauthorized");
        }
        if (!"PENDING".equals(app.getStatus())) {
            throw new IllegalStateException("Only pending applications can be withdrawn");
        }
        app.setStatus("WITHDRAWN");
        repository.save(app);
    }

    public Page<Map<String, Object>> searchApplications(String name, String phone, String status, LocalDateTime start, LocalDateTime end, Pageable pageable) {
        Page<ProfileModificationApplication> page = repository.searchApplications(blankToNull(name), blankToNull(phone), blankToNull(status), start, end, pageable);
        return toViewPage(page);
    }

    public List<Map<String, Object>> exportApplications(String name, String phone, String status, LocalDateTime start, LocalDateTime end) {
        return searchApplications(name, phone, status, start, end, Pageable.unpaged()).getContent();
    }

    @Transactional
    public void reviewApplication(Long appId, Long reviewerId, boolean approve, String rejectReason) {
        ProfileModificationApplication app = repository.findById(appId)
                .orElseThrow(() -> new IllegalStateException("Application not found"));
        if (!"PENDING".equals(app.getStatus())) {
            throw new IllegalStateException("Application is not pending");
        }

        app.setReviewTime(LocalDateTime.now());
        app.setReviewerId(reviewerId);
        app.setRejectReason("");

        if (approve) {
            app.setStatus("APPROVED");
            try {
                Map<String, String> changes = readStringMap(app.getAfterData());
                applyChangesToUser(app.getUserId(), changes);
                logSyncResult(app, "SUCCESS", 0, "审核通过并完成结果回写");
            } catch (Exception e) {
                logSyncResult(app, "FAILED", 1, "审核通过但结果回写失败：" + e.getMessage());
                throw new RuntimeException("Failed to apply changes", e);
            }
        } else {
            app.setStatus("REJECTED");
            app.setRejectReason(safeTrim(rejectReason));
            logSyncResult(app, "REJECTED", 0, "申请已驳回");
        }
        repository.save(app);
        reviewMessageService.enqueue(app);
        reviewMessageService.dispatchDueMessages();
    }

    private void applyChangesToUser(Long userId, Map<String, String> changes) {
        User user = userService.findById(userId);
        if (user == null) {
            throw new IllegalStateException("user not found");
        }
        UserDetails details = userService.findDetailsByUserId(userId).orElse(new UserDetails());
        Map<String, String> extraInfo = readStringMap(details.getExtraInfo());

        if (changes.containsKey("name")) user.setName(changes.get("name"));
        if (changes.containsKey("studentNo")) user.setUsername(changes.get("studentNo"));
        if (changes.containsKey("major")) user.setMajor(changes.get("major"));
        if (changes.containsKey("className")) user.setClassName(changes.get("className"));
        if (changes.containsKey("branch")) user.setBranch(changes.get("branch"));
        if (changes.containsKey("politic")) user.setPolitic(changes.get("politic"));

        if (changes.containsKey("gender")) details.setGender(changes.get("gender"));
        if (changes.containsKey("nation")) details.setNation(changes.get("nation"));
        if (changes.containsKey("partyPost")) details.setPartyPost(changes.get("partyPost"));
        if (changes.containsKey("joinPartyTime")) details.setJoinPartyTime(changes.get("joinPartyTime"));
        if (changes.containsKey("phone")) details.setPhone(changes.get("phone"));
        if (changes.containsKey("homeAddress")) details.setHomeAddress(changes.get("homeAddress"));
        if (changes.containsKey("partySecretary")) extraInfo.put("partySecretary", changes.get("partySecretary"));
        details.setExtraInfo(writeJson(extraInfo));

        userService.save(user);
        userService.submitProfileDetails(userId, details);
    }

    @Transactional
    public DataSyncLog reconcileApprovedApplications() {
        List<ProfileModificationApplication> approvedApplications = repository.findByStatusOrderByReviewTimeDesc("APPROVED");
        List<String> differences = new ArrayList<>();
        for (ProfileModificationApplication application : approvedApplications) {
            Map<String, String> expected = readStringMap(application.getAfterData());
            Map<String, String> actual = currentSnapshot(application.getUserId(), expected.keySet());
            for (Map.Entry<String, String> entry : expected.entrySet()) {
                String actualValue = safeValue(actual.get(entry.getKey()));
                String expectedValue = safeValue(entry.getValue());
                if (!expectedValue.equals(actualValue)) {
                    differences.add("申请" + application.getId() + " 字段[" + entry.getKey() + "] 期望=" + expectedValue + " 实际=" + actualValue);
                }
            }
        }
        DataSyncLog log = new DataSyncLog();
        log.setSyncTime(LocalDateTime.now());
        log.setSourceType("DAILY_RECONCILIATION");
        log.setStatus(differences.isEmpty() ? "SUCCESS" : "DIFF_FOUND");
        log.setDiscrepancyCount(differences.size());
        log.setReport(differences.isEmpty() ? "对账完成，无数据差异" : String.join("；", differences));
        return dataSyncLogRepository.save(log);
    }

    private Map<String, String> buildBeforeSnapshot(User user, UserDetails details, Map<String, String> changes) {
        Map<String, String> before = new LinkedHashMap<>();
        Map<String, String> extraInfo = readStringMap(details.getExtraInfo());
        for (String key : changes.keySet()) {
            before.put(key, currentValue(key, user, details, extraInfo));
        }
        return before;
    }

    private String currentValue(String key, User user, UserDetails details, Map<String, String> extraInfo) {
        switch (key) {
            case "name":
                return safeValue(user.getName());
            case "studentNo":
                return safeValue(user.getUsername());
            case "major":
                return safeValue(user.getMajor());
            case "className":
                return safeValue(user.getClassName());
            case "branch":
                return safeValue(user.getBranch());
            case "politic":
                return safeValue(user.getPolitic());
            case "gender":
                return safeValue(details.getGender());
            case "nation":
                return safeValue(details.getNation());
            case "phone":
                return safeValue(details.getPhone());
            case "homeAddress":
                return safeValue(details.getHomeAddress());
            case "joinPartyTime":
                return safeValue(details.getJoinPartyTime());
            case "partyPost":
                return safeValue(details.getPartyPost());
            case "partySecretary":
                return safeValue(extraInfo.get("partySecretary"));
            default:
                return safeValue(extraInfo.get(key));
        }
    }

    private Map<String, String> currentSnapshot(Long userId, java.util.Set<String> keys) {
        User user = userService.findById(userId);
        UserDetails details = userService.findDetailsByUserId(userId).orElse(new UserDetails());
        Map<String, String> extraInfo = readStringMap(details.getExtraInfo());
        Map<String, String> snapshot = new LinkedHashMap<>();
        if (user == null) {
            return snapshot;
        }
        for (String key : keys) {
            snapshot.put(key, currentValue(key, user, details, extraInfo));
        }
        return snapshot;
    }

    private Page<Map<String, Object>> toViewPage(Page<ProfileModificationApplication> page) {
        List<Map<String, Object>> views = page.getContent().stream().map(this::toView).toList();
        return new PageImpl<>(views, page.getPageable(), page.getTotalElements());
    }

    private Map<String, Object> toView(ProfileModificationApplication app) {
        User user = userService.findById(app.getUserId());
        UserDetails details = userDetailsRepository.findByUserId(app.getUserId()).orElse(null);
        Map<String, String> before = readStringMap(app.getBeforeData());
        Map<String, String> after = readStringMap(app.getAfterData());
        List<Map<String, Object>> attachments = readAttachmentList(app.getAttachments());
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", app.getId());
        view.put("userId", app.getUserId());
        view.put("userName", user != null ? safeValue(user.getName()) : "");
        view.put("username", user != null ? safeValue(user.getUsername()) : "");
        view.put("branch", user != null ? safeValue(user.getBranch()) : "");
        view.put("phone", details != null ? safeValue(details.getPhone()) : "");
        view.put("applyTime", app.getApplyTime());
        view.put("status", app.getStatus());
        view.put("reason", safeValue(app.getReason()));
        view.put("rejectReason", safeValue(app.getRejectReason()));
        view.put("beforeData", before);
        view.put("afterData", after);
        view.put("attachments", attachments);
        view.put("reviewTime", app.getReviewTime());
        view.put("reviewerId", app.getReviewerId());
        view.put("modifiedFields", new ArrayList<>(after.keySet()));
        return view;
    }

    private Map<String, String> sanitizeChanges(Map<String, String> changes) {
        Map<String, String> sanitized = new LinkedHashMap<>();
        if (changes == null) {
            return sanitized;
        }
        for (Map.Entry<String, String> entry : changes.entrySet()) {
            String key = safeTrim(entry.getKey());
            String value = safeTrim(entry.getValue());
            if (!key.isBlank() && !value.isBlank()) {
                sanitized.put(key, value);
            }
        }
        return sanitized;
    }

    private List<Map<String, Object>> normalizeAttachments(List<Map<String, Object>> attachments) {
        List<Map<String, Object>> normalized = new ArrayList<>();
        if (attachments == null) {
            return normalized;
        }
        for (Map<String, Object> item : attachments) {
            if (item == null) {
                continue;
            }
            String name = safeTrim(stringValue(item.get("name")));
            String url = safeTrim(stringValue(item.get("url")));
            if (name.isBlank() || url.isBlank()) {
                continue;
            }
            Map<String, Object> normalizedItem = new LinkedHashMap<>();
            normalizedItem.put("name", name);
            normalizedItem.put("url", url);
            normalizedItem.put("size", item.getOrDefault("size", 0));
            normalizedItem.put("type", stringValue(item.get("type")));
            normalized.add(normalizedItem);
        }
        return normalized;
    }

    private List<Map<String, Object>> readAttachmentList(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception ex) {
            return new ArrayList<>();
        }
    }

    private Map<String, String> readStringMap(String json) {
        if (json == null || json.isBlank()) {
            return new LinkedHashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception ex) {
            return new LinkedHashMap<>();
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            throw new IllegalStateException("JSON序列化失败", ex);
        }
    }

    private void logSyncResult(ProfileModificationApplication app, String status, int discrepancyCount, String report) {
        DataSyncLog log = new DataSyncLog();
        log.setSyncTime(LocalDateTime.now());
        log.setSourceType("REVIEW_SYNC");
        log.setApplicationId(app.getId());
        log.setUserId(app.getUserId());
        log.setStatus(status);
        log.setDiscrepancyCount(discrepancyCount);
        log.setReport(report);
        dataSyncLogRepository.save(log);
    }

    private String safeValue(String value) {
        return value == null ? "" : value;
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    private String blankToNull(String value) {
        String trimmed = safeTrim(value);
        return trimmed.isBlank() ? null : trimmed;
    }
}
