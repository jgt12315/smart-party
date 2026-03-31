
import requests
import json
import time
import os

# Configuration
BASE_URL = "http://localhost:8080/api"
AI_URL = "http://localhost:8000"
USER_CREDENTIALS = {"username": "testuser", "password": "password123"}
ADMIN_CREDENTIALS = {"username": "admin", "password": "adminpassword"}

def log(msg, status="INFO"):
    print(f"[{status}] {msg}")

def test_health():
    try:
        # Check Backend Health (assuming public endpoint)
        res = requests.get(f"{BASE_URL}/public/notices")
        if res.status_code == 200:
            log("Backend is reachable", "PASS")
        else:
            log(f"Backend returned {res.status_code}", "FAIL")
            
        # Check AI Service Health
        try:
            res = requests.get(f"{AI_URL}/docs")
            if res.status_code == 200:
                log("AI Service is reachable", "PASS")
            else:
                log(f"AI Service returned {res.status_code}", "FAIL")
        except:
            log("AI Service is unreachable", "FAIL")
            
    except Exception as e:
        log(f"Health check failed: {e}", "FAIL")

def test_auth_flow():
    # 1. Register
    reg_data = {
        "username": f"user_{int(time.time())}",
        "password": "password123",
        "name": "Test User",
        "studentNumber": f"S{int(time.time())}",
        "branch": "Test Branch",
        "className": "Class 1",
        "major": "CS",
        "politic": "群众"
    }
    res = requests.post(f"{BASE_URL}/auth/register", json=reg_data)
    if res.status_code == 200:
        log("User Registration", "PASS")
    else:
        log(f"User Registration failed: {res.text}", "FAIL")
        return None

    # 2. Login
    login_data = {"username": reg_data["username"], "password": "password123"}
    res = requests.post(f"{BASE_URL}/auth/login", json=login_data)
    if res.status_code == 200:
        token = res.json().get("token")
        log("User Login", "PASS")
        return token, reg_data["username"]
    else:
        log(f"User Login failed: {res.text}", "FAIL")
        return None, None

def test_ai_flow(token, username):
    if not token: return
    headers = {"Authorization": f"Bearer {token}"}
    
    # 1. Ask Question
    question = "如何入党？"
    try:
        res = requests.post(f"{BASE_URL}/ai/ask", json={"question": question}, headers=headers)
        if res.status_code == 200:
            ans = res.json().get("answer")
            if ans:
                log("AI Question Answering", "PASS")
            else:
                log("AI returned empty answer", "FAIL")
        else:
            log(f"AI Question failed: {res.text}", "FAIL")
    except Exception as e:
        log(f"AI Flow Error: {e}", "FAIL")

def test_material_flow(token, username):
    if not token: return
    headers = {"Authorization": f"Bearer {token}"}
    
    # 1. Create a dummy file
    with open("test_doc.txt", "w") as f:
        f.write("This is a test document for party application.")
        
    # 2. Upload Material
    files = {'file': open('test_doc.txt', 'rb')}
    data = {'type': '入党申请书'}
    
    try:
        res = requests.post(f"{BASE_URL}/materials/upload", files=files, data=data, headers=headers)
        if res.status_code == 200:
            material_id = res.json().get("id")
            log("Material Upload", "PASS")
            
            # Check if AI Score is pending
            time.sleep(2) # Wait for async AI check
            
            # Need admin to check status or user to list materials
            # Assuming user can list their materials
            # But the API for user list might be /api/materials/my or similar. 
            # Let's try listing pending materials as admin
            
            return material_id
        else:
            log(f"Material Upload failed: {res.text}", "FAIL")
            return None
    finally:
        if os.path.exists("test_doc.txt"):
            os.remove("test_doc.txt")

def test_admin_flow(material_id):
    if not material_id: return
    
    # 1. Admin Login (using seeded admin or create one if needed)
    # Assuming 'admin' / 'admin123' exists or we need to register one. 
    # For test purpose, we might skip if we don't have credentials.
    # Let's try default admin: admin/123456 (common default)
    
    login_data = {"username": "admin", "password": "123"} 
    # Try to register admin first just in case
    requests.post(f"{BASE_URL}/auth/register", json={
        "username": "admin_test", "password": "123", "role": "ADMIN", "name": "Admin"
    })
    
    res = requests.post(f"{BASE_URL}/auth/login", json={"username": "admin_test", "password": "123"})
    if res.status_code != 200:
        log("Admin Login failed (Skipping admin tests)", "WARN")
        return

    token = res.json().get("token")
    headers = {"Authorization": f"Bearer {token}"}
    
    # 2. Approve Material
    approve_data = {"score": 90, "comment": "Good job"}
    res = requests.post(f"{BASE_URL}/materials/{material_id}/approve", json=approve_data, headers=headers)
    
    if res.status_code == 200:
        log("Admin Approve Material", "PASS")
    else:
        log(f"Admin Approve failed: {res.text}", "FAIL")

if __name__ == "__main__":
    print("=== STARTING INTEGRATION TESTS ===")
    test_health()
    token, username = test_auth_flow()
    if token:
        test_ai_flow(token, username)
        mat_id = test_material_flow(token, username)
        test_admin_flow(mat_id)
    print("=== TESTS COMPLETED ===")
