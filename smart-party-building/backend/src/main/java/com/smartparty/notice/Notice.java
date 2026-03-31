package com.smartparty.notice;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notices")
public class Notice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    private String publishScope; // "all" or "specific"
    
    @Column(columnDefinition = "TEXT")
    private String selectedBranches; // JSON or comma-separated
    
    private String status; // "published", "draft", "scheduled", "expired", "archived"
    
    private LocalDateTime publishTime;
    private LocalDateTime expireTime;
    private LocalDateTime scheduleTime;
    private LocalDateTime createTime;
    
    private String publisher;
    
    @Column(columnDefinition = "TEXT")
    private String attachments; // JSON string for attachments info

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public String getPublishScope() { return publishScope; }
    public void setPublishScope(String publishScope) { this.publishScope = publishScope; }
    
    public String getSelectedBranches() { return selectedBranches; }
    public void setSelectedBranches(String selectedBranches) { this.selectedBranches = selectedBranches; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getPublishTime() { return publishTime; }
    public void setPublishTime(LocalDateTime publishTime) { this.publishTime = publishTime; }
    
    public LocalDateTime getExpireTime() { return expireTime; }
    public void setExpireTime(LocalDateTime expireTime) { this.expireTime = expireTime; }
    
    public LocalDateTime getScheduleTime() { return scheduleTime; }
    public void setScheduleTime(LocalDateTime scheduleTime) { this.scheduleTime = scheduleTime; }
    
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    
    public String getAttachments() { return attachments; }
    public void setAttachments(String attachments) { this.attachments = attachments; }
}
