import pymysql
import unittest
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

class TestAutoIncrementReset(unittest.TestCase):
    
    def setUp(self):
        self.conn = pymysql.connect(**DB_CONFIG)
        self.cursor = self.conn.cursor()
        
    def test_id_reset(self):
        # 1. Insert a temporary record to get current max ID
        self.cursor.execute("INSERT INTO knowledge_base (question, answer) VALUES ('TEMP_1', 'A')")
        self.conn.commit()
        id_1 = self.cursor.lastrowid
        print(f"Inserted ID: {id_1}")
        
        # 2. Insert another one
        self.cursor.execute("INSERT INTO knowledge_base (question, answer) VALUES ('TEMP_2', 'A')")
        self.conn.commit()
        id_2 = self.cursor.lastrowid
        print(f"Inserted ID: {id_2}")
        
        # 3. Delete the last one (ID_2) AND execute reset command manually (simulating the app logic)
        self.cursor.execute("DELETE FROM knowledge_base WHERE id=%s", (id_2,))
        self.cursor.execute("ALTER TABLE knowledge_base AUTO_INCREMENT = 1") # The key logic
        self.conn.commit()
        print(f"Deleted ID: {id_2} and reset AutoInc")
        
        # 4. Insert new record, expect it to reuse ID_2 or be ID_2
        self.cursor.execute("INSERT INTO knowledge_base (question, answer) VALUES ('TEMP_3', 'A')")
        self.conn.commit()
        id_3 = self.cursor.lastrowid
        print(f"New Inserted ID: {id_3}")
        
        # Verification: id_3 should be equal to id_2 (because id_2 was deleted and was the max)
        # Or at least, id_3 should not be id_2 + 1 if the reset worked.
        
        # Clean up
        self.cursor.execute("DELETE FROM knowledge_base WHERE id IN (%s, %s)", (id_1, id_3))
        self.cursor.execute("ALTER TABLE knowledge_base AUTO_INCREMENT = 1")
        self.conn.commit()
        
        self.assertEqual(id_3, id_2, f"ID Auto Increment did not reset. Expected {id_2}, got {id_3}")

    def tearDown(self):
        if self.conn.open:
            self.conn.close()

if __name__ == "__main__":
    unittest.main()
