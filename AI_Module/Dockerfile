FROM python:3.9-slim
WORKDIR /app
RUN pip config set global.index-url https://pypi.tuna.tsinghua.edu.cn/simple

# Step 1: Install heavy dependencies first to cache them (CPU version to save space/time)
RUN pip install --no-cache-dir --default-timeout=1000 torch==2.0.1 --index-url https://download.pytorch.org/whl/cpu

# Step 2: Install remaining dependencies with explicit torch pin to prevent upgrade
# Use extra-index-url to allow finding packages on both PyTorch CPU repo and Tsinghua mirror
RUN pip install --no-cache-dir --default-timeout=1000 torch==2.0.1 huggingface-hub==0.23.0 transformers==4.30.2 sentence-transformers==2.2.2 --index-url https://download.pytorch.org/whl/cpu --extra-index-url https://pypi.tuna.tsinghua.edu.cn/simple

COPY requirements.txt .
# Step 2: Install remaining dependencies
RUN pip install --no-cache-dir --default-timeout=1000 -r requirements.txt

COPY . .
ENV HF_ENDPOINT=https://hf-mirror.com
ENV HF_HUB_DISABLE_SYMLINKS_WARNING=1
EXPOSE 8000
CMD ["python", "backend/app.py"]