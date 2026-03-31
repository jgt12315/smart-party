-- 智慧党建系统数据库建表脚本
-- 对应实体类：User, Notice, Material

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 用户表 (users)
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(255) NOT NULL COMMENT '用户名/学号',
  `name` varchar(255) DEFAULT NULL COMMENT '真实姓名',
  `password` varchar(255) DEFAULT NULL COMMENT '加密密码',
  `role` varchar(50) DEFAULT NULL COMMENT '角色：USER/ADMIN',
  `branch` varchar(255) DEFAULT NULL COMMENT '所属党支部',
  `student_number_hash` varchar(255) DEFAULT NULL COMMENT '学号哈希',
  `class_name` varchar(255) DEFAULT NULL COMMENT '班级',
  `major` varchar(255) DEFAULT NULL COMMENT '专业',
  `politic` varchar(50) DEFAULT NULL COMMENT '政治面貌',
  `profile_completed` bit(1) DEFAULT b'0' COMMENT '资料是否完善',
  `deactivated` bit(1) DEFAULT b'0' COMMENT '是否注销',
  `deactivated_at` varchar(50) DEFAULT NULL COMMENT '注销时间',
  `registered_at` varchar(50) DEFAULT NULL COMMENT '注册时间',
  `last_login_at` varchar(50) DEFAULT NULL COMMENT '最后登录时间',
  `contact` varchar(255) DEFAULT NULL COMMENT '联系方式',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_student_number` (`student_number_hash`),
  KEY `idx_users_branch` (`branch`),
  KEY `idx_users_politic` (`politic`),
  KEY `idx_users_major` (`major`),
  KEY `idx_users_class` (`class_name`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- ----------------------------
-- 2. 通知公告表 (notices)
-- ----------------------------
DROP TABLE IF EXISTS `notices`;
CREATE TABLE `notices` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` varchar(50) DEFAULT NULL COMMENT '类型：recommend/activity/news/policy/other',
  `title` varchar(255) DEFAULT NULL COMMENT '标题',
  `content` text COMMENT '内容(HTML)',
  `publish_scope` varchar(20) DEFAULT NULL COMMENT '范围：all/specific',
  `selected_branches` text COMMENT '指定支部(JSON)',
  `status` varchar(20) DEFAULT NULL COMMENT '状态：published/draft/scheduled/expired/archived',
  `publish_time` datetime(6) DEFAULT NULL COMMENT '发布时间',
  `expire_time` datetime(6) DEFAULT NULL COMMENT '过期时间',
  `schedule_time` datetime(6) DEFAULT NULL COMMENT '计划发布时间',
  `create_time` datetime(6) DEFAULT NULL COMMENT '创建时间',
  `publisher` varchar(255) DEFAULT NULL COMMENT '发布者',
  `attachments` text COMMENT '附件列表(JSON)',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='通知公告表';

-- ----------------------------
-- 3. 学习资料表 (materials)
-- ----------------------------
DROP TABLE IF EXISTS `materials`;
CREATE TABLE `materials` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL COMMENT '上传用户ID',
  `username` varchar(255) DEFAULT NULL COMMENT '上传用户名',
  `type` varchar(50) DEFAULT NULL COMMENT '资料类型',
  `url` varchar(500) DEFAULT NULL COMMENT '文件链接',
  `status` varchar(20) DEFAULT NULL COMMENT '状态',
  `score` int(11) DEFAULT NULL COMMENT '评分',
  `comment` varchar(500) DEFAULT NULL COMMENT '评语',
  `created_at` datetime(6) DEFAULT NULL COMMENT '上传时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='学习资料表';

SET FOREIGN_KEY_CHECKS = 1;
