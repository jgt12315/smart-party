# Smart Party Building System (智慧党建系统)

这是一个基于微服务架构的现代化党建管理平台，集成了 Spring Boot 后端、Vue3 前端、MySQL 数据库以及 Python AI 智能服务模块。

## ✨ 核心功能
- **智慧党建管理**: 党员信息、组织架构、三会一课管理。
- **AI 智能助手**: 基于 DeepSeek 大模型的智能问答服务，解答党务知识。
- **AI 内容检测**: 基于 Roberta 模型的 AI 生成文本检测，辅助审核入党材料。
- **数据可视化**: 动态展示党员发展趋势、组织活动统计等。
- **学生画像分析**: 支持管理员 Excel 导入、综合评分、标签生成、权重热更新与用户端画像展示。

## 📁 项目结构

```
Graduation_Design_trae_solo/
├── AI_Module/                 # AI 智能问答服务 (Python + DeepSeek)
├── smart-party-building/      # 主系统目录
│   ├── backend/               # 后端服务 (Spring Boot)
│   ├── frontend_enhancement/  # 前端服务 (Vue3 + Element Plus)
│   ├── ai_detection/          # AI 内容检测服务 (Python + HuggingFace)
│   ├── init-sql/              # 数据库初始化脚本
│   ├── mysql-data/            # 数据库持久化存储 (自动生成)
│   └── docker-compose.dev.yml # 核心容器编排文件
├── DEPLOYMENT_GUIDE.md        # 📖 详细部署文档 (小白必读)
├── start.bat                  # ▶️ 一键启动脚本 (Windows)
└── stop.bat                   # ⏹️ 一键停止脚本 (Windows)
```

## 🚀 快速开始

### 前置要求
确保您的电脑已安装 **Docker Desktop** (推荐) 或 Docker Engine。

### 启动步骤
1. 双击根目录下的 `start.bat` 脚本。
2. 等待控制台显示 "Smart Party Building System Started!"。
3. **注意**: 首次启动需要下载基础镜像和 AI 模型（约 1-2GB），请耐心等待 10-20 分钟。

### 访问地址
| 服务名称 | 访问地址 | 说明 |
| :--- | :--- | :--- |
| **前端页面** | [http://localhost:8081](http://localhost:8081) | 用户端与管理端入口 |
| **后端 API** | [http://localhost:8080](http://localhost:8080) | Swagger 文档/接口服务 |
| **AI 问答** | [http://localhost:8000](http://localhost:8000) | 智能问答微服务 |
| **AI 检测** | [http://localhost:8002](http://localhost:8002) | 文本 AI 率检测微服务 |

## 🔑 默认账号
- **管理员**: `admin` / `admin123`
- **普通用户**: `user` / `user123`
- **测试学号**: `20221003183` / `123456`

## 🛠️ 配置说明
如需修改 DeepSeek API Key 或其他配置，请编辑 `smart-party-building/docker-compose.dev.yml` 文件。

---
详细部署与故障排查请参考 [DEPLOYMENT_GUIDE.md](./DEPLOYMENT_GUIDE.md)
