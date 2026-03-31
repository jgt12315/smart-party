package com.smartparty.growth;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GrowthRecordService {
    private final GrowthRecordRepository repository;

    public GrowthRecordService(GrowthRecordRepository repository) {
        this.repository = repository;
    }

    public List<GrowthRecord> getGrowthHistory(Long userId) {
        return repository.findByUserIdOrderByYearAsc(userId);
    }

    public Optional<GrowthRecord> getYearlyRecord(Long userId, Integer year) {
        return repository.findByUserIdAndYear(userId, year);
    }

    public GrowthRecord saveRecord(GrowthRecord record) {
        return repository.save(record);
    }

    public void deleteRecord(Long id) {
        repository.deleteById(id);
    }

    /**
     * Update ideological score based on material approval.
     * Logic: 
     * - Base score starts at 70 (or current score)
     * - Each approved material adds points (e.g. 5)
     * - AI usage penalty: 
     *   - AI Rate > 50%: -10 points (Severe penalty)
     *   - AI Rate > 20%: -5 points (Moderate penalty)
     *   - AI Rate <= 20%: No penalty
     */
    public void updateIdeologicalScore(Long userId, Double aiRate) {
        int year = java.time.Year.now().getValue();
        GrowthRecord record = repository.findByUserIdAndYear(userId, year)
                .orElse(new GrowthRecord(userId, year, 70, 70, 70, 70, 70));
        
        int currentScore = record.getIdeologicalScore();
        int bonus = 5;
        int penalty = 0;
        
        if (aiRate != null) {
            if (aiRate > 50.0) penalty = 10;
            else if (aiRate > 20.0) penalty = 5;
        }
        
        int newScore = Math.min(100, Math.max(0, currentScore + bonus - penalty));
        record.setIdeologicalScore(newScore);
        
        // Append note to summary if penalty applied
        if (penalty > 0) {
            String note = " (材料AI率" + aiRate + "%扣除" + penalty + "分)";
            String summary = record.getSummary();
            if (summary == null) summary = "";
            if (!summary.contains(note)) { // Avoid duplicate notes
                record.setSummary(summary + note);
            }
        }
        
        repository.save(record);
    }
}
