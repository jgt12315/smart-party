# 1. CSV 文件路径
import os
from datetime import datetime

import pandas as pd
import pymysql

current_dir = os.path.dirname(os.path.abspath(__file__))
CSV_PATH = os.path.join(current_dir, "..", "database", "processed_data", "party_building_knowledge_cleaned.csv")

#  2. MySQL 连接信息
DB_CONFIG = {
    "host": "localhost",
    "user": "root",
    "password": "",
    "database": "party_building_ai",
    "charset": "utf8mb4"
}

def import_csv_to_mysql():
    # 1. 读取 CSV（强制 UTF-8）
    df = pd.read_csv(CSV_PATH, encoding="utf-8")

    # 2. 连接数据库
    conn = pymysql.connect(**DB_CONFIG)
    cursor = conn.cursor()

    # 3. 插入 SQL
    sql = """
    INSERT INTO knowledge_base
    (id, question, answer, category, tags, source, created_at, similar_questions)
    VALUES (%s, %s, %s, %s, %s, %s, %s, %s)
    """

    # 4. 逐行插入
    for _, row in df.iterrows():
        cursor.execute(sql, (
            int(row["id"]),
            row["question"],
            row["answer"],
            row.get("category", None),
            row.get("tags", None),
            row.get("source", None),
            datetime.now(),
            row.get("similar_questions", None)
        ))

    conn.commit()
    cursor.close()
    conn.close()

    print("✅ knowledge_base 数据导入完成")

if __name__ == "__main__":
    import_csv_to_mysql()
