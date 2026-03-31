package com.smartparty.notice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 通知公告控制器
 * 处理通知的发布、查询、更新和删除
 */
@RestController
@RequestMapping("/api")
public class NoticeController {
    @Autowired
    private NoticeService noticeService;

    @GetMapping("/notices")
    public ResponseEntity<List<Notice>> getPublicNotices() {
        return ResponseEntity.ok(noticeService.getPublishedNotices());
    }

    /**
     * 获取所有通知列表（管理端）
     * 包含草稿、已发布、已过期等所有状态
     */
    @GetMapping("/admin/notices")
    public ResponseEntity<List<Notice>> getAllNotices() {
        return ResponseEntity.ok(noticeService.getAllNotices());
    }

    /**
     * 创建新通知
     */
    @PostMapping("/admin/notices")
    public ResponseEntity<Notice> createNotice(@RequestBody Notice notice) {
        return ResponseEntity.ok(noticeService.saveNotice(notice));
    }
    
    /**
     * 更新通知
     */
    @PutMapping("/admin/notices/{id}")
    public ResponseEntity<Notice> updateNotice(@PathVariable Long id, @RequestBody Notice notice) {
        notice.setId(id);
        return ResponseEntity.ok(noticeService.saveNotice(notice));
    }

    /**
     * 删除通知
     */
    @DeleteMapping("/admin/notices/{id}")
    public ResponseEntity<?> deleteNotice(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return ResponseEntity.ok().build();
    }
}
