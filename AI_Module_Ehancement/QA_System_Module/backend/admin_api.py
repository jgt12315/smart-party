import io
from datetime import datetime, timedelta

from fastapi import APIRouter
from fastapi.responses import StreamingResponse
from pydantic import BaseModel

from backend.generator import filter_questions_by_ai
from backend.security import check_relevance
# 2. 导入数据库模块
from db import (
    get_knowledge_list,
    add_knowledge,
    delete_knowledge,
    update_knowledge,
    get_conn
)

# 3. 打印一条消息，确认这个文件开始被执行了
print("✅ [DEBUG] admin_api.py is being loaded...")

router = APIRouter()


# --- 1.数据模型 ---
class KnowledgeItem(BaseModel):
    id: int = None
    question: str
    answer: str
    category: str = "默认"
    source: str = "人工录入"
    tags: str = ""
    similar_questions: str = ""

# --- 2.知识库 CRUD 接口 ---
@router.get("/admin/list")
def list_knowledge():
    return get_knowledge_list()


@router.post("/admin/add")
def add_kb(item: KnowledgeItem):
    res = add_knowledge(item.question, item.answer, item.category, item.source, item.tags, item.similar_questions)
    return {"success": res}


@router.post("/admin/update")
def update_kb(item: KnowledgeItem):
    if not item.id: return {"success": False, "msg": "ID缺失"}
    res = update_knowledge(item.id, item.question, item.answer, item.category, item.source, item.tags, item.similar_questions)
    return {"success": res}


@router.delete("/admin/delete/{kid}")
def delete_kb(kid: int):
    res = delete_knowledge(kid)
    return {"success": res}


# --- 3.辅助功能接口 ---
@router.get("/admin/missed")
def get_missed():
    conn = get_conn()
    try:
        cur = conn.cursor()
        # --- 关键修改：增加了 WHERE 条件，过滤掉所有安全问题 ---
        sql = """
            SELECT user_question, COUNT(*) as count 
            FROM qa_records 
            WHERE score < 0.6 
              AND result_type NOT LIKE '%blocked%'
              AND result_type NOT LIKE '%warning%'
              AND result_type NOT LIKE '%attempt%'
            GROUP BY user_question 
            HAVING COUNT(*) > 1  -- 至少被问过2次才推荐，避免垃圾问题
            ORDER BY count DESC 
            LIMIT 20
        """
        cur.execute(sql)

        raw_missed = cur.fetchall()

        # 2. 基础过滤 (过短或带噪音词)
        basic_filtered = [q for q in raw_missed if check_relevance(q['user_question'])]

        # 3. AI 过滤
        #把最可能录入的10条给AI审核
        ai_approved_texts = filter_questions_by_ai(basic_filtered[:10])

        # 4. 重新组装回前端需要的格式 (带上次数)
        final_result = []
        for q_text in ai_approved_texts:
            # 找到对应的次数
            count = next((item['count'] for item in basic_filtered if item['user_question'] == q_text), 1)
            final_result.append({"user_question": q_text, "count": count})

        return final_result[:5]  # 最终返回最有价值的 5 条
    except Exception as e:
        print(f"遗漏问题推荐接口报错: {e}")
        return []
    finally:
        if conn: conn.close()


@router.get("/api/users_list")
def get_all_users():
    conn = get_conn()
    try:
        cur = conn.cursor()
        cur.execute("SELECT id, name, grade, major,class_name ,role FROM users")
        return cur.fetchall()
    finally:
        if conn: conn.close()


@router.delete("/admin/reset_logs")
def reset_logs():
    conn = get_conn()
    try:
        cur = conn.cursor()
        cur.execute("TRUNCATE TABLE user_feedback")
        cur.execute("TRUNCATE TABLE qa_records")
        conn.commit()
        return {"success": True, "msg": "演示数据已清空"}
    finally:
        if conn: conn.close()

# 用户反馈接口
@router.get("/admin/feedback_list")
def get_feedback_list():
    conn = get_conn()
    try:
        cur = conn.cursor()
        sql = """
            SELECT f.id, f.is_helpful, f.comment, f.created_at,
                   q.user_question, 
                   u.name as user_name, u.grade as user_grade, 
                   u.major as user_major, u.class_name as user_class
            FROM user_feedback f
            LEFT JOIN qa_records q ON f.qa_id = q.id
            LEFT JOIN users u ON q.user_id = u.id
            ORDER BY f.created_at DESC
        """
        cur.execute(sql)
        data = cur.fetchall()


        for item in data:
            # 1. 处理时间
            if item.get('created_at'):
                item['create_time'] = item['created_at'].strftime("%Y-%m-%d %H:%M")
            else:
                item['create_time'] = "-"

            # 2. 处理用户信息 (
            name = item.get('user_name') or '未知'
            grade = item.get('user_grade') or ''

            major = item.get('user_major') or ''
            cls = item.get('user_class') or ''

            # 拼接字符串
            info_str = f"{major} {cls}".strip() or "未分班"
            item['user_info'] = f"{name} | {grade} {info_str}"


        return data
    except Exception as e:
        print(f"❌ Error in get_feedback_list: {e}")
        return []
    finally:
        if conn: conn.close()


# 安全审计
@router.get("/admin/audit-logs")
def get_audit_logs():
    conn = get_conn()
    try:
        cur = conn.cursor()
        sql = """
            SELECT q.created_at as timestamp, q.user_question, q.result_type, q.sensitive_flag,
                   u.name,  u.major,u.class_name
            FROM qa_records q
            LEFT JOIN users u ON q.user_id = u.id
            ORDER BY q.id DESC LIMIT 100
        """
        cur.execute(sql)
        logs = cur.fetchall()

        formatted_logs = []
        for log in logs:
            # 获取名字
            u_name = log.get('name') if log.get('name') else '未知用户'
            major = log.get('major') or ''
            cls_name = log.get('class_name') or ''

            if major == '' and cls_name == '':
                full_class_info = "信息缺失"
            else:
                full_class_info = f"{major}{cls_name}"  # 例如：软件工程2201班

            # 格式：姓名|专业班级
            user_info = f"{u_name}|{full_class_info}"

            formatted_logs.append({
                "user_role": user_info, "user_query": log.get("user_question"),
                "result_type": log.get("result_type"),
                "timestamp": log.get("timestamp").strftime("%Y-%m-%d %H:%M:%S") if log.get("timestamp") else "-",
                "sensitive_flag": log.get("sensitive_flag")
            })
       #计算风险用户数
        twenty_four_hours_ago = datetime.now() - timedelta(hours=24)
        cur.execute("""
            SELECT user_id FROM qa_records
            WHERE created_at >= %s AND result_type IN ('security_injection_blocked', 'security_auth_attempt', 'prompt_injection_warning')
            GROUP BY user_id 
            HAVING COUNT(*) >= 3
        """, (twenty_four_hours_ago))
        risk_users_count = cur.rowcount

        return {"logs": formatted_logs, "risk_users_count": risk_users_count}
    except Exception as e:
        print(f"❌  Audit Error: {e}")
        return {"logs": [], "risk_users_count": 0}
    finally:
        if conn: conn.close()


# 导出名单
@router.get("/admin/export-blacklist")
def export_blacklist():
    conn = get_conn()
    try:
        cur = conn.cursor()
        twenty_four_hours_ago = datetime.now() - timedelta(hours=24)
        query = """
            SELECT u.name, u.major, u.class_name, COUNT(q.id) as attack_count, MAX(q.created_at) as last_attack
            FROM qa_records q 
            LEFT JOIN users u ON q.user_id = u.id
            WHERE q.result_type IN ('security_injection_blocked', 'security_auth_attempt', 'prompt_injection_warning')
            AND q.created_at >= %s
             GROUP BY q.user_id HAVING COUNT(q.id) >= 3
            ORDER BY attack_count DESC
        """
        cur.execute(query, (twenty_four_hours_ago,))
        rows = cur.fetchall()

        if not rows: return {"message": "目前没有高风险用户"}

        output = io.StringIO()
        output.write("姓名,专业班级,累计违规次数,最后攻击时间\n")

        for row in rows:
            last_attack_str = row['last_attack'].strftime("%Y-%m-%d %H:%M:%S")
            major = row['major'] or ''
            cls = row['class_name'] or ''
            full_class = f"{major}{cls}" or "未知"
            name = row['name'] or f"未知用户(ID丢失)"

            output.write(f"{row['name']},{full_class},{row['attack_count']},{last_attack_str}\n")

        return StreamingResponse(
            iter([output.getvalue()]), media_type="text/csv",
            headers={"Content-Disposition": "attachment; filename=risk_users.csv", "Content-Type": "text/csv; charset=utf-8"}
        )
    except Exception as e:
        print(f"❌ Error in export_blacklist: {e}")
        return {"message": "导出失败"}
    finally:
        if conn: conn.close()



@router.get("/api/user_info/{user_id}")
def get_single_user_info(user_id: int):
    conn = get_conn()
    try:
        cur = conn.cursor()
        cur.execute("SELECT name, grade, major FROM users WHERE id=%s", (user_id,))
        return cur.fetchone()
    finally:
        conn.close()

@router.get("/api/user_history/{user_id}")
def get_user_qa_history(user_id: int):
    conn = get_conn()
    try:
        cur = conn.cursor()
        # 把这个用户的问答记录都查出来
        cur.execute("""
            SELECT user_question, ai_reply, created_at 
            FROM qa_records WHERE user_id=%s ORDER BY id DESC
        """, (user_id,))
        return cur.fetchall()
    finally:
        conn.close()

# 在文件最后打印一条消息，确认文件读完了
print("✅ [DEBUG] admin_api.py loaded successfully!")