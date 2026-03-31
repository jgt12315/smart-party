import unittest
import requests
import pymysql
import os
import time

# Configuration
API_URL = "http://127.0.0.1:8000"  # Python Backend URL (simulating internal call from Java)
DB_CONFIG = {
    'host': 'localhost',
    'user': 'root',
    'password': 'root123456', # Local dev env usually has no password or root/root
    'database': 'party_db',
    'charset': 'utf8mb4',
    'cursorclass': pymysql.cursors.DictCursor
}

# Mocking the Java Backend's role as an Admin
class TestAdminDeleteFlow(unittest.TestCase):
    
    def setUp(self):
        """Prepare test data directly in DB"""
        self.conn = pymysql.connect(**DB_CONFIG)
        self.cursor = self.conn.cursor()
        
        # 1. Clean up potential leftovers
        self.cursor.execute("DELETE FROM knowledge_base WHERE question = 'TEST_DELETE_FLOW_Q'")
        self.conn.commit()
        
        # 2. Insert a test record
        sql = "INSERT INTO knowledge_base (question, answer, category, source) VALUES (%s, %s, %s, %s)"
        self.cursor.execute(sql, ('TEST_DELETE_FLOW_Q', 'Test Answer', 'Test Cat', 'Test Source'))
        self.conn.commit()
        self.test_id = self.cursor.lastrowid
        print(f"\n[Setup] Created test record ID: {self.test_id}")

    def test_delete_knowledge(self):
        """Simulate Admin Delete Request"""
        print(f"[Step 1] Sending DELETE request to {API_URL}/admin/delete/{self.test_id}")
        
        # In the real system: Frontend -> Java (Admin Auth) -> Python
        # Here we simulate: Java -> Python
        try:
            response = requests.delete(f"{API_URL}/admin/delete/{self.test_id}")
            
            # Check Status Code
            print(f"[Step 2] Response Status: {response.status_code}")
            self.assertEqual(response.status_code, 200, f"Expected 200 OK, got {response.status_code}")
            
            # Check Response Body
            data = response.json()
            print(f"[Step 3] Response Body: {data}")
            self.assertTrue(data.get('success'), "Response 'success' field should be True")
            
            # Verify DB
            print("[Step 4] Verifying Database...")
            self.cursor.execute("SELECT * FROM knowledge_base WHERE id = %s", (self.test_id,))
            record = self.cursor.fetchone()
            self.assertIsNone(record, "Record should be deleted from DB")
            print("✅ Database verification passed: Record is gone.")
            
        except requests.exceptions.ConnectionError:
            self.fail("Could not connect to Python backend. Is it running?")

    def tearDown(self):
        """Clean up"""
        if self.conn.open:
            self.cursor.execute("DELETE FROM knowledge_base WHERE question = 'TEST_DELETE_FLOW_Q'")
            self.conn.commit()
            self.conn.close()

if __name__ == "__main__":
    # Ensure we can import backend modules if needed, but here we test via HTTP
    unittest.main()
