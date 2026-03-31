# 学生成长趋势分析 API 接口文档

## 1. 获取用户成长历史
获取指定用户的所有年份成长记录，按年份升序排列。

- **URL**: `/api/growth/user/{userId}`
- **Method**: `GET`
- **Authentication**: Bearer Token
- **Response**: `List<GrowthRecord>`
  ```json
  [
    {
      "id": 1,
      "userId": 1,
      "year": 2022,
      "ideologicalScore": 75,
      "academicScore": 80,
      "practiceScore": 70,
      "modelScore": 65,
      "massBaseScore": 85,
      "tags": "学习标兵,思想积极",
      "summary": "2022年度总结...",
      "createdAt": "2024-03-20T10:00:00"
    }
  ]
  ```

## 2. 获取指定年份成长记录
获取指定用户在特定年份的详细能力数据。

- **URL**: `/api/growth/user/{userId}/{year}`
- **Method**: `GET`
- **Response**: `GrowthRecord` 对象

## 3. 生成模拟成长数据 (演示用)
为指定用户生成过去三年的模拟成长轨迹数据。

- **URL**: `/api/growth/mock/{userId}`
- **Method**: `POST`
- **Response**: `{ "message": "..." }`

---

# 用户操作手册 - 成长趋势可视化

## 1. 个人中心 (学生端)
- **查看趋势**：在“个人成长画像”页面上方，新增“成长趋势分析”板块。
- **年份切换**：点击下拉框选择不同年份（如2022年、2023年），下方的雷达图和能力分析将自动更新。
- **交互图表**：鼠标悬停在趋势图曲线上，可查看具体维度的得分。
- **数据导出**：点击“导出数据”按钮，可下载包含所有年度数据的 CSV 表格。

## 2. 学生画像分析 (管理端)
- **全员概览**：搜索并点击指定学生后，系统将自动加载该生的完整成长轨迹。
- **多维对比**：管理员可以通过趋势图直观评估学生的进步情况。
- **辅助决策**：结合年度总结和趋势变化，为学生提供更精准的培养建议。
