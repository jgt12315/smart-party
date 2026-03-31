# Changelog

## [Unreleased] - 2024-05-20

### Added
- **Knowledge Base Enhancement**: Added support for `similar_questions` field to improve AI retrieval accuracy.
  - Updated `knowledge_base` table schema.
  - Updated `POST /admin/add` and `POST /admin/update` APIs to accept `similar_questions` parameter.
  - Updated `db.py` to handle the new field in database operations.
- **Profile Modification Audit Flow**: Added user-side application history page and admin-side information modification audit page.
  - Added paginated user application history, pending withdrawal, reason and attachment persistence.
  - Added admin filter conditions for nickname, phone, application time and review status with Excel export.
  - Added review message queue, sync logs, distributed lock table and 2AM reconciliation task persistence.
- **Student Portrait Module Refactor**: Added an isolated student portrait module for admin and user portrait analysis pages.
  - Added portrait import, scoring, label generation, portrait detail query and user self portrait APIs.
  - Added portrait weight persistence, 30-second scheduled refresh and independent SQL initialization script.
  - Added redesigned Vue pages with cartoon portrait, tag bubbles, score cards and radar chart visualization.
- **Student Portrait Final Optimization**: Added multi-term history support and final dual-end portrait layout optimization.
  - Added `term` field to portrait schema, Excel import column mapping and `student_number + term` historical storage.
  - Added trend series response, Beijing time formatting, admin recent searches and three-column dual-end portrait layout.
  - Added admin weight retention and user-side weight hiding to keep role-based information exposure isolated.
- **Technical Documentation Pack**: Added a system-wide technical documentation deliverable for development, testing, operations and audit alignment.
  - Added a consolidated Markdown technical document covering architecture, frontend, backend, database, deployment, performance, testing and delivery inventory.
  - Added PlantUML architecture and deployment topology source files.
  - Added an Excel attachment summarizing system assets, data dictionary, deployment matrix and QA/performance baselines.

### Fixed
- **Database Initialization**: `qa_system_init.sql` now includes the complete schema with `similar_questions` column.

### Security
- **Input Validation**: Enhanced input sanitization for the new field in `admin_api.py`.
