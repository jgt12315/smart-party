import requests

# Java Backend URL
BASE_URL = "http://localhost:8080/api"

def test_export_java():
    print("Logging in to Java Backend...")
    try:
        resp = requests.post(f"{BASE_URL}/auth/login", json={"username": "admin", "password": "admin123"})
        if resp.status_code != 200:
            print(f"❌ Login failed: {resp.status_code} {resp.text}")
            return
        
        token = resp.json().get("token")
        print("✅ Login successful.")
    except Exception as e:
        print(f"❌ Connection error: {e}")
        return

    headers = {
        "Authorization": f"Bearer {token}"
    }

    print("Testing Export via Java Backend...")
    try:
        resp = requests.get(f"{BASE_URL}/admin/ai/export-blacklist", headers=headers)
        print(f"Status Code: {resp.status_code}")
        
        if resp.status_code == 200:
            print("Content-Type:", resp.headers.get("Content-Type"))
            print("Content Preview:")
            print(resp.content[:100])
        else:
            print("Response:", resp.text)
            
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    test_export_java()
