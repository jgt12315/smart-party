package com.smartparty.material;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "materials")
public class Material {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId;
    private String username;
    private String type;
    private String url;
    private String status;
    private Integer score;
    private String comment;
    private Timestamp createdAt;
    
    // AI Detection Fields
    @Column(name = "ai_rate", columnDefinition = "DOUBLE DEFAULT 0.0")
    private Double aiRate;
    
    @Column(name = "ai_check_status", length = 20)
    private String aiCheckStatus; // PENDING, CHECKING, DONE, FAILED

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    public Double getAiRate() { return aiRate; }
    public void setAiRate(Double aiRate) { this.aiRate = aiRate; }
    public String getAiCheckStatus() { return aiCheckStatus; }
    public void setAiCheckStatus(String aiCheckStatus) { this.aiCheckStatus = aiCheckStatus; }
}
