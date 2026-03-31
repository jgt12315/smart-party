import os

import pymysql

# 数据库配置
DB_HOST = os.getenv('DB_HOST', 'localhost')
DB_USER = os.getenv('DB_USER', 'root')
DB_PASS = os.getenv('DB_PASS', '')
DB_NAME = os.getenv('DB_NAME', 'party_building_ai')

def get_conn():
    return pymysql.connect(
        host=DB_HOST,
        user=DB_USER,
        password=DB_PASS,
        database=DB_NAME,
        charset='utf8mb4',
        cursorclass=pymysql.cursors.DictCursor
    )

# 1. 获取知识库
def load_kb():
    conn = get_conn()
    cur = conn.cursor()
    cur.execute("SELECT id, question, answer FROM knowledge_base")
    data = cur.fetchall()
    conn.close()
    return data

# 2. 插入问答日志
def unified_log_insert(user_id, user_question, matched_question, score, result_type, sensitive_flag, ai_reply):
    conn = get_conn()
    try:
        cur = conn.cursor()
        sql = """
            INSERT INTO qa_records 
            (user_id, user_question, matched_question, score, created_at, result_type, sensitive_flag, ai_reply) 
            VALUES (%s, %s, %s, %s, NOW(), %s, %s, %s)
        """
        cur.execute(sql, (user_id, user_question, matched_question, score, result_type, sensitive_flag, ai_reply))
        conn.commit()
        return cur.lastrowid
    except Exception as e:
        print(f"❌ 统一日志插入失败: {e}")
        conn.rollback()
        return None
    finally:
        conn.close()

# 3. 插入用户反馈
def insert_feedback(qa_id, is_helpful, comment):
    conn = get_conn()
    try:
        cur = conn.cursor()
        # 字段名必须和数据库里的一样
        sql = """
            INSERT INTO user_feedback 
            (qa_id, is_helpful, comment, created_at) 
            VALUES (%s, %s, %s, NOW())
        """
        cur.execute(sql, (qa_id, is_helpful, comment))
        conn.commit()
        return True
    except Exception as e:
        print(f"❌ 反馈插入失败: {e}")
        conn.rollback()
        return False
    finally:
        conn.close()

# 4. 获取用户最近提问历史（给AI推荐用）
def get_user_history(user_id, limit=5):
    conn = get_conn()
    try:
        cur = conn.cursor()
        sql = "SELECT user_question FROM qa_records WHERE user_id = %s ORDER BY id DESC LIMIT %s"
        cur.execute(sql, (user_id, limit))
        return [row['user_question'] for row in cur.fetchall()]
    finally:
        conn.close()

# 5. 获取用户信息（给AI推荐用）
def get_user_info(user_id):
    conn = get_conn()
    try:
        cur = conn.cursor()
        sql = "SELECT name, grade, major, politic FROM users WHERE id=%s"
        cur.execute(sql, (user_id,))
        return cur.fetchone()
    finally:
        conn.close()


# 6. 管理员: 获取列表
def get_knowledge_list():
    conn = get_conn()
    cur = conn.cursor()
    cur.execute("SELECT * FROM knowledge_base ORDER BY id ASC")
    data = cur.fetchall()
    conn.close()
    return data

# 7. 管理员: 新增
def add_knowledge(question, answer, category, tags, source, similar_questions):
    conn = get_conn()
    try:
        cur = conn.cursor()
        sql = "INSERT INTO knowledge_base (question, answer, category, tags, source, similar_questions) VALUES (%s, %s, %s, %s, %s, %s)"
        cur.execute(sql, (question, answer, category, tags, source, similar_questions))
        conn.commit()
        return True
    except Exception as e:
        print(f"新增失败: {e}")
        return False
    finally:
        conn.close()

# 8. 管理员: 修改
def update_knowledge(kid, question, answer, category, tags, source, similar_questions):
    conn = get_conn()
    try:
        cur = conn.cursor()
        sql = "UPDATE knowledge_base SET question=%s, answer=%s, category=%s, tags=%s, source=%s, similar_questions=%s WHERE id=%s"
        cur.execute(sql, (question, answer, category, tags, source, similar_questions, kid))
        conn.commit()
        return True
    except Exception as e:
        print(f"修改失败: {e}")
        return False
    finally:
        conn.close()

# 9. 管理员: 删除 (带ID重排)
def delete_knowledge(kid):
    conn = get_conn()
    try:
        cur = conn.cursor()
        cur.execute("DELETE FROM knowledge_base WHERE id=%s", (kid,))
        
        # 优化逻辑：重置自增ID指针到当前最大ID+1
        # 这不会修改现有数据的ID（避免死锁和外键问题），但会回收被删除的末尾ID
        cur.execute("ALTER TABLE knowledge_base AUTO_INCREMENT = 1")
        
        conn.commit()
        return True
    except Exception as e:
        print(f"删除失败: {e}")
        conn.rollback()
        return False
    finally:
        conn.close()

# 10. 管理员: 挖掘遗漏 （推荐添加）
def get_missed_questions():
    conn = get_conn()
    try:
        cur = conn.cursor()
        # 逻辑：找出分数低于 0.6 (未命中) 的问题，按提问次数排名
        sql = """
            SELECT user_question, COUNT(*) as count 
            FROM qa_records 
            WHERE score < 0.6 
            GROUP BY user_question 
            ORDER BY count DESC 
            LIMIT 5
        """
        cur.execute(sql)
        return cur.fetchall()
    finally:
        conn.close()
