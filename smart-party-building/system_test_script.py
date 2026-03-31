import requests
import json
import time
import random
import datetime
import os

# Configuration
BASE_URL = "http://localhost:8080/api"
AI_URL = "http://localhost:8000"
REPORT_FILE = "system_test_report.md"

# Test Data
TEST_USERS = [
    {"username": "20221003183", "password": "123456", "role": "USER", "name": "蒋国添"}, # Existing user
    {"username": "admin", "password": "123456", "role": "ADMIN", "name": "Admin"},
    {"username": "20221009999", "password": "Password123", "role": "USER", "name": "测试一"}, # Valid ID (11 digits) & Strong Password
    {"username": "20221008888", "password": "Password123", "role": "USER", "name": "测试二"}, # Valid ID (11 digits) & Strong Password
]

# Report Content
report_content = []

def log(message, level="INFO"):
    timestamp = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    entry = f"[{timestamp}] [{level}] {message}"
    print(entry)
    report_content.append(entry)

def append_section(title):
    report_content.append(f"\n## {title}\n")

def save_report():
    with open(REPORT_FILE, "w", encoding="utf-8") as f:
        f.write("# System Test Report\n\n")
        f.write("Generated on: " + datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S") + "\n\n")
        f.write("\n".join(report_content))
    print(f"Report saved to {REPORT_FILE}")

# --- Test Functions ---

def test_auth():
    append_section("1. Authentication Module Test")
    tokens = {}
    
    # 1. Register New Users
    for user in TEST_USERS[2:]:
        log(f"Registering user: {user['username']}...")
        try:
            payload = {
                "studentId": user['username'],
                "name": user['name'],
                "major": "计算机",
                "className": "2201",
                "password": user['password'],
                "confirm": user['password']
            }
            # Check if exists first to avoid conflict in re-runs
            check = requests.get(f"{BASE_URL}/auth/exists?studentId={user['username']}")
            if check.json().get("exists"):
                 log(f"User {user['username']} already exists, skipping registration.", "WARN")
            else:
                resp = requests.post(f"{BASE_URL}/auth/register", json=payload)
                if resp.status_code == 200:
                    log(f"Registration successful for {user['username']}", "SUCCESS")
                else:
                    log(f"Registration failed for {user['username']}: {resp.text}", "ERROR")
        except Exception as e:
            log(f"Registration exception: {e}", "ERROR")

    # 2. Login All Users
    for user in TEST_USERS:
        log(f"Logging in user: {user['username']}...")
        try:
            resp = requests.post(f"{BASE_URL}/auth/login", json={"username": user['username'], "password": user['password']})
            if resp.status_code == 200:
                data = resp.json()
                tokens[user['username']] = data['token']
                user['id'] = data['userId'] # Store ID for later
                log(f"Login successful for {user['username']}. Token received.", "SUCCESS")
            else:
                log(f"Login failed for {user['username']}: {resp.status_code}", "ERROR")
        except Exception as e:
            log(f"Login exception: {e}", "ERROR")
            
    return tokens

def test_user_features(tokens):
    append_section("2. User Features Test (Student)")
    # Use any available user token if specific student fails
    student_token = tokens.get("20221003183") or tokens.get("20221009999")
    if not student_token:
        log("Skipping user features test due to missing token.", "WARN")
        return

    headers = {"Authorization": f"Bearer {student_token}"}

    # 1. Get Profile
    log("Testing: Get User Profile")
    try:
        resp = requests.get(f"{BASE_URL}/profile/me", headers=headers)
        if resp.status_code == 200:
            log(f"Profile retrieved: {resp.json().get('name')}", "SUCCESS")
        else:
            log(f"Get profile failed: {resp.status_code}", "ERROR")
    except Exception as e:
        log(f"Profile exception: {e}", "ERROR")

    # 2. Growth Data (Mock generation if empty is handled by backend now)
    log("Testing: Get Growth Data")
    try:
        resp = requests.get(f"{BASE_URL}/growth/user/3", headers=headers) # Assuming ID 3 for 20221003183
        if resp.status_code == 200:
            data = resp.json()
            log(f"Growth records found: {len(data)}", "SUCCESS")
        else:
            log(f"Get growth data failed: {resp.status_code}", "ERROR")
    except Exception as e:
        log(f"Growth exception: {e}", "ERROR")

    # 3. AI Chat
    log("Testing: AI Chat (Smart Q&A)")
    try:
        q = "入党流程是什么？"
        log(f"Asking AI: {q}")
        resp = requests.post(f"{BASE_URL}/ai/ask", json={"question": q}, headers=headers)
        if resp.status_code == 200:
            ans = resp.json().get('answer')
            log(f"AI Answer received (Length: {len(ans)})", "SUCCESS")
        else:
            log(f"AI Chat failed: {resp.status_code}", "ERROR")
    except Exception as e:
        log(f"AI Chat exception: {e}", "ERROR")

def test_admin_features(tokens):
    append_section("3. Admin Features Test")
    admin_token = tokens.get("admin")
    if not admin_token:
        log("Skipping admin features test due to missing token.", "WARN")
        return

    headers = {"Authorization": f"Bearer {admin_token}"}

    # 1. User Management - List Users
    log("Testing: List Users")
    try:
        resp = requests.get(f"{BASE_URL}/admin/users?page=1&size=5", headers=headers)
        if resp.status_code == 200:
            data = resp.json()
            log(f"User list retrieved. Total users: {data.get('total')}", "SUCCESS")
        else:
            log(f"List users failed: {resp.status_code}", "ERROR")
    except Exception as e:
        log(f"List users exception: {e}", "ERROR")

    # 2. Material Audit - List Pending
    log("Testing: List Pending Materials")
    try:
        resp = requests.get(f"{BASE_URL}/materials/pending", headers=headers)
        if resp.status_code == 200:
            data = resp.json()
            log(f"Pending materials count: {len(data)}", "SUCCESS")
        else:
            log(f"List pending materials failed: {resp.status_code}", "ERROR")
    except Exception as e:
        log(f"List pending exception: {e}", "ERROR")

    # 3. AI Stats
    log("Testing: Get AI Statistics")
    try:
        resp = requests.get(f"{BASE_URL}/admin/ai/stats", headers=headers)
        if resp.status_code == 200:
            data = resp.json()
            log(f"AI Stats retrieved. Knowledge count: {data.get('kb_count')}", "SUCCESS")
        else:
            log(f"Get AI stats failed: {resp.status_code}", "ERROR")
    except Exception as e:
        log(f"AI Stats exception: {e}", "ERROR")

def test_file_upload(tokens):
    append_section("4. Material Upload & Detection Test")
    student_token = tokens.get("20221003183") or tokens.get("20221009999")
    if not student_token: return

    headers = {"Authorization": f"Bearer {student_token}"}
    
    # Create a dummy file
    filename = "test_upload_doc.txt"
    with open(filename, "w", encoding="utf-8") as f:
        f.write("敬爱的党组织：我志愿加入中国共产党...")
    
    log(f"Uploading file: {filename}")
    try:
        files = {'file': (filename, open(filename, 'rb'), 'text/plain')}
        data = {'type': '入党申请书'}
        resp = requests.post(f"{BASE_URL}/materials/upload", headers=headers, files=files, data=data)
        
        if resp.status_code == 200:
            res_data = resp.json()
            log(f"Upload successful. ID: {res_data.get('id')}", "SUCCESS")
            # Wait for Async AI Detection
            log("Waiting 5s for AI detection...", "INFO")
            time.sleep(5)
        else:
            log(f"Upload failed: {resp.text}", "ERROR")
            
    except Exception as e:
        log(f"Upload exception: {e}", "ERROR")
    finally:
        if os.path.exists(filename):
            os.remove(filename)

def run_full_test():
    log("=== Starting System-Wide Test ===")
    
    # 1. Auth
    tokens = test_auth()
    
    if not tokens:
        log("Critical: No tokens obtained. Aborting.", "ERROR")
        save_report()
        return

    # 2. User Features
    test_user_features(tokens)

    # 3. Admin Features
    test_admin_features(tokens)

    # 4. File Upload & AI
    test_file_upload(tokens)

    log("=== Test Completed ===")
    save_report()

if __name__ == "__main__":
    run_full_test()
