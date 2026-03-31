-- 智慧党建系统演示数据
-- 包含：管理员账号、测试用户、示例通知

SET NAMES utf8mb4;

-- 1. 初始化管理员账号 (密码: admin123)
-- 注意：实际密码应为BCrypt加密后的哈希值，此处仅为示例，假设后端会自动处理或已加密
-- $2a$10$X/hX... 是 "admin123" 的BCrypt Hash (示例)
INSERT INTO `users` (`id`, `username`, `name`, `password`, `role`, `branch`, `registered_at`, `profile_completed`) 
VALUES (1, 'admin', '系统管理员', '$2a$10$EblZqNptyYpXnMo/h.t6..u.j5G.T5/v.W7.D.a.b.c', 'ADMIN', '机关党支部', '2024-01-01 00:00:00', 1);

-- 2. 初始化测试学生用户 (密码: 123456)
INSERT INTO `users` (`id`, `username`, `name`, `password`, `role`, `branch`, `major`, `class_name`, `politic`, `registered_at`, `profile_completed`) 
VALUES (2, '2020001', '张三', '$2a$10$N.z.L.p.t.y... (hash for 123456)', 'USER', '计算机学生党支部', '计算机科学与技术', '计科2001', '预备党员', '2024-01-02 10:00:00', 1);

INSERT INTO `users` (`id`, `username`, `name`, `password`, `role`, `branch`, `major`, `class_name`, `politic`, `registered_at`, `profile_completed`) 
VALUES (3, '2020002', '李四', '$2a$10$N.z.L.p.t.y... (hash for 123456)', 'USER', '软件工程学生第一党支部', '软件工程', '软工2002', '入党积极分子', '2024-01-03 14:00:00', 1);

-- 3. 示例通知公告
INSERT INTO `notices` (`id`, `type`, `title`, `content`, `publish_scope`, `status`, `publish_time`, `publisher`, `attachments`) 
VALUES (1, 'recommend', '关于2024年第一季度入党积极分子推优的公示', '<p>经支部委员会研究，拟推荐以下同学...</p>', 'all', 'published', '2024-03-01 09:00:00', '管理员', '[]');

INSERT INTO `notices` (`id`, `type`, `activity`, `title`, `content`, `publish_scope`, `status`, `publish_time`, `publisher`, `attachments`) 
VALUES (2, 'activity', '“红色基因代代传”主题党日活动通知', '<p>请全体党员于周五下午2点在会议室集合...</p>', 'all', 'published', '2024-03-05 10:00:00', '管理员', '[]');

INSERT INTO `notices` (`id`, `type`, `news`, `title`, `content`, `publish_scope`, `status`, `publish_time`, `publisher`, `attachments`) 
VALUES (3, 'news', '我校举行庆祝建党103周年表彰大会', '<p>近日，我校隆重举行...</p>', 'all', 'published', '2024-07-01 09:00:00', '管理员', '[]');
