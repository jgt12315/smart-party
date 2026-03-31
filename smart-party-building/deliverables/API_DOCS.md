# 智慧党建系统 API 接口文档

本文档列出了系统后端主要模块的 API 接口定义。

## 1. 认证模块 (Auth)
Base URL: `/api/auth`

| 方法 | 路径 | 描述 | 参数/Body | 返回值 |
| :--- | :--- | :--- | :--- | :--- |
| POST | `/login` | 用户登录 | `{username, password}` | `{token, role, userId, name}` |
| POST | `/register` | 用户注册 | `{username, password, name, studentNumber, ...}` | `User` 对象 |
| GET | `/exists` | 检查用户是否存在 | `?username=xxx` | `true/false` |
| GET | `/me` | 获取当前用户信息 | Header: `Authorization` | `User` 对象 |
| POST | `/deactivate` | 注销账号 | `{password}` | `{message}` |

## 2. 用户管理模块 (User Admin)
Base URL: `/api/admin/users`
权限：需要 `ADMIN` 角色

| 方法 | 路径 | 描述 | 参数 | 返回值 |
| :--- | :--- | :--- | :--- | :--- |
| GET | `/` | 获取用户列表 | `?q=xxx&role=xxx&page=1` | `{users: [], total: 100}` |
| PUT | `/{id}` | 更新用户信息 | Body: `User` | Updated `User` |
| DELETE | `/{id}` | 删除用户 | - | `{success: true}` |
| POST | `/import` | 批量导入用户 | File | `{count: 10}` |

## 3. 通知公告模块 (Notice)
Base URL: `/api/notices` (用户端) / `/api/admin/notices` (管理端)

| 方法 | 路径 | 描述 | 参数 | 返回值 |
| :--- | :--- | :--- | :--- | :--- |
| GET | `/api/notices` | 获取已发布通知列表 | - | `[Notice]` |
| GET | `/api/notices/{id}` | 获取通知详情 | - | `Notice` |
| GET | `/api/admin/notices` | 获取所有通知(含草稿) | - | `[Notice]` |
| POST | `/api/admin/notices` | 创建/发布通知 | Body: `Notice` | Created `Notice` |
| PUT | `/api/admin/notices/{id}` | 更新通知 | Body: `Notice` | Updated `Notice` |
| DELETE | `/api/admin/notices/{id}` | 删除通知 | - | `{success: true}` |

## 4. 学习资料/上传记录 (Record/Material)
Base URL: `/api/records`

| 方法 | 路径 | 描述 | 参数 | 返回值 |
| :--- | :--- | :--- | :--- | :--- |
| POST | `/` | 添加上传记录 | `{filename, size, type...}` | `{status: "OK"}` |
| GET | `/my` | 获取我的上传记录 | `?page=1` | `{records: [], total: 10}` |
| GET | `/admin/search` | 管理员搜索记录 | `?username=xxx` | `{records: [], total: 10}` |
| GET | `/admin/export` | 导出记录CSV | - | CSV File |
| DELETE | `/{id}` | 删除我的记录 | - | `{deleted: true}` |

## 5. 公共文件接口 (Public)
Base URL: `/api/public` / `/api`

| 方法 | 路径 | 描述 | 参数 | 返回值 |
| :--- | :--- | :--- | :--- | :--- |
| POST | `/api/upload` | 上传文件 | MultipartFile `file` | `{url, name, size}` |
| GET | `/api/public/files/{name}` | 下载/预览文件 | - | File Stream |

## 6. 个人资料模块 (Profile)
Base URL: `/api/profile`

| 方法 | 路径 | 描述 | 参数 | 返回值 |
| :--- | :--- | :--- | :--- | :--- |
| GET | `/me` | 获取详细个人资料 | - | `User` |
| POST | `/update` | 更新个人资料 | Body: `{contact, ...}` | Updated `User` |
