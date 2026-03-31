# 智慧党建系统部署指南 (Deployment Guide)

本指南将帮助您在任意一台 Windows 电脑上从零开始部署智慧党建系统。

## 一、环境准备

在开始之前，请确保目标电脑已安装以下软件：

1.  **Docker Desktop (必须)**
    *   下载地址: [https://www.docker.com/products/docker-desktop/](https://www.docker.com/products/docker-desktop/)
    *   安装完成后，启动 Docker Desktop，并确保左下角显示绿色 "Engine running"。
    *   **建议**: 在 Docker 设置 -> Docker Engine 中配置国内镜像加速器（如阿里云、网易等），以加速镜像下载。

2.  **Git (可选)**
    *   如果需要从代码仓库拉取代码，请安装 Git。如果是直接拷贝文件夹，则不需要。

## 二、部署步骤

### 1. 获取源代码
将整个 `Graduation_Design_trae_solo` 文件夹拷贝到目标电脑的任意位置（例如 `D:\Projects\`）。
**注意**：请确保路径中不包含中文或特殊字符，以免引起兼容性问题。

### 2. 配置 API Key (可选)
本系统集成了 DeepSeek AI 大模型。为了获得最佳体验，建议您配置自己的 API Key。
1.  用记事本或代码编辑器打开 `smart-party-building/docker-compose.dev.yml` 文件。
2.  找到 `ai-service` 部分的 `DEEPSEEK_API_KEY`：
    ```yaml
    ai-service:
      ...
      environment:
        - DEEPSEEK_API_KEY=sk-your-key-here  <-- 替换为您自己的 Key
    ```
    *(注：如果不配置，系统将使用内置的共享 Key 或降级为仅检索模式)*

### 3. 一键启动
1.  进入项目根目录 `Graduation_Design_trae_solo`。
2.  双击运行 **`start.bat`** 脚本。
3.  您会看到一个黑色窗口弹出，显示正在创建容器。
    *   **首次运行**：Docker 需要下载 MySQL、Java、Node、Python 等基础镜像，并构建项目代码。这可能需要 **10-20 分钟**，取决于您的网速。
    *   **非首次运行**：通常在 10-30 秒内完成启动。

### 4. 验证运行
当脚本窗口提示 "Smart Party Building System Started!" 后，请打开浏览器访问：

*   **用户端/管理端**: [http://localhost:8081](http://localhost:8081)

如果能看到登录页面，说明部署成功！

## 三、常见问题 (FAQ)

### Q1: 启动脚本报错 "docker-compose not found"
**A**: 请检查 Docker Desktop 是否已安装并启动。您可以在命令行输入 `docker --version` 测试。

### Q2: AI 助手一直提示 "服务不可用"
**A**: 
1.  AI 服务首次启动需要下载语义模型 (约 400MB)，请等待 2-3 分钟。
2.  检查 `docker-compose.dev.yml` 中的 API Key 是否有效。
3.  检查 Docker 日志：`docker logs smart-party-ai`。

### Q3: AI 检测一直显示 0% 或 "Error"
**A**: 
1.  AI 检测服务首次启动需要从 HuggingFace 镜像站下载 Roberta 模型（约 500MB）。
2.  如果下载失败，请检查网络连接或尝试重启服务。
3.  检查 Docker 日志：`docker logs smart-party-ai-detection`。

### Q4: 数据库连接失败
**A**: 
1.  确保 3306 端口未被本机其他 MySQL 占用。
2.  如果占用，请修改 `docker-compose.dev.yml` 中的映射端口，例如 `'3307:3306'`。

### Q5: 如何重置系统数据？
**A**: 
1.  运行 `stop.bat` 停止服务。
2.  删除 `smart-party-building/mysql-data` 文件夹。
3.  重新运行 `start.bat`，系统会自动重新初始化数据库。

## 四、维护命令

如果您熟悉命令行，也可以手动执行以下命令：

*   **查看日志**: `docker-compose -f smart-party-building/docker-compose.dev.yml logs -f`
*   **重建服务**: `docker-compose -f smart-party-building/docker-compose.dev.yml up -d --build`
*   **停止服务**: `docker-compose -f smart-party-building/docker-compose.dev.yml down`

---
**技术支持**: 如遇无法解决的问题，请联系开发团队。
