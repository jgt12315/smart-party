import unittest
from unittest.mock import patch, MagicMock
import sys
import os

# Add backend to path
sys.path.append(os.path.dirname(os.path.abspath(__file__)))

from backend.db import delete_knowledge

class TestDeleteComprehensive(unittest.TestCase):
    
    @patch('backend.db.get_conn')
    def test_delete_success(self, mock_get_conn):
        """Test normal deletion success"""
        mock_conn = MagicMock()
        mock_cursor = MagicMock()
        mock_get_conn.return_value = mock_conn
        mock_conn.cursor.return_value = mock_cursor
        
        # Execute
        result = delete_knowledge(123)
        
        # Verify
        self.assertTrue(result)
        mock_cursor.execute.assert_called_with("DELETE FROM knowledge_base WHERE id=%s", (123,))
        mock_conn.commit.assert_called_once()
        mock_conn.close.assert_called_once()

    @patch('backend.db.get_conn')
    def test_delete_db_error(self, mock_get_conn):
        """Test database error handling (e.g. Foreign Key constraint)"""
        mock_conn = MagicMock()
        mock_cursor = MagicMock()
        mock_get_conn.return_value = mock_conn
        mock_conn.cursor.return_value = mock_cursor
        
        # Simulate Exception
        mock_cursor.execute.side_effect = Exception("Foreign key constraint fails")
        
        # Execute
        result = delete_knowledge(123)
        
        # Verify
        self.assertFalse(result)
        mock_conn.rollback.assert_called_once()
        mock_conn.close.assert_called_once()

    @patch('backend.db.get_conn')
    def test_delete_idempotent(self, mock_get_conn):
        """Test deleting non-existent record (should still be success/true)"""
        mock_conn = MagicMock()
        mock_cursor = MagicMock()
        mock_get_conn.return_value = mock_conn
        mock_conn.cursor.return_value = mock_cursor
        
        # Execute
        result = delete_knowledge(99999)
        
        # Verify
        self.assertTrue(result)
        mock_cursor.execute.assert_called_with("DELETE FROM knowledge_base WHERE id=%s", (99999,))

if __name__ == '__main__':
    unittest.main()
