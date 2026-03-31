import os
import time
import sys

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from starlette.middleware.cors import CORSMiddleware

#动态添加路径
sys.path.append(os.path.dirname(os.path.abspath(__file__)))

from retriever import search
from generator import llm_fallback, generate_recommendation
from db import unified_log_insert, insert_feedback, get_user_history, get_user_info
from security import analyze_threat, mask_pii
from admin_api import router as admin_router
from stats_api import router as stats_router


app = FastAPI(title="党建智能问答系统 API")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(admin_router, tags=["管理员接口"])
app.include_router(stats_router, tags=["统计看板接口"])

#定义请求体
class QuestionRequest(BaseModel):
    user_id: int = 1
    question: str

class RecommendRequest(BaseModel):
    user_id: int

class FeedbackRequest(BaseModel):
    qa_id: int
    is_helpful: int
    comment: str = ""

@app.post("/ask", tags=["核心问答"])
def ask(req: QuestionRequest):
    start_t = time.time()  # 记录开始时间
    question = req.question.strip()

    # 1. 先脱敏，再分析
    safe_question = mask_pii(question)
    sensitive_flag = 1 if safe_question != question else 0
    threat_status = analyze_threat(question)

    # 2. 只拦截最严重的攻击
    if threat_status in ["security_injection_blocked", "security_auth_attempt"]:
        # 记录攻击日志
        unified_log_insert(
            user_id=req.user_id,
            user_question=safe_question,
            matched_question=None,
            score=0.0,
            result_type=threat_status,
            sensitive_flag=sensitive_flag,
            ai_reply="【系统拦截】检测到非法输入，已拒绝回答。"
        )
        # 拦截并返回错误
        raise HTTPException(status_code=400, detail="检测到非法输入，请求已拦截并记录。")

#正常流程
    # 1. 检索逻辑
    results, scores = search(question, top_k=3)

    final_answer = ""
    final_source = ""
    audit_tag = "" #存英文
    db_match_q = None  # 用于存入数据库
    final_score = 0.0


    if not results:
        # 没查到
        res = llm_fallback(question, None)
        final_answer = res["answer"]
        final_source = res["type"]
        audit_tag = "low_confidence_ai_only"
    else:
        top_result = results[0]
        final_score = float(scores[0])
        db_match_q = top_result.get("question")  # 记录匹配到的问题文本

        if final_score > 0.92:
            final_answer = top_result.get("answer")
            final_source = "知识库"
            audit_tag = "high_confidence_match"
        elif final_score >= 0.6:
            res = llm_fallback(question, results)
            final_answer = res["answer"]
            final_source = "知识库+AI"
            audit_tag = "rag_enhanced_generation"
        else:
            res = llm_fallback(question, results if final_score > 0.4 else None)
            final_answer = res["answer"]
            final_source = "AI生成"
            audit_tag = "low_confidence_ai_only"

        # 5. 【覆盖审计标签】如果是提示词攻击，覆盖掉业务标签
    if threat_status == "prompt_injection_warning":
        audit_tag = "prompt_injection_warning"
        final_answer = "⚠️ **警告：**检测到您可能在尝试诱导AI，请专注于党建问题。\n\n" + final_answer


    # 只有当分数>0.6时，才记录匹配到的问题
    final_match_q = db_match_q if final_score >= 0.6 else None

    record_id = unified_log_insert(
        user_id=req.user_id,
        user_question=safe_question,
        matched_question=final_match_q,
        score=final_score,
        result_type=audit_tag,
        sensitive_flag=sensitive_flag,
        ai_reply = final_answer
    )

    end_t = time.time()
    print(f"⏱️ 本次问答耗时: {round((end_t - start_t), 3)} 秒")  # 控制台会显示

    return {
        "answer": final_answer,
        "source": final_source,
        "score": final_score,
        "type": final_source,
        "record_id": record_id  # 必须返回这个ID，前端才能反馈
    }

@app.post("/feedback", tags=["核心问答"])
def feedback_endpoint(req: FeedbackRequest):
    if not req.qa_id:
        return {"status": "error", "msg": "ID为空"}


    insert_feedback(req.qa_id, req.is_helpful, req.comment)
    return {"status": "success"}

# 个性化推荐接口
class RecommendRequest(BaseModel):
    user_id: int


def call_deepseek(prompt):
    pass


@app.post("/recommend", tags=["核心问答"])
def recommend_study_path(req: RecommendRequest):
    # 1. 查用户信息
    user = get_user_info(req.user_id)
    if not user:
        return {"content": "未找到用户信息，无法推荐。"}

    # 2. 查历史提问
    history = get_user_history(req.user_id)
    history_str = "、".join(history) if history else "暂无提问"

    # 3. 拼凑画像字符串
    profile_str = f"年级：{user['grade']} | 专业：{user['major']} | 政治面貌：{user['politic']}"

    # 4. 调用 generator.py 里的函数
    content = generate_recommendation(profile_str, history_str)

    return {"content": content}




if __name__ == "__main__":
    import uvicorn
    import os

    # 获取当前文件的绝对路径，方便提示前端位置
    current_dir = os.path.dirname(os.path.abspath(__file__))
    frontend_dir = os.path.join(os.path.dirname(current_dir), "frontend")

    print("\n" + "=" * 70)
    print("  智慧党建智能问答系统 - 后端服务启动成功！")
    print("=" * 70)
    print(f"  API 服务接口:  http://127.0.0.1:8000")
    print(f"  在线接口文档:  http://127.0.0.1:8000/docs  <-- (调试接口点这里)")
    print("-" * 70)
    print(f"  如何访问前端网页:")
    print(f"    请进入文件夹: {frontend_dir}")
    print(f"    然后双击打开: index.html (用户端) 或 admin.html (管理端)")
    print("-" * 70)
    print("💡  提示: 服务运行中... 按 Ctrl+C 可停止服务")
    print("=" * 70 + "\n")
    #启动服务
    uvicorn.run(app, host="0.0.0.0", port=8000)