# 使用 Python 3.9
FROM python:3.9-slim

# 设置工作目录
WORKDIR /app

# 设置国内源，加速下载
ENV PIP_INDEX_URL=https://pypi.tuna.tsinghua.edu.cn/simple
ENV HF_ENDPOINT=https://hf-mirror.com

# 复制依赖并安装
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# 复制所有代码
COPY backend /app/backend
COPY frontend /app/frontend
COPY config /app/config

# 暴露端口
EXPOSE 8000

# 启动命令
CMD ["python", "backend/app.py"]