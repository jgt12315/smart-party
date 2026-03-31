
import os


# 1. API Key
# 如果在 Docker 中配置了环境变量 DEEPSEEK_API_KEY，就用 Docker 的
# 否则使用后面这个默认字符串
DEEPSEEK_API_KEY = os.getenv("DEEPSEEK_API_KEY", "sk-gswuhbadbcyyqhkqxgtjrvdompbhagikcnthqaknyeayfvpi")

# 2. Base URL
DEEPSEEK_BASE_URL = os.getenv("DEEPSEEK_BASE_URL", "https://api.siliconflow.cn/v1")

# 3. 模型名称
# 硅基流动的 DeepSeek 模型 ID
DEEPSEEK_MODEL_NAME = os.getenv("DEEPSEEK_MODEL_NAME", "deepseek-ai/DeepSeek-V3")