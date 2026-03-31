import requests
import sys

BASE_URL = "http://smart-party-backend:8080"

def test_integration():
    print(f"Testing integration with {BASE_URL}...")
    
    # 1. Login as Admin
    login_url = f"{BASE_URL}/api/auth/login"
    creds = {"username": "admin", "password": "admin123"}
    try:
        print(f"Logging in to {login_url}...")
        resp = requests.post(login_url, json=creds)
        print(f"Login Status: {resp.status_code}")
        if resp.status_code != 200:
            print(f"Login Failed: {resp.text}")
            return
        
        token = resp.json().get("token")
        if not token:
            print("No token in response!")
            return
        print("✅ Login Successful! Token received.")
        
        # 2. Test Admin API (Stats)
        stats_url = f"{BASE_URL}/api/admin/ai/stats"
        headers = {"Authorization": f"Bearer {token}"}
        print(f"Calling {stats_url}...")
        resp = requests.get(stats_url, headers=headers)
        print(f"Stats Status: {resp.status_code}")
        
        if resp.status_code == 200:
            print("✅ Admin API Success!")
            print("Stats:", resp.json())
        else:
            print(f"❌ Admin API Failed: {resp.text}")

        # 3. Test User Access (Should Fail)
        # Login as user
        user_creds = {"username": "user", "password": "user123"}
        resp = requests.post(login_url, json=user_creds)
        user_token = resp.json().get("token")
        
        print(f"Testing User Access to Admin API...")
        resp = requests.get(stats_url, headers={"Authorization": f"Bearer {user_token}"})
        print(f"User Access Status: {resp.status_code}")
        if resp.status_code == 403:
            print("✅ Security Check Passed (403 Forbidden)")
        else:
            print(f"❌ Security Check Failed! Status: {resp.status_code}")

    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    test_integration()
