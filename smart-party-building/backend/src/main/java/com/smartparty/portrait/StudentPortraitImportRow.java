package com.smartparty.portrait;

import com.alibaba.excel.annotation.ExcelProperty;

import java.math.BigDecimal;

public class StudentPortraitImportRow {
    @ExcelProperty("学号")
    private String studentNumber;

    @ExcelProperty("姓名")
    private String name;

    @ExcelProperty("学期")
    private String term;

    @ExcelProperty("绩点")
    private BigDecimal gpa;

    @ExcelProperty("志愿时长")
    private BigDecimal volunteerHours;

    @ExcelProperty("入党材料评分")
    private BigDecimal materialScore;

    @ExcelProperty("党团活动评分")
    private BigDecimal activityScore;

    @ExcelProperty("奖惩情况")
    private BigDecimal rewardPunishmentScore;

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

    public BigDecimal getVolunteerHours() {
        return volunteerHours;
    }

    public void setVolunteerHours(BigDecimal volunteerHours) {
        this.volunteerHours = volunteerHours;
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
}
