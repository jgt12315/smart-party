CREATE TABLE IF NOT EXISTS `profile_modification_applications` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `apply_time` DATETIME NOT NULL,
    `status` VARCHAR(20) NOT NULL COMMENT 'PENDING, APPROVED, REJECTED, WITHDRAWN',
    `reject_reason` TEXT,
    `reason` TEXT,
    `before_data` JSON,
    `after_data` JSON,
    `attachments` TEXT,
    `review_time` DATETIME,
    `reviewer_id` BIGINT,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_apply_time` (`apply_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 扩展用户字段
ALTER TABLE `user_details`
ADD COLUMN `party_post` VARCHAR(255) COMMENT '党支部职务/书记等',
ADD COLUMN `join_party_time` VARCHAR(255) COMMENT '申请入党时间',
ADD COLUMN `extra_info` JSON COMMENT '其他阶段信息等扩展字段';

-- 记录定时对账日志表
CREATE TABLE IF NOT EXISTS `data_sync_logs` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `sync_time` DATETIME NOT NULL,
    `source_type` VARCHAR(40),
    `application_id` BIGINT,
    `user_id` BIGINT,
    `status` VARCHAR(20) NOT NULL,
    `discrepancy_count` INT NOT NULL,
    `report` TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `profile_review_messages` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `application_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `payload` TEXT NOT NULL,
    `status` VARCHAR(20) NOT NULL,
    `retry_count` INT NOT NULL DEFAULT 0,
    `next_retry_time` DATETIME NOT NULL,
    `sent_time` DATETIME,
    `last_error` TEXT,
    `create_time` DATETIME NOT NULL,
    INDEX `idx_review_message_status_time` (`status`, `next_retry_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `distributed_locks` (
    `lock_key` VARCHAR(120) PRIMARY KEY,
    `owner_token` VARCHAR(64) NOT NULL,
    `expire_time` DATETIME NOT NULL,
    INDEX `idx_lock_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
