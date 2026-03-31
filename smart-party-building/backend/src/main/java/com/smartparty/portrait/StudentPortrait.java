package com.smartparty.portrait;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_portraits", indexes = {
        @Index(name = "idx_student_portraits_student_number", columnList = "student_number"),
        @Index(name = "idx_student_portraits_user_id", columnList = "user_id"),
        @Index(name = "idx_student_portraits_term", columnList = "term")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_portraits_student_term", columnNames = {"student_number", "term"})
})
public class StudentPortrait {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "student_number", nullable = false, length = 32)
    private String studentNumber;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 20)
    private String term;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal gpa;

    @Column(name = "gpa_percent", nullable = false, precision = 8, scale = 2)
    private BigDecimal gpaPercent;

    @Column(name = "volunteer_hours", nullable = false, precision = 8, scale = 2)
    private BigDecimal volunteerHours;

    @Column(name = "volunteer_score", nullable = false, precision = 8, scale = 2)
    private BigDecimal volunteerScore;

    @Column(name = "material_score", nullable = false, precision = 8, scale = 2)
    private BigDecimal materialScore;

    @Column(name = "activity_score", nullable = false, precision = 8, scale = 2)
    private BigDecimal activityScore;

    @Column(name = "reward_punishment_score", nullable = false, precision = 8, scale = 2)
    private BigDecimal rewardPunishmentScore;

    @Column(name = "composite_score", nullable = false, precision = 8, scale = 2)
    private BigDecimal compositeScore;

    @Column(name = "academic_tag", nullable = false, length = 30)
    private String academicTag;

    @Column(name = "volunteer_tag", nullable = false, length = 30)
    private String volunteerTag;

    @Column(name = "material_tag", nullable = false, length = 30)
    private String materialTag;

    @Column(name = "comprehensive_tag", nullable = false, length = 30)
    private String comprehensiveTag;

    @Column(name = "tag_snapshot", columnDefinition = "TEXT")
    private String tagSnapshot;

    @Column(name = "source_file_name", length = 120)
    private String sourceFileName;

    @Column(name = "imported_at", nullable = false)
    private LocalDateTime importedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTerm() {
        return term;
    }

    public void setTerm(String term) {
        this.term = term;
    }

    public BigDecimal getGpa() {
        return gpa;
    }

    public void setGpa(BigDecimal gpa) {
        this.gpa = gpa;
    }

    public BigDecimal getGpaPercent() {
        return gpaPercent;
    }

    public void setGpaPercent(BigDecimal gpaPercent) {
        this.gpaPercent = gpaPercent;
    }

    public BigDecimal getVolunteerHours() {
        return volunteerHours;
    }

    public void setVolunteerHours(BigDecimal volunteerHours) {
        this.volunteerHours = volunteerHours;
    }

    public BigDecimal getVolunteerScore() {
        return volunteerScore;
    }

    public void setVolunteerScore(BigDecimal volunteerScore) {
        this.volunteerScore = volunteerScore;
    }

    public BigDecimal getMaterialScore() {
        return materialScore;
    }

    public void setMaterialScore(BigDecimal materialScore) {
        this.materialScore = materialScore;
    }

    public BigDecimal getActivityScore() {
        return activityScore;
    }

    public void setActivityScore(BigDecimal activityScore) {
        this.activityScore = activityScore;
    }

    public BigDecimal getRewardPunishmentScore() {
        return rewardPunishmentScore;
    }

    public void setRewardPunishmentScore(BigDecimal rewardPunishmentScore) {
        this.rewardPunishmentScore = rewardPunishmentScore;
    }

    public BigDecimal getCompositeScore() {
        return compositeScore;
    }

    public void setCompositeScore(BigDecimal compositeScore) {
        this.compositeScore = compositeScore;
    }

    public String getAcademicTag() {
        return academicTag;
    }

    public void setAcademicTag(String academicTag) {
        this.academicTag = academicTag;
    }

    public String getVolunteerTag() {
        return volunteerTag;
    }

    public void setVolunteerTag(String volunteerTag) {
        this.volunteerTag = volunteerTag;
    }

    public String getMaterialTag() {
        return materialTag;
    }

    public void setMaterialTag(String materialTag) {
        this.materialTag = materialTag;
    }

    public String getComprehensiveTag() {
        return comprehensiveTag;
    }

    public void setComprehensiveTag(String comprehensiveTag) {
        this.comprehensiveTag = comprehensiveTag;
    }

    public String getTagSnapshot() {
        return tagSnapshot;
    }

    public void setTagSnapshot(String tagSnapshot) {
        this.tagSnapshot = tagSnapshot;
    }

    public String getSourceFileName() {
        return sourceFileName;
    }

    public void setSourceFileName(String sourceFileName) {
        this.sourceFileName = sourceFileName;
    }

    public LocalDateTime getImportedAt() {
        return importedAt;
    }

    public void setImportedAt(LocalDateTime importedAt) {
        this.importedAt = importedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
