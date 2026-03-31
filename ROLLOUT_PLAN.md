# Production Rollout Plan

## Phase 1: Pre-Deployment (Staging)
1.  **Backup Database**: Run `mysqldump` to backup the `party_db`.
2.  **Pull Latest Code**: Ensure `AI_Module` and `init-sql` are updated.
3.  **Run Tests**: Execute `python test_similar_questions.py` in the AI container.

## Phase 2: Database Migration (Blue/Green)
1.  **Execute Migration SQL**:
    ```sql
    ALTER TABLE knowledge_base ADD COLUMN similar_questions TEXT DEFAULT NULL COMMENT '问题的多种问法，用|分隔';
    ```
    *Note: If deploying from scratch, the new `init-sql` script handles this automatically.*

## Phase 3: Service Update (Rolling Update)
1.  **Restart AI Service**:
    ```bash
    docker-compose restart ai-service
    ```
2.  **Health Check**: Verify `GET /admin/list` returns the new field structure.

## Phase 4: Monitoring (Gray Release)
1.  **Monitor Logs**: Check `docker logs smart-party-ai` for any SQL errors.
2.  **User Feedback**: Watch for reports of "AI answer irrelevant" (should decrease).
3.  **Performance**: Monitor DB latency on `knowledge_base` queries.

## Rollback Plan
If critical errors occur:
1.  **Revert Code**: Restore previous `admin_api.py` and `db.py`.
2.  **Revert DB**:
    ```sql
    ALTER TABLE knowledge_base DROP COLUMN similar_questions;
    ```
3.  **Restart Service**.
