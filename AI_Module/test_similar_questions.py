import unittest
from backend.db import get_conn, add_knowledge, get_knowledge_list, delete_knowledge

class TestSimilarQuestions(unittest.TestCase):
    def setUp(self):
        # Clean up test data if exists
        self.test_question = "TEST_SQ_QUESTION"
        conn = get_conn()
        cur = conn.cursor()
        cur.execute("DELETE FROM knowledge_base WHERE question=%s", (self.test_question,))
        conn.commit()
        conn.close()

    def test_add_knowledge_with_similar_questions(self):
        # Try to add knowledge with similar_questions
        # This should fail if the function signature is old
        try:
            res = add_knowledge(
                question=self.test_question,
                answer="Test Answer",
                category="Test",
                tags="test",
                source="test",
                similar_questions="SQ1|SQ2"
            )
            self.assertTrue(res, "Failed to add knowledge with similar_questions")
        except TypeError:
            self.fail("add_knowledge function does not accept similar_questions argument")

        # Verify it was saved correctly
        kb_list = get_knowledge_list()
        item = next((k for k in kb_list if k['question'] == self.test_question), None)
        self.assertIsNotNone(item, "Added item not found")
        
        # Check if similar_questions field exists in result and is correct
        if 'similar_questions' not in item:
            self.fail("similar_questions field missing in database record")
            
        self.assertEqual(item['similar_questions'], "SQ1|SQ2")

    def tearDown(self):
        # Clean up
        conn = get_conn()
        cur = conn.cursor()
        cur.execute("DELETE FROM knowledge_base WHERE question=%s", (self.test_question,))
        conn.commit()
        conn.close()

if __name__ == '__main__':
    unittest.main()
