# System Test Report

Generated on: 2026-03-16 00:14:35

[2026-03-16 00:14:34] [INFO] === Starting System-Wide Test ===

## 1. Authentication Module Test

[2026-03-16 00:14:34] [INFO] Registering user: 20221009999...
[2026-03-16 00:14:34] [SUCCESS] Registration successful for 20221009999
[2026-03-16 00:14:34] [INFO] Registering user: 20221008888...
[2026-03-16 00:14:34] [SUCCESS] Registration successful for 20221008888
[2026-03-16 00:14:34] [INFO] Logging in user: 20221003183...
[2026-03-16 00:14:34] [ERROR] Login failed for 20221003183: 401
[2026-03-16 00:14:34] [INFO] Logging in user: admin...
[2026-03-16 00:14:34] [ERROR] Login failed for admin: 401
[2026-03-16 00:14:34] [INFO] Logging in user: 20221009999...
[2026-03-16 00:14:34] [SUCCESS] Login successful for 20221009999. Token received.
[2026-03-16 00:14:34] [INFO] Logging in user: 20221008888...
[2026-03-16 00:14:35] [SUCCESS] Login successful for 20221008888. Token received.

## 2. User Features Test (Student)

[2026-03-16 00:14:35] [WARN] Skipping user features test due to missing token.

## 3. Admin Features Test

[2026-03-16 00:14:35] [WARN] Skipping admin features test due to missing token.

## 4. Material Upload & Detection Test

[2026-03-16 00:14:35] [INFO] === Test Completed ===