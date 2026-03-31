import os
from openai import OpenAI

# Config from settings.py
API_KEY = "sk-gswuhbadbcyyqhkqxgtjrvdompbhagikcnthqaknyeayfvpi"
BASE_URL = "https://api.siliconflow.cn/v1"
MODEL_NAME = "deepseek-ai/DeepSeek-V3"

print(f"Testing API connection to {BASE_URL}...")
print(f"Model: {MODEL_NAME}")

try:
    client = OpenAI(api_key=API_KEY, base_url=BASE_URL)
    
    response = client.chat.completions.create(
        model=MODEL_NAME,
        messages=[
            {"role": "user", "content": "Hello, are you working?"}
        ],
        temperature=0.7,
        max_tokens=50
    )
    
    print("\n✅ API Call Successful!")
    print("Response:", response.choices[0].message.content)
    
except Exception as e:
    print("\n❌ API Call Failed!")
    print(f"Error: {e}")
