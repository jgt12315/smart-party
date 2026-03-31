package com.smartparty.growth;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "growth_records")
public class GrowthRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Integer year;

    // 五大维度分值
    private Integer ideologicalScore; // 思想理论
    private Integer academicScore;    // 学业成绩
    private Integer practiceScore;    // 实践服务
    private Integer modelScore;       // 先锋模范
    private Integer massBaseScore;    // 群众基础

    @Column(length = 500)
    private String tags; // 逗号分隔的标签

    @Column(columnDefinition = "TEXT")
    private String summary; // 年度总结

    private LocalDateTime createdAt;

    public GrowthRecord() {}

    public GrowthRecord(Long userId, Integer year, Integer ideologicalScore, Integer academicScore, 
                        Integer practiceScore, Integer modelScore, Integer massBaseScore) {
        this.userId = userId;
        this.year = year;
        this.ideologicalScore = ideologicalScore;
        this.academicScore = academicScore;
        this.practiceScore = practiceScore;
        this.modelScore = modelScore;
        this.massBaseScore = massBaseScore;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public Integer getIdeologicalScore() { return ideologicalScore; }
    public void setIdeologicalScore(Integer ideologicalScore) { this.ideologicalScore = ideologicalScore; }
    public Integer getAcademicScore() { return academicScore; }
    public void setAcademicScore(Integer academicScore) { this.academicScore = academicScore; }
    public Integer getPracticeScore() { return practiceScore; }
    public void setPracticeScore(Integer practiceScore) { this.practiceScore = practiceScore; }
    public Integer getModelScore() { return modelScore; }
    public void setModelScore(Integer modelScore) { this.modelScore = modelScore; }
    public Integer getMassBaseScore() { return massBaseScore; }
    public void setMassBaseScore(Integer massBaseScore) { this.massBaseScore = massBaseScore; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
