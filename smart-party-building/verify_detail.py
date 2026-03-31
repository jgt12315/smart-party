import requests
import json
import sys
import os

BASE_URL = os.getenv("API_BASE_URL", "http://localhost:8080/api")
ADMIN_USER = os.getenv("ADMIN_USER", "admin")
ADMIN_PASS = os.getenv("ADMIN_PASS", "admin123")

def login(username, password):
    try:
        resp = requests.post(f"{BASE_URL}/auth/login", json={"username": username, "password": password})
        if resp.status_code == 200:
            return resp.json().get("token")
        return None
    except Exception:
        return None

def check_detail(target_user_id):
    print(f"Checking detail for user ID: {target_user_id}")
    token = login(ADMIN_USER, ADMIN_PASS)
    if not token and ADMIN_PASS == "admin123":
        token = login(ADMIN_USER, "123456")
    
    if not token:
        print("Login failed")
        sys.exit(1)

    headers = {"Authorization": f"Bearer {token}"}
    
    # Resolve username to ID if needed
    if len(str(target_user_id)) > 5 and not str(target_user_id).isdigit():
         resp = requests.get(f"{BASE_URL}/admin/users?q={target_user_id}", headers=headers)
         if resp.ok and resp.json().get("users"):
             target_user_id = resp.json()["users"][0]["id"]
             print(f"Resolved ID: {target_user_id}")
    
    resp = requests.get(f"{BASE_URL}/admin/users/{target_user_id}", headers=headers)
    if resp.status_code == 200:
        data = resp.json()
        print(f"✅ SUCCESS: Got detail for {data.get('username')}")
        print(f"   Name: {data.get('name')}")
        print(f"   Role: {data.get('role')}")
    else:
        print(f"❌ FAIL: Status {resp.status_code}")
        print(resp.text)

if __name__ == "__main__":
    target = "20221003183"
    if len(sys.argv) > 1:
        target = sys.argv[1]
    check_detail(target)
