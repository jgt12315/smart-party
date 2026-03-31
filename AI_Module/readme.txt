QA_System_Module 模块说明：

1. 数据库：
   - 附件里的 qa_init.sql 包含我这边的 3 张表：knowledge_base, qa_records, user_feedback。
   

2. Docker 配置参考：
   我已经写了 Dockerfile。你在 docker-compose 里直接 build 就行，注意映射一下环境变量：

   qa-service:
     build: ./QA_System_Module
     container_name: party_qa_app
     ports:
       - "8000:8000"
     environment:
       - DB_HOST=你的mysql容器名
       - DB_USER=root
       - DB_PASS=你的密码
       - DB_NAME=party_building_ai
     volumes:
       - ./QA_System_Module:/app
       - qa_model_cache:/root/.cache/huggingface  # 建议挂载这个，防止重启重下模型

3. 注意：
   - 端口跑在 8000，如果占用了你帮我改一下。
   - 代码里已经处理了环境变量读取，你改 compose 里的 environment 就能生效。
   - SentenceTransformer 第一次启动会下个模型，你留意下网络。

