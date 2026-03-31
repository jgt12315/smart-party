# 信息修改功能上线文档

## 1. 功能清单
1. **用户端-申请记录查看**：个人中心新增历史申请列表，支持撤回待审核状态的申请。
2. **管理端-审核与导出**：入党人员信息管理模块新增“修改申请处理”页面，支持多条件筛选、数据对比快照及 CSV 导出。
3. **数据一致性控制**：后端引入 `LockService` 模拟分布式锁防重复提交；审批结果通过事件机制对接系统通知；增加每天凌晨2点定时对账任务 `DataReconciliationTask`。
4. **字段扩充**：支持更多用户基础信息及入党阶段信息（如民族、党支部职务、申请入党时间等）的修改。

## 2. 接口文档
### 2.1 用户端接口
- **提交申请**: `POST /api/profile/update` (JSON Body)
- **获取记录**: `GET /api/profile/applications?page=0&size=10`
- **撤回申请**: `POST /api/profile/applications/{id}/withdraw`

### 2.2 管理端接口
- **获取所有申请**: `GET /api/admin/users/applications?name=xx&status=xx&page=0&size=10`
- **审批申请**: `POST /api/admin/users/applications/{id}/review` 
  - Body: `{"approve": true, "rejectReason": ""}`
- **导出记录**: `GET /api/admin/users/applications/export`

## 3. 上线步骤
1. **数据库变更**:
   - 生产库执行 `db_change.sql`，创建 `profile_modification_applications` 及 `data_sync_logs` 表，扩展 `user_details` 字段。
2. **后端发布**:
   - `git pull` 拉取最新代码
   - 执行 `mvn clean package -DskipTests`
   - 重启后端 Docker 容器：`docker-compose restart backend`
3. **前端发布**:
   - 前端执行 `npm run build` 打包
   - 替换 Nginx 静态资源目录内容
   - 清理 CDN 缓存（如有）

## 4. 回滚方案
如果在上线后发现重大阻断性 Bug：
1. **前端回滚**:
   - 恢复上一版本的 `dist` 备份包到 Nginx 目录。
2. **后端回滚**:
   - `git checkout <previous_commit_id>`
   - 重新打包 `mvn clean package`，重启容器。
3. **数据库回滚**（可选，视情况而定）:
   - 评估是否需要删除新增表或字段，如果不影响老代码运行可保留表结构。
