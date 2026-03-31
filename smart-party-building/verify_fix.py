import requests
import json

BASE_URL = "http://localhost:8080/api"

def verify():
    # 1. Login
    print("Logging in...")
    try:
        resp = requests.post(f"{BASE_URL}/auth/login", json={"username": "admin", "password": "admin123"})
        if resp.status_code != 200:
            print(f"❌ Login failed: {resp.status_code} {resp.text}")
            return
        
        token = resp.json().get("token")
        print("✅ Login successful, token obtained.")
    except Exception as e:
        print(f"❌ Connection error: {e}")
        return

    # 2. Create a test item (optional, or just delete an existing one if we know ID)
    # The user said ID 55 is available. Let's try deleting 55.
    target_id = 55
    print(f"Attempting to delete ID {target_id} via Java Backend...")
    
    headers = {
        "Authorization": f"Bearer {token}",
        "Content-Type": "application/json"
    }
    
    resp = requests.delete(f"{BASE_URL}/admin/ai/knowledge/{target_id}", headers=headers)
    
    print(f"Response Code: {resp.status_code}")
    print(f"Response Body: {resp.text}")
    
    if resp.status_code == 200:
        print("✅ SUCCESS: Java Backend returned 200 OK.")
    else:
        print("❌ FAILURE: Java Backend returned error.")

if __name__ == "__main__":
    verify()
