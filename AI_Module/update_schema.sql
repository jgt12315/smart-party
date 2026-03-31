ALTER TABLE knowledge_base ADD COLUMN similar_questions TEXT DEFAULT NULL COMMENT '问题的多种问法，用|分隔';
