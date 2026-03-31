import pymysql
from db import get_conn

def check_schema():
    conn = get_conn()
    try:
        cur = conn.cursor()
        cur.execute("DESCRIBE users")
        columns = cur.fetchall()
        print("Users table columns:")
        for col in columns:
            print(col)
    finally:
        conn.close()

if __name__ == "__main__":
    check_schema()
