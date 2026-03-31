package com.smartparty.portrait;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class StudentPortraitWeightRefreshTask {
    private final StudentPortraitService studentPortraitService;

    public StudentPortraitWeightRefreshTask(StudentPortraitService studentPortraitService) {
        this.studentPortraitService = studentPortraitService;
    }

    @Scheduled(fixedDelay = 30000)
    public void refreshWeights() {
        studentPortraitService.refreshWeightCache();
    }
}
