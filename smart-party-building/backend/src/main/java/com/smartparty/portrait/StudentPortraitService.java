package com.smartparty.portrait;

import com.alibaba.excel.EasyExcel;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartparty.user.User;
import com.smartparty.user.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class StudentPortraitService {
    private static final String GPA = "gpa";
    private static final String MATERIAL = "material";
    private static final String VOLUNTEER = "volunteer";
    private static final String ACTIVITY = "activity";
    private static final String REWARD = "rewardPunishment";
    private static final ZoneId BEIJING_ZONE = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final StudentPortraitRepository portraitRepository;
    private final StudentPortraitWeightRepository weightRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    private volatile Map<String, BigDecimal> weightCache = defaultWeights();

    public StudentPortraitService(StudentPortraitRepository portraitRepository,
                                  StudentPortraitWeightRepository weightRepository,
                                  UserRepository userRepository,
                                  ObjectMapper objectMapper) {
        this.portraitRepository = portraitRepository;
        this.weightRepository = weightRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void initializeWeights() {
        if (weightRepository.count() == 0) {
            saveDefaultWeight(GPA, "绩点", new BigDecimal("0.30"));
            saveDefaultWeight(MATERIAL, "入党材料评分", new BigDecimal("0.25"));
            saveDefaultWeight(VOLUNTEER, "志愿时长", new BigDecimal("0.20"));
            saveDefaultWeight(ACTIVITY, "党团活动评分", new BigDecimal("0.15"));
            saveDefaultWeight(REWARD, "奖惩情况", new BigDecimal("0.10"));
        }
        refreshWeightCache();
    }

    public synchronized boolean refreshWeightCache() {
        List<StudentPortraitWeight> weights = weightRepository.findAllByOrderByIdAsc();
        if (weights.isEmpty()) {
            weightCache = defaultWeights();
            return false;
        }
        Map<String, BigDecimal> latest = new LinkedHashMap<>();
        for (StudentPortraitWeight weight : weights) {
            if (Boolean.TRUE.equals(weight.getEnabled())) {
                latest.put(weight.getWeightCode(), normalizeWeight(weight.getWeightValue()));
            }
        }
        if (!latest.keySet().containsAll(requiredWeightCodes())) {
            latest = defaultWeights();
        } else {
            try {
                validateWeights(latest);
            } catch (IllegalStateException ex) {
                latest = defaultWeights();
            }
        }
        boolean changed = !latest.equals(weightCache);
        weightCache = latest;
        if (changed) {
            recalculateAllPortraits();
        }
        return changed;
    }

    public List<Map<String, Object>> getWeightSettings() {
        return weightRepository.findAllByOrderByIdAsc().stream().map(weight -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("code", weight.getWeightCode());
            item.put("name", weight.getWeightName());
            item.put("value", normalizeWeight(weight.getWeightValue()));
            item.put("enabled", weight.getEnabled());
            item.put("updatedAt", weight.getUpdatedAt());
            return item;
        }).toList();
    }

    public void updateWeights(List<Map<String, Object>> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalStateException("权重配置不能为空");
        }
        Map<String, BigDecimal> latest = new LinkedHashMap<>();
        for (Map<String, Object> item : items) {
            String code = trimToEmpty(String.valueOf(item.get("code")));
            BigDecimal value = new BigDecimal(String.valueOf(item.get("value")));
            if (!requiredWeightCodes().contains(code)) {
                throw new IllegalStateException("存在非法权重项：" + code);
            }
            latest.put(code, normalizeWeight(value));
        }
        validateWeights(latest);
        for (Map.Entry<String, BigDecimal> entry : latest.entrySet()) {
            StudentPortraitWeight weight = weightRepository.findByWeightCode(entry.getKey())
                    .orElseThrow(() -> new IllegalStateException("缺少权重项：" + entry.getKey()));
            weight.setWeightValue(entry.getValue());
            weight.setEnabled(true);
            weight.setUpdatedAt(now());
            weightRepository.save(weight);
        }
        refreshWeightCache();
    }

    public Map<String, Object> importExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalStateException("请上传 Excel 文件");
        }
        List<StudentPortraitImportRow> rows;
        try {
            rows = EasyExcel.read(file.getInputStream())
                    .head(StudentPortraitImportRow.class)
                    .sheet()
                    .doReadSync();
        } catch (IOException ex) {
            throw new IllegalStateException("Excel 读取失败");
        }
        if (rows == null || rows.isEmpty()) {
            throw new IllegalStateException("Excel 中没有可导入的数据");
        }
        int imported = 0;
        for (StudentPortraitImportRow row : rows) {
            if (isEmptyRow(row)) {
                continue;
            }
            upsertPortrait(row, file.getOriginalFilename());
            imported++;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("importedCount", imported);
        result.put("message", "学生画像数据导入完成");
        return result;
    }

    public Page<Map<String, Object>> pagePortraits(String keyword, Pageable pageable) {
        String normalizedKeyword = trimToEmpty(keyword).toLowerCase();
        List<StudentPortrait> portraits = portraitRepository.findAll().stream()
                .filter(item -> normalizedKeyword.isEmpty()
                        || trimToEmpty(item.getStudentNumber()).toLowerCase().contains(normalizedKeyword)
                        || trimToEmpty(item.getName()).toLowerCase().contains(normalizedKeyword))
                .sorted(latestPortraitComparator())
                .toList();
        Map<String, StudentPortrait> latestByStudent = new LinkedHashMap<>();
        for (StudentPortrait portrait : portraits) {
            latestByStudent.putIfAbsent(trimToEmpty(portrait.getStudentNumber()), portrait);
        }
        List<StudentPortrait> deduplicated = new ArrayList<>(latestByStudent.values());
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), deduplicated.size());
        List<Map<String, Object>> content = start >= deduplicated.size()
                ? List.of()
                : deduplicated.subList(start, end).stream().map(this::buildAdminItem).toList();
        return new PageImpl<>(content, pageable, deduplicated.size());
    }

    public Map<String, Object> getPortraitDetail(Long portraitId) {
        StudentPortrait portrait = portraitRepository.findById(portraitId)
                .orElseThrow(() -> new IllegalStateException("画像数据不存在"));
        return buildPortraitDetail(portrait, true);
    }

    public Map<String, Object> getCurrentUserPortrait(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalStateException("用户不存在");
        }
        StudentPortrait portrait = resolveLatestPortrait(user);
        return portrait == null ? null : buildPortraitDetail(portrait, false);
    }

    private void upsertPortrait(StudentPortraitImportRow row, String fileName) {
        validateRow(row);
        String studentNumber = trimToEmpty(row.getStudentNumber());
        String term = normalizeTerm(row.getTerm());
        StudentPortrait portrait = portraitRepository.findByStudentNumberAndTerm(studentNumber, term)
                .orElseGet(StudentPortrait::new);
        User user = userRepository.findByUsername(studentNumber).orElse(null);
        portrait.setUserId(user != null ? user.getId() : null);
        portrait.setStudentNumber(studentNumber);
        portrait.setName(trimToEmpty(row.getName()));
        portrait.setTerm(term);
        portrait.setGpa(scale(rawScore(row.getGpa())));
        portrait.setGpaPercent(scale(convertGpaToPercent(row.getGpa())));
        portrait.setVolunteerHours(scale(rawScore(row.getVolunteerHours())));
        portrait.setVolunteerScore(scale(convertVolunteerHoursToScore(row.getVolunteerHours())));
        portrait.setMaterialScore(scale(rawScore(row.getMaterialScore())));
        portrait.setActivityScore(scale(rawScore(row.getActivityScore())));
        portrait.setRewardPunishmentScore(scale(normalizeRewardScore(row.getRewardPunishmentScore())));
        portrait.setSourceFileName(trimToEmpty(fileName));
        if (portrait.getImportedAt() == null) {
            portrait.setImportedAt(now());
        }
        portrait.setUpdatedAt(now());
        fillCalculatedFields(portrait);
        portraitRepository.save(portrait);
    }

    private void fillCalculatedFields(StudentPortrait portrait) {
        BigDecimal compositeScore = portrait.getGpaPercent().multiply(weightOf(GPA))
                .add(portrait.getMaterialScore().multiply(weightOf(MATERIAL)))
                .add(portrait.getVolunteerScore().multiply(weightOf(VOLUNTEER)))
                .add(portrait.getActivityScore().multiply(weightOf(ACTIVITY)))
                .add(portrait.getRewardPunishmentScore().multiply(weightOf(REWARD)));
        portrait.setCompositeScore(scale(compositeScore));
        portrait.setAcademicTag(resolveAcademicTag(portrait.getGpaPercent()));
        portrait.setVolunteerTag(resolveVolunteerTag(portrait.getVolunteerHours()));
        portrait.setMaterialTag(resolveMaterialTag(portrait.getMaterialScore()));
        portrait.setComprehensiveTag(resolveComprehensiveTag(portrait.getCompositeScore()));
        portrait.setTagSnapshot(writeTags(List.of(
                portrait.getAcademicTag(),
                portrait.getVolunteerTag(),
                portrait.getMaterialTag(),
                portrait.getComprehensiveTag()
        )));
    }

    private void recalculateAllPortraits() {
        List<StudentPortrait> portraits = portraitRepository.findAll();
        for (StudentPortrait portrait : portraits) {
            fillCalculatedFields(portrait);
            portrait.setUpdatedAt(now());
        }
        portraitRepository.saveAll(portraits);
    }

    private Map<String, Object> buildAdminItem(StudentPortrait portrait) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", portrait.getId());
        item.put("studentNumber", portrait.getStudentNumber());
        item.put("name", portrait.getName());
        item.put("term", portrait.getTerm());
        item.put("compositeScore", portrait.getCompositeScore());
        item.put("comprehensiveTag", portrait.getComprehensiveTag());
        item.put("updatedAt", formatDateTime(portrait.getUpdatedAt()));
        item.put("sourceFileName", portrait.getSourceFileName());
        return item;
    }

    private Map<String, Object> buildPortraitDetail(StudentPortrait portrait, boolean includeWeight) {
        User user = portrait.getUserId() == null
                ? userRepository.findByUsername(portrait.getStudentNumber()).orElse(null)
                : userRepository.findById(portrait.getUserId()).orElse(null);
        List<StudentPortrait> history = portraitRepository.findByStudentNumberOrderByUpdatedAtAsc(portrait.getStudentNumber()).stream()
                .sorted(termComparator().thenComparing(StudentPortrait::getUpdatedAt))
                .toList();
        Map<String, Object> detail = new LinkedHashMap<>();
        Map<String, Object> basicInfo = new LinkedHashMap<>();
        basicInfo.put("studentNumber", portrait.getStudentNumber());
        basicInfo.put("name", portrait.getName());
        basicInfo.put("term", portrait.getTerm());
        basicInfo.put("branch", user != null ? trimToEmpty(user.getBranch()) : "");
        basicInfo.put("className", user != null ? trimToEmpty(user.getClassName()) : "");
        basicInfo.put("major", user != null ? trimToEmpty(user.getMajor()) : "");
        basicInfo.put("politic", user != null ? trimToEmpty(user.getPolitic()) : "");
        detail.put("basicInfo", basicInfo);
        detail.put("term", portrait.getTerm());
        detail.put("compositeScore", portrait.getCompositeScore());
        detail.put("comprehensiveTag", portrait.getComprehensiveTag());
        detail.put("tags", buildTagList(portrait));
        detail.put("radarIndicators", buildRadarIndicators(portrait));
        detail.put("scoreBreakdown", buildScoreBreakdown(portrait, includeWeight));
        detail.put("trendSeries", buildTrendSeries(history));
        if (includeWeight) {
            detail.put("weightSettings", getWeightSettings());
        }
        detail.put("updatedAt", formatDateTime(portrait.getUpdatedAt()));
        detail.put("sourceFileName", portrait.getSourceFileName());
        return detail;
    }

    private List<Map<String, Object>> buildTagList(StudentPortrait portrait) {
        List<Map<String, Object>> tags = new ArrayList<>();
        tags.add(tagItem("学业标签", portrait.getAcademicTag(), "#409EFF"));
        tags.add(tagItem("志愿标签", portrait.getVolunteerTag(), "#67C23A"));
        tags.add(tagItem("材料标签", portrait.getMaterialTag(), "#9B59B6"));
        tags.add(tagItem("综合标签", portrait.getComprehensiveTag(), "#E6A23C"));
        return tags;
    }

    private List<Map<String, Object>> buildRadarIndicators(StudentPortrait portrait) {
        return List.of(
                radarItem("学业水平", portrait.getGpaPercent()),
                radarItem("志愿服务", portrait.getVolunteerScore()),
                radarItem("材料质量", portrait.getMaterialScore()),
                radarItem("活动参与", portrait.getActivityScore()),
                radarItem("奖惩表现", portrait.getRewardPunishmentScore())
        );
    }

    private List<Map<String, Object>> buildScoreBreakdown(StudentPortrait portrait, boolean includeWeight) {
        return List.of(
                breakdownItem("绩点", portrait.getGpa(), portrait.getGpaPercent(), weightOf(GPA), portrait.getAcademicTag(), includeWeight),
                breakdownItem("志愿时长", portrait.getVolunteerHours(), portrait.getVolunteerScore(), weightOf(VOLUNTEER), portrait.getVolunteerTag(), includeWeight),
                breakdownItem("入党材料评分", portrait.getMaterialScore(), portrait.getMaterialScore(), weightOf(MATERIAL), portrait.getMaterialTag(), includeWeight),
                breakdownItem("党团活动评分", portrait.getActivityScore(), portrait.getActivityScore(), weightOf(ACTIVITY), "用于综合评估", includeWeight),
                breakdownItem("奖惩情况", portrait.getRewardPunishmentScore(), portrait.getRewardPunishmentScore(), weightOf(REWARD), "默认满分，可按导入值调整", includeWeight)
        );
    }

    private List<Map<String, Object>> buildTrendSeries(List<StudentPortrait> history) {
        return history.stream().map(item -> {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("term", item.getTerm());
            point.put("compositeScore", item.getCompositeScore());
            point.put("updatedAt", formatDateTime(item.getUpdatedAt()));
            return point;
        }).toList();
    }

    private Map<String, Object> tagItem(String category, String label, String color) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("category", category);
        item.put("label", label);
        item.put("color", color);
        return item;
    }

    private Map<String, Object> radarItem(String name, BigDecimal score) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", name);
        item.put("score", scale(score));
        return item;
    }

    private Map<String, Object> breakdownItem(String name, BigDecimal rawValue, BigDecimal score, BigDecimal weight, String description, boolean includeWeight) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", name);
        item.put("rawValue", scale(rawValue));
        item.put("score", scale(score));
        if (includeWeight) {
            item.put("weight", weight.multiply(new BigDecimal("100")).setScale(0, RoundingMode.HALF_UP));
        }
        item.put("description", description);
        return item;
    }

    private void validateRow(StudentPortraitImportRow row) {
        if (trimToEmpty(row.getStudentNumber()).isEmpty()) {
            throw new IllegalStateException("存在缺少学号的数据行");
        }
        if (trimToEmpty(row.getName()).isEmpty()) {
            throw new IllegalStateException("存在缺少姓名的数据行");
        }
        if (!isValidTerm(row.getTerm())) {
            throw new IllegalStateException("存在缺少学期或学期格式错误的数据行");
        }
        if (row.getGpa() == null || row.getVolunteerHours() == null || row.getMaterialScore() == null || row.getActivityScore() == null) {
            throw new IllegalStateException("导入字段不完整，请检查学期、绩点、志愿时长、入党材料评分、党团活动评分");
        }
    }

    private boolean isEmptyRow(StudentPortraitImportRow row) {
        return row == null || (trimToEmpty(row.getStudentNumber()).isEmpty()
                && trimToEmpty(row.getName()).isEmpty()
                && trimToEmpty(row.getTerm()).isEmpty()
                && row.getGpa() == null
                && row.getVolunteerHours() == null
                && row.getMaterialScore() == null
                && row.getActivityScore() == null
                && row.getRewardPunishmentScore() == null);
    }

    private StudentPortrait resolveLatestPortrait(User user) {
        List<StudentPortrait> portraits = portraitRepository.findByUserIdOrderByUpdatedAtDesc(user.getId());
        if (portraits.isEmpty()) {
            portraits = portraitRepository.findByStudentNumberOrderByUpdatedAtDesc(user.getUsername());
        }
        return portraits.stream().max(termComparator().thenComparing(StudentPortrait::getUpdatedAt)).orElse(null);
    }

    private Comparator<StudentPortrait> latestPortraitComparator() {
        return termComparator().reversed().thenComparing(StudentPortrait::getUpdatedAt, Comparator.reverseOrder());
    }

    private Comparator<StudentPortrait> termComparator() {
        return Comparator
                .comparingInt((StudentPortrait item) -> termPart(item.getTerm(), 0))
                .thenComparingInt(item -> termPart(item.getTerm(), 1))
                .thenComparingInt(item -> termPart(item.getTerm(), 2));
    }

    private int termPart(String term, int index) {
        String[] parts = normalizeTerm(term).split("-");
        if (parts.length <= index) {
            return 0;
        }
        try {
            return Integer.parseInt(parts[index]);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private boolean isValidTerm(String term) {
        return normalizeTerm(term).matches("\\d{4}-\\d{4}-\\d+");
    }

    private String normalizeTerm(String term) {
        return trimToEmpty(term);
    }

    private BigDecimal convertGpaToPercent(BigDecimal gpa) {
        BigDecimal value = rawScore(gpa);
        if (value.compareTo(new BigDecimal("4.30")) <= 0) {
            return value.multiply(new BigDecimal("100")).divide(new BigDecimal("4.30"), 2, RoundingMode.HALF_UP);
        }
        if (value.compareTo(new BigDecimal("5.00")) <= 0) {
            return value.multiply(new BigDecimal("100")).divide(new BigDecimal("5.00"), 2, RoundingMode.HALF_UP);
        }
        return clamp(value);
    }

    private BigDecimal convertVolunteerHoursToScore(BigDecimal volunteerHours) {
        return clamp(rawScore(volunteerHours));
    }

    private BigDecimal normalizeRewardScore(BigDecimal rewardPunishmentScore) {
        if (rewardPunishmentScore == null) {
            return new BigDecimal("100");
        }
        return clamp(rewardPunishmentScore);
    }

    private String resolveAcademicTag(BigDecimal gpaPercent) {
        BigDecimal score = scale(gpaPercent);
        if (score.compareTo(new BigDecimal("90")) >= 0) {
            return "优秀";
        }
        if (score.compareTo(new BigDecimal("75")) >= 0) {
            return "良好";
        }
        if (score.compareTo(new BigDecimal("60")) >= 0) {
            return "合格";
        }
        return "待提升";
    }

    private String resolveVolunteerTag(BigDecimal volunteerHours) {
        BigDecimal hours = scale(volunteerHours);
        if (hours.compareTo(new BigDecimal("80")) >= 0) {
            return "志愿积极";
        }
        if (hours.compareTo(new BigDecimal("40")) >= 0) {
            return "参与一般";
        }
        return "参与不足";
    }

    private String resolveMaterialTag(BigDecimal materialScore) {
        BigDecimal score = scale(materialScore);
        if (score.compareTo(new BigDecimal("90")) >= 0) {
            return "优秀";
        }
        if (score.compareTo(new BigDecimal("75")) >= 0) {
            return "规范";
        }
        if (score.compareTo(new BigDecimal("60")) >= 0) {
            return "合格";
        }
        return "需改进";
    }

    private String resolveComprehensiveTag(BigDecimal compositeScore) {
        BigDecimal score = scale(compositeScore);
        if (score.compareTo(new BigDecimal("90")) >= 0) {
            return "重点培养对象";
        }
        if (score.compareTo(new BigDecimal("80")) >= 0) {
            return "合格发展对象";
        }
        if (score.compareTo(new BigDecimal("70")) >= 0) {
            return "积极培养对象";
        }
        return "需重点关注";
    }

    private BigDecimal weightOf(String code) {
        return weightCache.getOrDefault(code, defaultWeights().get(code));
    }

    private void saveDefaultWeight(String code, String name, BigDecimal value) {
        StudentPortraitWeight weight = new StudentPortraitWeight();
        weight.setWeightCode(code);
        weight.setWeightName(name);
        weight.setWeightValue(value);
        weight.setEnabled(true);
        weight.setUpdatedAt(now());
        weightRepository.save(weight);
    }

    private void validateWeights(Map<String, BigDecimal> weights) {
        if (!weights.keySet().containsAll(requiredWeightCodes())) {
            throw new IllegalStateException("权重项不完整");
        }
        BigDecimal total = weights.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.compareTo(BigDecimal.ONE) != 0) {
            throw new IllegalStateException("权重总和必须等于 1");
        }
    }

    private Map<String, BigDecimal> defaultWeights() {
        Map<String, BigDecimal> defaults = new LinkedHashMap<>();
        defaults.put(GPA, new BigDecimal("0.30"));
        defaults.put(MATERIAL, new BigDecimal("0.25"));
        defaults.put(VOLUNTEER, new BigDecimal("0.20"));
        defaults.put(ACTIVITY, new BigDecimal("0.15"));
        defaults.put(REWARD, new BigDecimal("0.10"));
        return defaults;
    }

    private Set<String> requiredWeightCodes() {
        return Set.of(GPA, MATERIAL, VOLUNTEER, ACTIVITY, REWARD);
    }

    private String writeTags(Collection<String> tags) {
        try {
            return objectMapper.writeValueAsString(tags);
        } catch (Exception ex) {
            return "[]";
        }
    }

    private BigDecimal normalizeWeight(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value.setScale(4, RoundingMode.HALF_UP);
    }

    private BigDecimal rawScore(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal clamp(BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        if (value.compareTo(new BigDecimal("100")) > 0) {
            return new BigDecimal("100");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal scale(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : value.setScale(2, RoundingMode.HALF_UP);
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private LocalDateTime now() {
        return LocalDateTime.now(BEIJING_ZONE);
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? null : value.format(DATE_TIME_FORMATTER);
    }
}
