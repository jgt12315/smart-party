# 智慧党建系统 - 全面系统测试报告

**测试时间**: 2026-03-16 00:27:37

**测试环境**: Local Docker Deployment


### 测试概览
| 状态 | 测试用例名称 | 接口 | 状态码 | 耗时 | 响应预览 |
| :---: | :--- | :--- | :--- | :--- | :--- |

## 1. 用户认证与权限模块

| ✅ | 用户注册 | `POST /auth/register` | 200 | 92ms | `{"status": "OK"}...` |
| ❌ | 登录 (预置学生) | `POST /auth/login` | 401 | 10ms | `{"message": "invalid credentials"}...` |
| ❌ | 登录 (超级管理员) | `POST /auth/login` | 401 | 10ms | `{"message": "invalid credentials"}...` |
| ✅ | 登录 (新注册学生) | `POST /auth/login` | 200 | 77ms | `{"token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.ey...` |

## 2. 学生端核心业务

| ❌ | 获取个人信息 | `GET /profile/me` | 500 | 12ms | `{"timestamp": "2026-03-15T16:27:37.785+00:00", "st...` |
| ✅ | AI 智能问答 | `POST /ai/ask` | 200 | 10510ms | `{"answer": "根据提供的资料，入党需要满足以下条件：\n\n1. **政治身份要求**：\...` |
| ❌ | 材料上传 | `POST /materials/upload` | 400 | 16ms | `{"timestamp": "2026-03-15T16:27:48.334+00:00", "st...` |
| ✅ | 材料上传 (修正) | `POST /materials/upload` | 200 | 100ms | `Upload OK` |

## 3. 管理端核心业务


## 4. 性能简测 (并发模拟)


**并发测试结果**:

- 总请求数: 20

- 成功数: 20

- 总耗时: 0.14s

- 平均 TPS: 138.54
