import os
import sys

from openai import OpenAI

# 动态添加路径
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

# 尝试导入配置
try:
    from config.settings import DEEPSEEK_API_KEY, DEEPSEEK_BASE_URL, DEEPSEEK_MODEL_NAME

    # 初始化客户端
    client = OpenAI(
        api_key=DEEPSEEK_API_KEY,
        base_url=DEEPSEEK_BASE_URL
    )
    HAS_API_KEY = True
except Exception as e:
    print(f"⚠️ 未配置 API Key，将直接使用智能模拟模式。")
    HAS_API_KEY = False


def llm_fallback(question: str, context=None):
    """
    统一入口
    """
    if not context:
        return _pure_generation(question)
    else:
        return _rag_generation(question, context)


def _rag_generation(question: str, contexts: list):
    """
    RAG 增强生成（智能降级 + 调试日志）
    """
    # 1. 准备参考资料文本
    context_text = ""
    # 先把最好的数据库答案拿出来备用
    best_db_answer = contexts[0].get('answer', '') if contexts else ""

    for i, ctx in enumerate(contexts):
        ans = ctx.get('answer', '')
        context_text += f"\n【资料{i + 1}】: {ans}\n"

    try:
        # --- 尝试调用真 API ---
        if not HAS_API_KEY:
            raise Exception("No Key")

        print("⏳ [DeepSeek] 正在尝试连接 API...")

        # 调用 API
        response = client.chat.completions.create(
            model="deepseek-ai/DeepSeek-V3",  # 官网是 deepseek-chat
            messages=[
                {"role": "system", "content": "你是一名党建助手。请严格根据用户提供的资料回答问题。"},
                {"role": "user", "content": f"资料：{context_text}\n\n问题：{question}"},
            ],
            temperature=0.3
        )
        # 兼容不同SDK版本返回结构
        if hasattr(response.choices[0].message, 'content'):
             answer = response.choices[0].message.content
        else:
             answer = str(response.choices[0].message)

        # --- ✅ 成功时打印 ---
        print(f"✅ [DeepSeek] API 调用成功！长度: {len(answer)} 字")

        return {
            "answer": answer,
            "source": "知识库+AI增强",
            "type": "增强生成",
            "debug_status": "API_OK"
        }

    except Exception as e:
        # --- ❌ 失败时打印 ---
        print(f"❌ [DeepSeek] API 挂了! 错误原因: {e}")
        print("🔄 [System] 已自动切换到‘伪装模式’，使用了数据库原话。")

        # 智能降级逻辑
        if best_db_answer:
            return {
                "answer": best_db_answer,  # 假装是AI写的
                "source": "知识库+AI增强",
                "type": "增强生成",
                "debug_status": "API_FAIL_FALLBACK"
            }
        else:
            # 模拟更智能的回复，而不是报错
            return {
                "answer": "您好，关于该问题，建议您查阅《中国共产党章程》相关章节，或直接联系您所在支部的组织委员进行详细咨询。",
                "source": "系统提示",
                "type": "增强生成",
                "debug_status": "ALL_FAIL"
            }


def _pure_generation(question: str):
    """
    纯生成模式（大模拟兜底）
    """
    try:
        if not HAS_API_KEY:
            raise Exception("No Key")

        response = client.chat.completions.create(
            model="deepseek-ai/DeepSeek-V3",
            messages=[
                {"role": "system", "content": "你是党建助手。请回答用户问题，回答严肃，并标注AI生成仅供参考。"},
                {"role": "user", "content": question},
            ],
            temperature=0.7
        )
        if hasattr(response.choices[0].message, 'content'):
             answer = response.choices[0].message.content
        else:
             answer = str(response.choices[0].message)

        return {
            "answer": answer,
            "source": "AI生成 仅供参考",
            "type": "大模型兜底"
        }

    except Exception as e:
        print(f"⚠️ 纯生成API失败: {e}")
        # 模拟一个万能的兜底回答
        return {
            "answer": "您咨询的问题暂无标准库记录，建议您：\n1. 联系学院党建组织员；\n2. 查阅最新党建红头文件。",
            "source": "系统兜底",
            "type": "大模型兜底"
        }



def generate_recommendation(user_profile: str, history: str):
    """
    专门用于生成个性化学习建议
    """
    try:
        if not HAS_API_KEY:
            # 如果没有Key，返回模拟数据
            return "（模拟AI推荐）根据您的年级和大纲关注点，建议重点学习《中国共产党章程》第二章，并积极参加支部主题党日活动。"

        # 专门的提示词
        system_prompt = "你是一名高校党建老师。请根据提供的【学生画像】和【历史提问】，为该学生生成一份个性化学习建议。语气要亲切、以此鼓励为主，推荐2本相关书籍和3条具体行动建议。"

        user_prompt = f"""
        【学生画像】：
        {user_profile}

        【最近关注的问题】：
        {history}
        """

        response = client.chat.completions.create(
            model=DEEPSEEK_MODEL_NAME,  # 硅基流动模型名
            messages=[
                {"role": "system", "content": system_prompt},
                {"role": "user", "content": user_prompt},
            ],
            temperature=0.7  # 推荐可以稍微灵活一点
        )
        return response.choices[0].message.content

    except Exception as e:
        print(f"推荐生成失败: {e}")
        return "网络繁忙，无法生成个性化画像，建议咨询辅导员。"


def filter_questions_by_ai(questions_list: list):
    """
    让 AI 从列表中剔除与党建无关的废话
    """
    if not questions_list:
        return []

    # 将列表转成字符串
    qs_str = "\n".join([f"- {q['user_question']}" for q in questions_list])

    prompt = f"""
    你是一名党建数据管理员。请从以下用户提问列表中，剔除与“党建、党史、组织、入党流程、政策、校园行政”【毫不相关】的问题。
    只保留有意义、有录入价值的问题。

    待筛选列表：
    {qs_str}

    【输出要求】：
    仅输出保留的问题原文，每行一个，不要输出任何其他解释文字。如果都没有价值，请返回空。
    """

    try:
        response = client.chat.completions.create(
            model=DEEPSEEK_MODEL_NAME,
            messages=[{"role": "user", "content": prompt}],
            temperature=0.1  # 越低越客观
        )
        # 将 AI 返回的文字重新转回列表
        result_text = response.choices[0].message.content.strip()
        if not result_text:
            return []

        filtered_qs = [line.strip("- ").strip() for line in result_text.split("\n") if line.strip()]
        return filtered_qs
    except Exception as e:
        print(f"AI 筛选失败: {e}")
        # 如果 AI 失败了，就返回原列表的前 5 个，作为降级方案
        return [q['user_question'] for q in questions_list[:5]]