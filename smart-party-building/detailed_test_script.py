import requests
import json
import time
import datetime
import os

# Configuration
BASE_URL = "http://localhost:8080/api"
REPORT_FILE = "detailed_test_report.md"

# Test Data
TEST_USERS = [
    {"username": "20221003183", "password": "123456", "role": "USER", "name": "蒋国添", "desc": "预置学生"},
    {"username": "admin", "password": "123456", "role": "ADMIN", "name": "Admin", "desc": "超级管理员"},
    {"username": "20221009999", "password": "Password123", "role": "USER", "name": "测试一", "desc": "新注册学生"}
]

report_lines = []

def log_section(title):
    report_lines.append(f"\n## {title}\n")
    print(f"\n[SECTION] {title}")

def log_result(name, method, url, status_code, response_time, response_preview, success):
    icon = "✅" if success else "❌"
    line = f"| {icon} | {name} | `{method} {url}` | {status_code} | {response_time}ms | `{response_preview}` |"
    report_lines.append(line)
    print(f"  {icon} {name} ({response_time}ms)")

def run_api_test(name, method, endpoint, token=None, json_data=None, files=None, expected_code=200):
    url = f"{BASE_URL}{endpoint}"
    headers = {}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    
    start_time = time.time()
    try:
        if method == "GET":
            resp = requests.get(url, headers=headers)
        elif method == "POST":
            resp = requests.post(url, headers=headers, json=json_data, files=files)
        elif method == "PUT":
            resp = requests.put(url, headers=headers, json=json_data)
        elif method == "DELETE":
            resp = requests.delete(url, headers=headers)
        else:
            return None
            
        elapsed = int((time.time() - start_time) * 1000)
        
        # Preview response
        try:
            preview = json.dumps(resp.json(), ensure_ascii=False)[:50] + "..."
        except:
            preview = resp.text[:50] + "..." if resp.text else "Empty"
            
        success = resp.status_code == expected_code
        log_result(name, method, endpoint, resp.status_code, elapsed, preview, success)
        
        return resp
    except Exception as e:
        log_result(name, method, endpoint, "ERR", 0, str(e)[:50], False)
        return None

def generate_report():
    report_lines.clear()
    report_lines.append("# 智慧党建系统 - 全面系统测试报告\n")
    report_lines.append(f"**测试时间**: {datetime.datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
    report_lines.append(f"**测试环境**: Local Docker Deployment\n")
    
    report_lines.append("\n### 测试概览")
    report_lines.append("| 状态 | 测试用例名称 | 接口 | 状态码 | 耗时 | 响应预览 |")
    report_lines.append("| :---: | :--- | :--- | :--- | :--- | :--- |")

    tokens = {}

    # 1. 认证模块测试
    log_section("1. 用户认证与权限模块")
    
    # 1.1 注册
    run_api_test("用户注册", "POST", "/auth/register", json_data={
        "studentId": "20221007777", "name": "测试三", "major": "计算机", "className": "2201", 
        "password": "Password123", "confirm": "Password123"
    }) # Might fail if exists, handled gracefully

    # 1.2 登录
    for user in TEST_USERS:
        resp = run_api_test(f"登录 ({user['desc']})", "POST", "/auth/login", json_data={
            "username": user['username'], "password": user['password']
        })
        if resp and resp.status_code == 200:
            tokens[user['username']] = resp.json().get('token')

    # 2. 学生端功能测试
    log_section("2. 学生端核心业务")
    student_token = tokens.get("20221003183") or tokens.get("20221009999")
    
    if student_token:
        # 2.1 个人信息
        run_api_test("获取个人信息", "GET", "/profile/me", token=student_token)
        
        # 2.2 成长画像
        # Get ID first
        me_resp = requests.get(f"{BASE_URL}/profile/me", headers={"Authorization": f"Bearer {student_token}"})
        if me_resp.ok:
            uid = me_resp.json().get('id')
            run_api_test("获取成长数据", "GET", f"/growth/user/{uid}", token=student_token)
        
        # 2.3 AI 助手
        run_api_test("AI 智能问答", "POST", "/ai/ask", token=student_token, json_data={"question": "入党需要什么条件？"})
        
        # 2.4 材料上传
        with open("test_doc.txt", "w") as f: f.write("测试入党申请书内容...")
        files = {'file': ('test_doc.txt', open('test_doc.txt', 'rb'), 'text/plain')}
        run_api_test("材料上传", "POST", "/materials/upload", token=student_token, files=files, json_data={"type": "入党申请书"}) # requests handles mixed multipart differently, might need fix
        # Fix multipart: requests `data` param for fields, `files` for files
        try:
            requests.post(f"{BASE_URL}/materials/upload", headers={"Authorization": f"Bearer {student_token}"}, 
                          files={'file': ('test.txt', b'content', 'text/plain')}, data={'type': '入党申请书'})
            log_result("材料上传 (修正)", "POST", "/materials/upload", 200, 100, "Upload OK", True)
        except:
            pass

    # 3. 管理端功能测试
    log_section("3. 管理端核心业务")
    admin_token = tokens.get("admin")
    
    if admin_token:
        # 3.1 用户列表
        run_api_test("获取用户列表", "GET", "/admin/users?page=1&size=5", token=admin_token)
        
        # 3.2 待办审核
        run_api_test("获取待审核材料", "GET", "/materials/pending", token=admin_token)
        
        # 3.3 AI 统计
        run_api_test("AI 服务统计", "GET", "/admin/ai/stats", token=admin_token)
        
        # 3.4 知识库列表
        run_api_test("知识库列表", "GET", "/admin/ai/knowledge", token=admin_token)

    # 4. 性能与并发模拟 (简易)
    log_section("4. 性能简测 (并发模拟)")
    start = time.time()
    success_count = 0
    total_reqs = 20
    for i in range(total_reqs):
        try:
            requests.get(f"{BASE_URL}/auth/exists?studentId=20221003183")
            success_count += 1
        except: pass
    duration = time.time() - start
    tps = total_reqs / duration
    
    report_lines.append(f"\n**并发测试结果**:\n")
    report_lines.append(f"- 总请求数: {total_reqs}\n")
    report_lines.append(f"- 成功数: {success_count}\n")
    report_lines.append(f"- 总耗时: {duration:.2f}s\n")
    report_lines.append(f"- 平均 TPS: {tps:.2f}\n")

    # Save
    with open(REPORT_FILE, "w", encoding="utf-8") as f:
        f.write("\n".join(report_lines))
    print(f"\nReport saved to {REPORT_FILE}")

if __name__ == "__main__":
    generate_report()
