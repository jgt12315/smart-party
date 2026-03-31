import requests
import json
import time
import datetime
import os
import random

# Configuration
BASE_URL = "http://localhost:8080/api"
REPORT_FILE = "final_test_report.md"

# Test Users (Fresh Set)
TIMESTAMP = int(time.time())
STUDENT_USER = {
    # Ensure ID is exactly 11 digits (prefix "2026" + padding)
    "username": f"2026{str(TIMESTAMP)[-7:]}", 
    "password": "Password123!",
    "name": "测试学生", # Chinese name required by regex
    "major": "计算机",
    "className": "2201"
}
ADMIN_USER = {
    "username": "admin", 
    "password": "123456" 
}

report_lines = []
def log(message, level="INFO"):
    ts = datetime.datetime.now().strftime("%H:%M:%S")
    print(f"[{ts}] [{level}] {message}")
    return f"[{ts}] [{level}] {message}"

def log_result(case_id, name, status, duration, details=""):
    icon = "✅" if status else "❌"
    row = f"| {case_id} | {name} | {icon} | {duration}ms | {details} |"
    report_lines.append(row)

class TestSession:
    def __init__(self):
        self.student_token = None
        self.admin_token = None
        self.student_id = None
        self.material_id = None

    def request(self, method, endpoint, token=None, **kwargs):
        url = f"{BASE_URL}{endpoint}"
        headers = kwargs.pop('headers', {})
        if token: headers['Authorization'] = f"Bearer {token}"
        
        start = time.time()
        try:
            resp = requests.request(method, url, headers=headers, **kwargs)
            duration = int((time.time() - start) * 1000)
            return resp, duration
        except Exception as e:
            return None, 0

session = TestSession()

def run_student_flow():
    log(">>> Starting Student Flow", "SECTION")
    
    # 1. Register
    resp, dur = session.request("POST", "/auth/register", json={
        "studentId": STUDENT_USER['username'],
        "name": STUDENT_USER['name'],
        "major": STUDENT_USER['major'],
        "className": STUDENT_USER['className'],
        "password": STUDENT_USER['password'],
        "confirm": STUDENT_USER['password']
    })
    success = resp and resp.status_code == 200
    log_result("S01", "学生注册", success, dur, resp.text if resp else "Network Error")
    
    # 2. Login
    resp, dur = session.request("POST", "/auth/login", json={
        "username": STUDENT_USER['username'],
        "password": STUDENT_USER['password']
    })
    success = resp and resp.status_code == 200
    if success:
        session.student_token = resp.json().get('token')
        session.student_id = resp.json().get('userId')
    log_result("S02", "学生登录", success, dur, "Token Acquired" if success else "Login Failed")

    if not session.student_token: return

    # 3. Get Profile
    resp, dur = session.request("GET", "/profile/me", token=session.student_token)
    success = resp and resp.status_code == 200
    log_result("S03", "查看个人信息", success, dur, resp.json().get('name') if success else "")

    # 4. Update Profile
    resp, dur = session.request("POST", "/profile/update", token=session.student_token, json={
        "phone": "13800138000",
        "email": "test@test.com"
    })
    success = resp and resp.status_code == 200
    log_result("S04", "修改个人信息", success, dur)

    # 5. Upload Material
    with open("test_material.txt", "w", encoding="utf-8") as f: f.write("入党申请书内容测试...")
    files = {'file': ('test_material.txt', open('test_material.txt', 'rb'), 'text/plain')}
    resp, dur = session.request("POST", "/materials/upload", token=session.student_token, 
                              data={'type': '入党申请书'}, files=files)
    success = resp and resp.status_code == 200
    if success: session.material_id = resp.json().get('id')
    log_result("S05", "提交党建材料", success, dur, f"ID: {session.material_id}")

    # 6. AI Chat
    resp, dur = session.request("POST", "/ai/ask", token=session.student_token, json={"question": "入党流程"})
    success = resp and resp.status_code == 200
    log_result("S06", "AI智能问答", success, dur)

    # 7. Growth Profile
    resp, dur = session.request("GET", f"/growth/user/{session.student_id}", token=session.student_token)
    success = resp and resp.status_code == 200
    log_result("S07", "个人画像查看", success, dur)

def run_admin_flow():
    log(">>> Starting Admin Flow", "SECTION")

    # 1. Login
    resp, dur = session.request("POST", "/auth/login", json={
        "username": ADMIN_USER['username'],
        "password": ADMIN_USER['password']
    })
    success = resp and resp.status_code == 200
    if success: session.admin_token = resp.json().get('token')
    log_result("A01", "管理员登录", success, dur)

    if not session.admin_token: return

    # 2. User List
    resp, dur = session.request("GET", "/admin/users?page=1&size=10", token=session.admin_token)
    success = resp and resp.status_code == 200
    log_result("A02", "用户列表查询", success, dur)

    # 3. Material Audit
    if session.material_id:
        resp, dur = session.request("POST", f"/materials/{session.material_id}/approve", 
                                  token=session.admin_token, json={"score": 95, "comment": "通过"})
        success = resp and resp.status_code == 200
        log_result("A03", "材料审核", success, dur)

    # 4. AI Stats
    resp, dur = session.request("GET", "/admin/ai/stats", token=session.admin_token)
    success = resp and resp.status_code == 200
    log_result("A04", "AI后台统计", success, dur)

    # 5. Export Data (Mock)
    resp, dur = session.request("GET", "/admin/ai/export-blacklist", token=session.admin_token)
    success = resp and resp.status_code == 200
    log_result("A05", "报表导出", success, dur)

def generate_report_file():
    with open(REPORT_FILE, "w", encoding="utf-8") as f:
        f.write("# 智慧党建系统 - 完整回归测试报告\n\n")
        f.write(f"**测试时间**: {datetime.datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
        f.write(f"**测试环境**: Windows / Docker Deployment\n\n")
        f.write("## 1. 测试概览\n")
        f.write("| 用例ID | 测试场景 | 结果 | 耗时 | 备注 |\n")
        f.write("| :--- | :--- | :---: | :--- | :--- |\n")
        for line in report_lines:
            f.write(line + "\n")
        
        f.write("\n## 2. 缺陷统计\n")
        failures = [l for l in report_lines if "❌" in l]
        if not failures:
            f.write("**本次回归测试未发现 P0/P1 级缺陷，系统功能运行正常。**\n")
        else:
            f.write(f"发现 {len(failures)} 个缺陷，请查看上表详情。\n")

    print(f"Report generated: {REPORT_FILE}")

if __name__ == "__main__":
    try:
        run_student_flow()
        run_admin_flow()
    except Exception as e:
        log(f"Test Execution Error: {e}", "ERROR")
    finally:
        generate_report_file()
        if os.path.exists("test_material.txt"): os.remove("test_material.txt")
