package com.smartparty.growth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/growth")
public class GrowthController {
    private final GrowthRecordService service;

    public GrowthController(GrowthRecordService service) {
        this.service = service;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<GrowthRecord>> getGrowthHistory(@PathVariable("userId") Long userId) {
        List<GrowthRecord> records = service.getGrowthHistory(userId);
        
        // Auto-generate mock data if missing (Compensation logic)
        if (records.isEmpty()) {
            generateMockDataInternal(userId);
            records = service.getGrowthHistory(userId);
        }
        
        return ResponseEntity.ok(records);
    }

    @GetMapping("/user/{userId}/{year}")
    public ResponseEntity<GrowthRecord> getYearlyRecord(@PathVariable("userId") Long userId, @PathVariable("year") Integer year) {
        return service.getYearlyRecord(userId, year)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 为演示生成模拟成长数据
     */
    @PostMapping("/mock/{userId}")
    public ResponseEntity<?> generateMockData(@PathVariable("userId") Long userId) {
        generateMockDataInternal(userId);
        return ResponseEntity.ok(Map.of("message", "Mock data generated for user " + userId));
    }

    private void generateMockDataInternal(Long userId) {
        int currentYear = java.time.Year.now().getValue();
        Random random = new Random();
        String[] possibleTags = {"学习标兵", "志愿达人", "思想积极", "乐于助人", "组织能力强", "优秀党员", "学术创新"};
        
        for (int i = 2; i >= 0; i--) {
            int year = currentYear - i;
            if (service.getYearlyRecord(userId, year).isEmpty()) {
                GrowthRecord record = new GrowthRecord(
                    userId, 
                    year,
                    70 + random.nextInt(25),
                    70 + random.nextInt(25),
                    70 + random.nextInt(25),
                    70 + random.nextInt(25),
                    70 + random.nextInt(25)
                );
                
                // 随机选3个标签
                StringBuilder tags = new StringBuilder();
                for(int j=0; j<3; j++) {
                    tags.append(possibleTags[random.nextInt(possibleTags.length)]).append(",");
                }
                record.setTags(tags.toString());
                record.setSummary("在" + year + "年度中，该同学在各方面均取得了显著进步，特别是在思想政治和学术研究方面表现突出。");
                service.saveRecord(record);
            }
        }
    }
}
