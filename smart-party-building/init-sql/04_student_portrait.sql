USE party_db;

CREATE TABLE IF NOT EXISTS `student_portraits` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NULL,
    `student_number` VARCHAR(32) NOT NULL,
    `name` VARCHAR(50) NOT NULL,
    `term` VARCHAR(20) NOT NULL,
    `gpa` DECIMAL(8,2) NOT NULL,
    `gpa_percent` DECIMAL(8,2) NOT NULL,
    `volunteer_hours` DECIMAL(8,2) NOT NULL,
    `volunteer_score` DECIMAL(8,2) NOT NULL,
    `material_score` DECIMAL(8,2) NOT NULL,
    `activity_score` DECIMAL(8,2) NOT NULL,
    `reward_punishment_score` DECIMAL(8,2) NOT NULL DEFAULT 100.00,
    `composite_score` DECIMAL(8,2) NOT NULL,
    `academic_tag` VARCHAR(30) NOT NULL,
    `volunteer_tag` VARCHAR(30) NOT NULL,
    `material_tag` VARCHAR(30) NOT NULL,
    `comprehensive_tag` VARCHAR(30) NOT NULL,
    `tag_snapshot` TEXT,
    `source_file_name` VARCHAR(120),
    `imported_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    UNIQUE KEY `uk_student_portraits_student_term` (`student_number`, `term`),
    INDEX `idx_student_portraits_user_id` (`user_id`),
    INDEX `idx_student_portraits_student_number` (`student_number`),
    INDEX `idx_student_portraits_term` (`term`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `student_portrait_weights` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `weight_code` VARCHAR(40) NOT NULL UNIQUE,
    `weight_name` VARCHAR(50) NOT NULL,
    `weight_value` DECIMAL(8,4) NOT NULL,
    `enabled` TINYINT(1) NOT NULL DEFAULT 1,
    `updated_at` DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `student_portrait_weights` (`weight_code`, `weight_name`, `weight_value`, `enabled`, `updated_at`)
SELECT 'gpa', '绩点', 0.3000, 1, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `student_portrait_weights` WHERE `weight_code` = 'gpa');

INSERT INTO `student_portrait_weights` (`weight_code`, `weight_name`, `weight_value`, `enabled`, `updated_at`)
SELECT 'material', '入党材料评分', 0.2500, 1, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `student_portrait_weights` WHERE `weight_code` = 'material');

INSERT INTO `student_portrait_weights` (`weight_code`, `weight_name`, `weight_value`, `enabled`, `updated_at`)
SELECT 'volunteer', '志愿时长', 0.2000, 1, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `student_portrait_weights` WHERE `weight_code` = 'volunteer');

INSERT INTO `student_portrait_weights` (`weight_code`, `weight_name`, `weight_value`, `enabled`, `updated_at`)
SELECT 'activity', '党团活动评分', 0.1500, 1, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `student_portrait_weights` WHERE `weight_code` = 'activity');

INSERT INTO `student_portrait_weights` (`weight_code`, `weight_name`, `weight_value`, `enabled`, `updated_at`)
SELECT 'rewardPunishment', '奖惩情况', 0.1000, 1, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `student_portrait_weights` WHERE `weight_code` = 'rewardPunishment');
