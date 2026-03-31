import pymysql
import os

# Configuration
DB_CONFIG = {
    'host': 'localhost',
    'user': 'root',
    'password': 'root123456', 
    'database': 'party_db',
    'charset': 'utf8mb4',
    'cursorclass': pymysql.cursors.DictCursor
}

def run_seed():
    try:
        conn = pymysql.connect(**DB_CONFIG)
        cursor = conn.cursor()
        
        with open('seed_test_stats.sql', 'r', encoding='utf-8') as f:
            sql_content = f.read()
            
        statements = sql_content.split(';')
        for stmt in statements:
            if stmt.strip():
                try:
                    cursor.execute(stmt)
                    print(f"Executed: {stmt[:50]}...")
                except Exception as e:
                    print(f"Error executing statement: {e}")
        
        conn.commit()
        print("✅ Seed data inserted successfully.")
    except Exception as e:
        print(f"❌ Database error: {e}")
    finally:
        if 'conn' in locals() and conn.open:
            conn.close()

if __name__ == "__main__":
    run_seed()
