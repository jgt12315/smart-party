package com.smartparty.user;

import com.smartparty.notice.Notice;
import com.smartparty.notice.NoticeRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ReviewEventListener {

    private final NoticeRepository noticeRepository;

    public ReviewEventListener(NoticeRepository noticeRepository) {
        this.noticeRepository = noticeRepository;
    }

    @EventListener
    public void handleReviewCompletedEvent(ReviewCompletedEvent event) {
        ProfileModificationApplication app = event.getApplication();
        
        // 模拟通过消息队列发送通知给用户
        Notice notice = new Notice();
        notice.setType("system");
        notice.setTitle("个人信息修改申请审核结果");
        
        String result = "APPROVED".equals(app.getStatus()) ? "已通过" : "已驳回";
        String reason = "REJECTED".equals(app.getStatus()) ? (" 驳回原因: " + app.getRejectReason()) : "";
        
        notice.setContent("您在 " + app.getApplyTime() + " 提交的个人信息修改申请" + result + "。" + reason);
        notice.setPublishScope("specific");
        notice.setSelectedBranches("[\"" + app.getUserId() + "\"]"); // Use userId to target user
        notice.setStatus("published");
        notice.setPublishTime(LocalDateTime.now());
        notice.setCreateTime(LocalDateTime.now());
        notice.setPublisher("System");

        noticeRepository.save(notice);
    }
}
