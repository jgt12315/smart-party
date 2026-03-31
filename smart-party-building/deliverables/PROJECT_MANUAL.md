# 智慧党建系统项目说明书

## 1. 项目概述
本项目是一个基于 **Spring Boot 3** 和 **Vue 3** 的前后端分离架构的智慧党建管理系统。系统旨在通过数字化手段提升高校或企业党建工作的效率，实现党员信息管理、党建资讯发布、在线学习与考核等功能。

## 2. 整体架构
系统采用经典的 B/S 架构，前后端分离开发与部署。

### 2.1 前端架构
*   **开发框架**: Vue 3 (Composition API)
*   **构建工具**: Vite
*   **UI 组件库**: Element Plus
*   **路由管理**: Vue Router
*   **状态管理**: Vue Reactivity / Pinia (如有)
*   **HTTP 客户端**: Axios
*   **图表库**: ECharts (用于数据统计)

### 2.2 后端架构
*   **核心框架**: Spring Boot 3.3.0
*   **开发语言**: Java 17
*   **数据持久层**: Spring Data JPA (Hibernate 实现)
*   **数据库**: MySQL 8.0
*   **安全框架**: Spring Security + JWT (Stateless Auth)
*   **工具库**: Lombok, FastJSON/Jackson

## 3. 数据库设计 (ER图描述)
系统主要包含以下核心实体：

### 3.1 用户表 (User)
*   **id**: 主键
*   **username**: 学号/工号 (唯一)
*   **password**: 加密密码
*   **role**: 角色 (USER/ADMIN)
*   **branch**: 所属党支部
*   **politic**: 政治面貌 (党员/预备党员/积极分子等)
*   **profile_completed**: 资料是否完善

### 3.2 通知公告表 (Notice)
*   **id**: 主键
*   **title**: 标题
*   **content**: 内容 (HTML富文本)
*   **type**: 类型 (推优/活动/新闻/政策)
*   **status**: 状态 (草稿/已发布/定时/过期)
*   **publish_scope**: 发布范围 (全员/指定支部)
*   **attachments**: 附件列表 (JSON)

### 3.3 学习资料表 (Material)
*   **id**: 主键
*   **type**: 资料类型
*   **url**: 文件链接
*   **user_id**: 上传者ID

### 3.4 学生成长记录表 (GrowthRecord)
*   **id**: 主键
*   **user_id**: 关联用户ID
*   **year**: 数据所属年份
*   **scores**: 包含思想理论、学业成绩、实践服务、先锋模范、群众基础五个维度分值
*   **tags**: 年度特征标签 (如“学习标兵”)
*   **summary**: 年度总结陈述

### 3.5 实体关系
*   **User** 与 **Branch** (逻辑关系): 用户归属于某个支部字符串。
*   **Notice** 与 **Branch** (逻辑关系): 通知可以指定多个支部可见。
*   **Material** 与 **User**: 多对一关系，用户上传多份资料。
*   **GrowthRecord** 与 **User**: 多对一关系，记录学生历年成长快照。

## 4. 功能模块说明

### 4.1 用户端 (User Portal)
*   **登录/注册**: 学号认证登录。
*   **个人中心**: 查看个人政治面貌、支部信息，完善个人资料。
*   **成长趋势可视化**: 
    *   **趋势分析**: 通过折线图展示历年能力增长曲线。
    *   **年度画像**: 切换年份查看对应雷达图和能力分布。
    *   **数据导出**: 支持将个人成长数据导出为 CSV。
*   **党建资讯**: 浏览各类通知公告，支持按类型筛选、关键词搜索。
*   **附件下载**: 下载通知关联的文件（如红头文件、学习材料）。
*   **个人成长画像**: 查看个人的思想、学习、实践等多维度评分雷达图。

### 4.2 管理端 (Admin Portal)
*   **用户管理**:
    *   查看所有学生党员/积极分子列表。
    *   批量修改党支部、政治面貌。
    *   删除违规或离校用户。
*   **信息发布**:
    *   富文本编辑器撰写通知。
    *   支持文件附件上传。
    *   支持定时发布、指定支部可见范围。
    *   信息管理（编辑、下架、删除）。
*   **数据统计**:
    *   查看各支部人数分布。
    *   查看资讯阅读量等统计数据。

## 5. 关键技术实现

### 5.1 安全认证 (JWT)
后端使用 `JwtFilter` 拦截请求，验证 `Authorization` 头中的 Bearer Token。
*   **公开接口**: `/api/auth/**`, `/api/public/**` (无需Token)。
*   **受保接口**: 其他 API 需验证 Token 有效性及过期时间。

### 5.2 文件上传
使用 `PublicController` 处理 MultipartFile 上传，将文件存储在服务器本地磁盘 (`/app/uploads`)，并映射为静态资源 URL 供前端访问。

### 5.3 权限控制
基于 Spring Security 的 Role-based Access Control (RBAC)。
*   `UserAdminController` 仅限 `ROLE_ADMIN` 访问。
*   普通用户只能访问自己的数据或公开数据。

## 6. 部署说明
项目支持 Docker 容器化部署。
*   **Backend**: OpenJDK 17 容器。
*   **Frontend**: Nginx 容器托管静态资源。
*   **Database**: MySQL 8.0 容器。
通过 `docker-compose up -d` 可一键启动整个环境。
