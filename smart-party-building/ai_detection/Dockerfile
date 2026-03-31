# Stage 1: Builder
FROM python:3.9-slim as builder

WORKDIR /app

COPY requirements-zhv2.txt .

# Use Tsinghua mirror and install CPU version of torch explicitly
RUN pip install --no-cache-dir --user -r requirements-zhv2.txt \
    --extra-index-url https://download.pytorch.org/whl/cpu \
    -i https://pypi.tuna.tsinghua.edu.cn/simple

# Stage 2: Runtime
FROM python:3.9-slim

WORKDIR /app

# Copy installed packages from builder
COPY --from=builder /root/.local /root/.local
ENV PATH=/root/.local/bin:$PATH

# Copy app code
COPY . .

# Create cache dir
RUN mkdir -p model_cache && chmod 777 model_cache

EXPOSE 8000

CMD ["uvicorn", "app:app", "--host", "0.0.0.0", "--port", "8000"]
