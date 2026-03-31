# 代码映射表 (Code Mapping)

| 文件路径 | 变更类型 | 说明 |
| :--- | :--- | :--- |
| `AI_Module/backend/admin_api.py` | 修改 | `KnowledgeItem` 模型增加 `similar_questions` 字段；`add_kb`/`update_kb` 函数传递该参数。 |
| `AI_Module/backend/db.py` | 修改 | `add_knowledge` 和 `update_knowledge` SQL 语句增加 `similar_questions` 字段。 |
| `smart-party-building/init-sql/03_qa_system.sql` | 修改 | `CREATE TABLE knowledge_base` 增加 `similar_questions` 列定义。 |
