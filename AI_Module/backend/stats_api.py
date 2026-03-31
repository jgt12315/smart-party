import pymysql
from fastapi import APIRouter

from db import get_conn

router = APIRouter()


@router.get("/api/stats")
def get_dashboard_stats():
    conn = get_conn()
    try:
        cur = conn.cursor(pymysql.cursors.DictCursor)

        # 1. 基础计数
        cur.execute("SELECT COUNT(*) as c FROM knowledge_base")
        kb_count = cur.fetchone()['c']
        cur.execute("SELECT COUNT(*) as c FROM qa_records")
        total_ask = cur.fetchone()['c']

        # 2. 全体热门
        sql_global_hot = """
            SELECT matched_question, COUNT(*) as count 
            FROM qa_records WHERE matched_question IS NOT NULL 
            GROUP BY matched_question ORDER BY count DESC LIMIT 5
        """
        cur.execute(sql_global_hot)
        global_hot = cur.fetchall()

        # 3. 各年级提问总数 (给扇形图)
        # 修正：直接使用 users 表的 grade 字段，确保数据一致性
        sql_grade_count = """
            SELECT grade, COUNT(*) as count
            FROM qa_records q JOIN users u ON q.user_id = u.id
            WHERE u.grade IS NOT NULL AND u.grade != ''
            GROUP BY u.grade
        """
        cur.execute(sql_grade_count)
        grade_counts = cur.fetchall()

        # 4. 【关键修复】分年级热门问题
        # 先查出所有年级
        cur.execute("""
            SELECT DISTINCT grade 
            FROM users 
            WHERE grade IS NOT NULL AND grade != ''
        """)
        grades = set([row['grade'] for row in cur.fetchall()]) # 使用 set 去重

        grade_hot_map = {}
        # 对每个年级，单独执行一次查询 (这样逻辑最清晰，不会串数据)
        for grade in grades:
            sql_grade_hot_item = """
                SELECT q.matched_question, COUNT(*) as count
                FROM qa_records q JOIN users u ON q.user_id = u.id
                WHERE u.grade = %s AND q.matched_question IS NOT NULL
                GROUP BY q.matched_question
                ORDER BY count DESC
                LIMIT 5
            """
            cur.execute(sql_grade_hot_item, (grade,))

            hot_questions_for_grade = cur.fetchall()

            # 只有当这个年级真的有提问时，才加入到结果中
            if hot_questions_for_grade:
                grade_hot_map[grade] = hot_questions_for_grade

        return {
            "kb_count": kb_count,
            "total_ask": total_ask,
            "global_hot": global_hot,
            "grade_counts": grade_counts,
            "grade_hot_map": grade_hot_map  # 返回修正后的数据
        }
    except Exception as e:
        print(f"统计报错: {e}")
        return {}
    finally:
        conn.close()