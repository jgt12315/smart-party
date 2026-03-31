-- 插入带年级的测试用户 (包含 deactivated, profile_completed 默认值)
INSERT INTO users (username, password, role, name, grade, major, class_name, deactivated, profile_completed) VALUES 
('student2022_v3', '123456', 'USER', '张三', '2022', '软件工程', '1班', 0, 1),
('student2023_v3', '123456', 'USER', '李四', '2023', '计算机科学', '2班', 0, 1),
('student2024_v3', '123456', 'USER', '王五', '2024', '网络工程', '3班', 0, 1);

-- 插入关联这些用户的 QA 记录
INSERT INTO qa_records (user_id, user_question, matched_question, score, result_type) VALUES 
((SELECT id FROM users WHERE username='student2022_v3'), '入党流程是什么？', '入党的基本流程是怎样的？', 0.9, 'normal'),
((SELECT id FROM users WHERE username='student2022_v3'), '怎么写思想汇报？', '思想汇报一般需要写多少字？', 0.8, 'normal'),
((SELECT id FROM users WHERE username='student2023_v3'), '大二可以入党吗？', '入党申请人参加积极分子推优未通过应如何处理？', 0.7, 'normal'),
((SELECT id FROM users WHERE username='student2024_v3'), '大一新生怎么申请？', '群众可以申请入党吗？', 0.9, 'normal'),
((SELECT id FROM users WHERE username='student2024_v3'), '入党申请书格式', '入党申请书可否打印？', 0.85, 'normal');
