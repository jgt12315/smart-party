package com.smartparty.user;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartparty.notice.Notice;
import com.smartparty.notice.NoticeRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ProfileReviewMessageService {
    private final ProfileReviewMessageRepository repository;
    private final NoticeRepository noticeRepository;
    private final ObjectMapper objectMapper;

    public ProfileReviewMessageService(ProfileReviewMessageRepository repository,
                                       NoticeRepository noticeRepository,
                                       ObjectMapper objectMapper) {
        this.repository = repository;
        this.noticeRepository = noticeRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void enqueue(ProfileModificationApplication app) {
        ProfileReviewMessage message = new ProfileReviewMessage();
        message.setApplicationId(app.getId());
        message.setUserId(app.getUserId());
        message.setPayload(buildPayload(app));
        message.setStatus("PENDING");
        message.setRetryCount(0);
        message.setNextRetryTime(LocalDateTime.now());
        message.setCreateTime(LocalDateTime.now());
        repository.save(message);
    }

    @Transactional
    public void dispatchDueMessages() {
        List<ProfileReviewMessage> messages = repository
                .findTop20ByStatusInAndNextRetryTimeLessThanEqualOrderByCreateTimeAsc(List.of("PENDING", "FAILED"), LocalDateTime.now());
        for (ProfileReviewMessage message : messages) {
            try {
                send(message);
            } catch (Exception ex) {
                message.setStatus("FAILED");
                message.setRetryCount(message.getRetryCount() + 1);
                message.setLastError(ex.getMessage());
                message.setNextRetryTime(LocalDateTime.now().plusMinutes(Math.min(message.getRetryCount() + 1, 10)));
                repository.save(message);
            }
        }
    }

    @Scheduled(fixedDelay = 60000)
    public void scheduledDispatch() {
        dispatchDueMessages();
    }

    private void send(ProfileReviewMessage message) throws Exception {
        Map<String, Object> payload = objectMapper.readValue(message.getPayload(), new TypeReference<>() {});
        Notice notice = new Notice();
        notice.setType("system");
        notice.setTitle("个人信息修改申请审核结果");
        notice.setContent(String.valueOf(payload.get("content")));
        notice.setPublishScope("user");
        notice.setSelectedBranches(objectMapper.writeValueAsString(List.of(String.valueOf(message.getUserId()))));
        notice.setStatus("published");
        notice.setPublishTime(LocalDateTime.now());
        notice.setCreateTime(LocalDateTime.now());
        notice.setPublisher("System");
        noticeRepository.save(notice);
        message.setStatus("SENT");
        message.setSentTime(LocalDateTime.now());
        message.setLastError(null);
        repository.save(message);
    }

    private String buildPayload(ProfileModificationApplication app) {
        String result = "APPROVED".equals(app.getStatus()) ? "已通过" : "已驳回";
        String reason = "REJECTED".equals(app.getStatus()) && app.getRejectReason() != null && !app.getRejectReason().isBlank()
                ? " 驳回原因：" + app.getRejectReason()
                : "";
        Map<String, Object> payload = Map.of(
                "applicationId", app.getId(),
                "userId", app.getUserId(),
                "content", "您在 " + app.getApplyTime() + " 提交的个人信息修改申请" + result + "。" + reason
        );
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception ex) {
            throw new IllegalStateException("消息构建失败", ex);
        }
    }
}
