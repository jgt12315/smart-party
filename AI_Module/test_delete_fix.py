import os
import pymysql
import unittest
import sys

# 设置环境变量，模拟本地连接
os.environ['DB_HOST'] = 'localhost'
os.environ['DB_USER'] = 'root'
os.environ['DB_PASS'] = 'root123456'
os.environ['DB_NAME'] = 'party_db'

# 确保能导入 backend 模块
sys.path.append(os.path.join(os.path.dirname(__file__)))

try:
    from backend.db import get_conn, add_knowledge, delete_knowledge, get_knowledge_list
except ImportError:
    print("❌ 无法导入 backend 模块，请检查运行路径")
    sys.exit(1)

class TestDeleteFix(unittest.TestCase):
    def setUp(self):
        # 1. 确保数据库连接正常
        try:
            conn = get_conn()
            conn.close()
        except Exception as e:
            self.fail(f"无法连接数据库: {e}")

        # 2. 添加一条测试数据
        self.test_q = "TEST_DELETE_FIX_Q"
        # 先清理旧数据
        conn = get_conn()
        cur = conn.cursor()
        cur.execute("DELETE FROM knowledge_base WHERE question=%s", (self.test_q,))
        conn.commit()
        conn.close()

        print("Adding test data...")
        add_knowledge(self.test_q, "Answer", "Cat", "Tag", "Source", "Sim")
        
        # 获取 ID
        kb = get_knowledge_list()
        try:
            self.target_id = next(item['id'] for item in kb if item['question'] == self.test_q)
            print(f"✅ Created test item with ID: {self.target_id}")
        except StopIteration:
            self.fail("Failed to add test item")

    def test_delete_success(self):
        # 3. 尝试删除
        print(f"Attempting to delete ID: {self.target_id}")
        result = delete_knowledge(self.target_id)
        
        # 4. 验证函数返回值
        self.assertTrue(result, "Delete function returned False")
        
        # 5. 验证数据库状态
        kb = get_knowledge_list()
        found = any(item['id'] == self.target_id for item in kb)
        self.assertFalse(found, "Item still exists in database after deletion")
        print("✅ Delete verified successfully")

    def tearDown(self):
        # 清理
        conn = get_conn()
        cur = conn.cursor()
        cur.execute("DELETE FROM knowledge_base WHERE question=%s", (self.test_q,))
        conn.commit()
        conn.close()

if __name__ == '__main__':
    unittest.main()
