
import sys
import os
import unittest
from unittest.mock import MagicMock, patch

# Add backend to path
sys.path.append(os.path.join(os.path.dirname(__file__), '../backend'))

# Mock db module before importing app
sys.modules['db'] = MagicMock()
sys.modules['db'].unified_log_insert = MagicMock(return_value=1)
sys.modules['db'].insert_feedback = MagicMock(return_value=True)
sys.modules['db'].get_user_history = MagicMock(return_value=["history1"])
sys.modules['db'].get_user_info = MagicMock(return_value={"name": "Test User", "grade": "2022", "major": "CS", "politic": "党员"})

# Mock retriever
sys.modules['retriever'] = MagicMock()
sys.modules['retriever'].search = MagicMock(return_value=([], [])) # Default empty search

# Mock generator
sys.modules['generator'] = MagicMock()
sys.modules['generator'].llm_fallback = MagicMock(return_value={"answer": "Mock Answer", "source": "Mock Source"})
sys.modules['generator'].generate_recommendation = MagicMock(return_value="Mock Recommendation")

# Mock security
sys.modules['security'] = MagicMock()
sys.modules['security'].analyze_threat = MagicMock(return_value="SAFE")
sys.modules['security'].mask_pii = MagicMock(side_effect=lambda x: x)

from app import app
from fastapi.testclient import TestClient

client = TestClient(app)

class TestAiApp(unittest.TestCase):

    def test_ask_endpoint(self):
        response = client.post("/ask", json={"user_id": 1, "question": "Test Question"})
        self.assertEqual(response.status_code, 200)
        data = response.json()
        self.assertEqual(data["answer"], "Mock Answer")
        self.assertEqual(data["source"], "Mock Source")

    def test_feedback_endpoint(self):
        response = client.post("/feedback", json={"qa_id": 1, "is_helpful": 1, "comment": "Good"})
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.json()["status"], "success")

    def test_recommend_endpoint(self):
        response = client.post("/recommend", json={"user_id": 1})
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.json()["content"], "Mock Recommendation")

if __name__ == '__main__':
    unittest.main()
