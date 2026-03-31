import pymysql
import os

# DB Configuration
DB_CONFIG = {
    'host': 'localhost',
    'user': 'root',
    'password': 'root123456', 
    'database': 'party_db',
    'charset': 'utf8mb4',
    'cursorclass': pymysql.cursors.DictCursor
}

def manual_delete():
    ids_to_delete = [50, 51, 52, 53]
    
    try:
        conn = pymysql.connect(**DB_CONFIG)
        cursor = conn.cursor()
        
        print(f"Connecting to database to delete IDs: {ids_to_delete}")
        
        # Check existence before delete
        format_strings = ','.join(['%s'] * len(ids_to_delete))
        cursor.execute(f"SELECT id, question FROM knowledge_base WHERE id IN ({format_strings})", ids_to_delete)
        rows = cursor.fetchall()
        print(f"Found {len(rows)} records to delete: {rows}")
        
        if not rows:
            print("No records found with these IDs.")
            return

        # Delete
        cursor.execute(f"DELETE FROM knowledge_base WHERE id IN ({format_strings})", ids_to_delete)
        conn.commit()
        print(f"✅ Successfully deleted {cursor.rowcount} records.")
        
    except Exception as e:
        print(f"❌ Database error: {e}")
    finally:
        if 'conn' in locals() and conn.open:
            conn.close()

if __name__ == "__main__":
    manual_delete()
