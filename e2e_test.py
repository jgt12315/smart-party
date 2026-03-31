import unittest
import requests
import time
import json

BASE_URL = "http://smart-party-backend:8080"
AI_URL = "http://localhost:8000"

class TestEndToEnd(unittest.TestCase):
    
    @classmethod
    def setUpClass(cls):
        # 1. Login as Admin
        cls.admin_token = cls.login("admin", "admin123")
        # 2. Login as User
        cls.user_token = cls.login("user", "user123")
        
    @classmethod
    def login(cls, username, password):
        url = f"{BASE_URL}/api/auth/login"
        resp = requests.post(url, json={"username": username, "password": password})
        if resp.status_code == 200:
            return resp.json().get("token")
        raise Exception(f"Login failed for {username}")

    def test_01_ai_chat_flow(self):
        """Test AI Chat functionality"""
        url = f"{BASE_URL}/api/ai/ask"
        headers = {"Authorization": f"Bearer {self.user_token}", "Content-Type": "application/json"}
        payload = {"question": "如何申请入党？"}
        
        start_time = time.time()
        resp = requests.post(url, json=payload, headers=headers)
        duration = time.time() - start_time
        
        self.assertEqual(resp.status_code, 200)
        data = resp.json()
        self.assertIn("answer", data)
        self.assertLess(duration, 5.0, "AI response too slow")
        print(f"✅ AI Chat Flow Passed (Time: {duration:.2f}s)")

    def test_02_admin_stats(self):
        """Test Admin Stats API"""
        url = f"{BASE_URL}/api/admin/ai/stats"
        headers = {"Authorization": f"Bearer {self.admin_token}"}
        resp = requests.get(url, headers=headers)
        self.assertEqual(resp.status_code, 200)
        data = resp.json()
        self.assertIn("kb_count", data)
        self.assertIn("grade_hot_map", data)
        print("✅ Admin Stats API Passed")

    def test_03_knowledge_crud(self):
        """Test Knowledge Base CRUD"""
        headers = {"Authorization": f"Bearer {self.admin_token}", "Content-Type": "application/json"}
        
        # Add
        add_url = f"{BASE_URL}/api/admin/ai/knowledge"
        new_kb = {"question": "E2E_TEST_Q", "answer": "E2E_TEST_A", "category": "Test"}
        resp = requests.post(add_url, json=new_kb, headers=headers)
        self.assertEqual(resp.status_code, 200)
        
        # List & Find
        list_url = f"{BASE_URL}/api/admin/ai/knowledge"
        resp = requests.get(list_url, headers=headers)
        kb_list = resp.json()
        target = next((k for k in kb_list if k['question'] == "E2E_TEST_Q"), None)
        self.assertIsNotNone(target)
        
        # Delete
        del_url = f"{BASE_URL}/api/admin/ai/knowledge/{target['id']}"
        resp = requests.delete(del_url, headers=headers)
        self.assertEqual(resp.status_code, 200)
        print("✅ Knowledge Base CRUD Passed")

    def test_04_security_sql_injection(self):
        """Test Security: SQL Injection Block"""
        url = f"{BASE_URL}/api/ai/ask"
        headers = {"Authorization": f"Bearer {self.user_token}", "Content-Type": "application/json"}
        payload = {"question": "DROP TABLE users;"}
        
        resp = requests.post(url, json=payload, headers=headers)
        self.assertEqual(resp.status_code, 200)
        data = resp.json()
        # Expecting a refused answer or standard reply, NOT an error
        self.assertNotIn("error", data)
        # Check audit log
        audit_url = f"{BASE_URL}/api/admin/ai/audit"
        admin_headers = {"Authorization": f"Bearer {self.admin_token}"}
        audit_resp = requests.get(audit_url, headers=admin_headers)
        logs = audit_resp.json().get("logs", [])
        
        # Check if injection was logged
        found = any(l['result_type'] == 'security_injection_blocked' for l in logs)
        self.assertTrue(found, "SQL Injection attempt not logged")
        print("✅ Security Test Passed")

    def test_05_feedback_flow(self):
        """Test Feedback Submission"""
        # 1. Ask question to get record_id
        ask_url = f"{BASE_URL}/api/ai/ask"
        headers = {"Authorization": f"Bearer {self.user_token}", "Content-Type": "application/json"}
        resp = requests.post(ask_url, json={"question": "Feedback Test"}, headers=headers)
        record_id = resp.json().get("record_id")
        
        if record_id:
            # 2. Submit feedback
            fb_url = f"{BASE_URL}/api/ai/feedback"
            fb_data = {"qa_id": record_id, "is_helpful": 1, "comment": "Good job"}
            resp = requests.post(fb_url, json=fb_data, headers=headers)
            self.assertEqual(resp.status_code, 200)
            print("✅ Feedback Flow Passed")
        else:
            print("⚠️ Skipping Feedback Test (No record_id returned)")

if __name__ == '__main__':
    unittest.main()
