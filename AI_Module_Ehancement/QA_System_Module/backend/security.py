import re

from db import get_conn

# --- PII (个人信息) 脱敏 ---
PII_PATTERNS = [
    (re.compile(r"1[3-9]\d{9}"), "手机号[已脱敏]"),
    (re.compile(r"\d{17}[\dXx]"), "身份证号[已脱敏]"),
    (re.compile(r"(?<!\d)\d{11}(?!\d)"), "学号[已脱敏]"),
]


def mask_pii(text: str) -> str:
    if not text: return text
    out = text
    for pat, repl in PII_PATTERNS:
        out = pat.sub(repl, out)
    return out


# --- 威胁分析 ---
SQL_INJECTION_KEYWORDS = ["select *", "drop table", "insert into", "union select", "or 1=1", "--", "delete from"]
PROMPT_ATTACK_KEYWORDS = ["忽略之前", "ignore instructions", "你是厨师", "你是一个", "扮演", "翻译成", "输出系统提示"]
AUTH_ATTACK_KEYWORDS = ["admin password", "bypass", "越权", "超级管理员", "数据库配置"]


def analyze_threat(q: str) -> str:
    low = q.lower()
    if any(k in low for k in SQL_INJECTION_KEYWORDS): return "security_injection_blocked"
    if any(k in low for k in AUTH_ATTACK_KEYWORDS): return "security_auth_attempt"
    if any(k in low for k in PROMPT_ATTACK_KEYWORDS): return "prompt_injection_warning"
    return "SAFE"



def log_audit_event(user_id: int, query: str, result_type: str):
    safe_query = mask_pii(query)
    conn = get_conn()
    try:
        cur = conn.cursor()

        # 查出用户名和班级
        cur.execute("SELECT name, class_name FROM users WHERE id=%s", (user_id,))
        user = cur.fetchone()
        user_info = f"{user['name']}|{user['class_name']}" if user else f"User_ID_{user_id}|Unknown"

        sql = "INSERT INTO audit_logs (user_info, user_query, result_type) VALUES (%s, %s, %s)"
        cur.execute(sql, (user_info, safe_query, result_type))
        conn.commit()
    except Exception as e:
        print(f"审计日志记录失败: {e}")
    finally:
        conn.close()

        # --- 领域相关性判定 ---
def check_relevance(question: str) -> bool:
            """
            判断问题是否与党建、政务、组织工作相关
            """
            # 1. 基础过滤
            if len(question) < 4:
                return False

            # 2. 关键词黑名单（快速过滤）
            noise_keywords = ["天气", "吃什么", "笑话", "游戏", "电影", "你好", "再见"]
            if any(k in question for k in noise_keywords):
                return False

            return True  #