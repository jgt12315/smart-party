package com.smartparty.notice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.time.LocalDateTime;

@Service
public class NoticeService {
    @Autowired
    private NoticeRepository noticeRepository;

    public List<Notice> getAllNotices() {
        return noticeRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createTime"));
    }

    public List<Notice> getPublishedNotices() {
        return noticeRepository.findByStatus("published");
    }

    public Notice saveNotice(Notice notice) {
        if (notice.getCreateTime() == null) {
            notice.setCreateTime(LocalDateTime.now());
        }
        return noticeRepository.save(notice);
    }

    public void deleteNotice(Long id) {
        noticeRepository.deleteById(id);
    }
    
    public Notice getNotice(Long id) {
        return noticeRepository.findById(id).orElse(null);
    }
}
