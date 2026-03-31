import requests
import json
import sys
import os

# Configuration
BASE_URL = os.getenv("API_BASE_URL", "http://localhost:8080/api")
ADMIN_USER = os.getenv("ADMIN_USER", "admin")
ADMIN_PASS = os.getenv("ADMIN_PASS", "admin123") # Default for dev environment

def login(username, password):
    try:
        resp = requests.post(f"{BASE_URL}/auth/login", json={"username": username, "password": password})
        if resp.status_code == 200:
            return resp.json().get("token")
        else:
            # print(f"Login failed for {username}: {resp.text}")
            return None
    except Exception as e:
        print(f"Login error: {e}")
        return None

def check_consistency(target_user_id):
    print(f"Starting consistency check for user: {target_user_id}")
    
    # 1. Login as Admin
    # Try provided password first, then fallback to common defaults if env not set
    admin_token = login(ADMIN_USER, ADMIN_PASS)
    if not admin_token and ADMIN_PASS == "admin123":
        admin_token = login(ADMIN_USER, "123456")
    
    if not admin_token:
        print("❌ CRITICAL: Cannot login as admin. Check credentials.")
        sys.exit(1)

    headers = {"Authorization": f"Bearer {admin_token}"}

    # 2. Get User Info (Admin View)
    try:
        # Resolve username to numeric ID if necessary
        if len(str(target_user_id)) > 5 and not str(target_user_id).isdigit(): 
             # Heuristic: long string is username, short is ID. Or purely numeric check.
             # But 20221003183 is numeric.
             # Let's query search endpoint.
             resp = requests.get(f"{BASE_URL}/admin/users?q={target_user_id}", headers=headers)
             if resp.ok:
                 data = resp.json()
                 if data.get("users"):
                     # Simple logic: pick first match
                     user_obj = data["users"][0]
                     numeric_id = user_obj["id"]
                     print(f"ℹ️ Resolved student {target_user_id} to ID {numeric_id}")
                     target_user_id = numeric_id
                 else:
                     print(f"❌ User {target_user_id} not found in system.")
                     sys.exit(1)
             else:
                 print(f"❌ Failed to search user. Status: {resp.status_code}")
                 sys.exit(1)

        # 3. Get Growth Data
        # This API ensures data consistency by auto-generating if missing
        resp = requests.get(f"{BASE_URL}/growth/user/{target_user_id}", headers=headers)
        
        if resp.status_code == 200:
            records = resp.json()
            if not records:
                print("❌ FAIL: Growth records are empty. Auto-generation failed.")
                sys.exit(1)
            else:
                print(f"✅ SUCCESS: Found {len(records)} growth records.")
                latest = records[-1]
                print(f"   Latest Year: {latest['year']}")
                print(f"   Scores: Ideology={latest['ideologicalScore']}, Academic={latest['academicScore']}")
                print(f"   Tags: {latest.get('tags', 'None')}")
                
                # Validation Rules
                if latest['ideologicalScore'] > 0 and latest['academicScore'] > 0:
                    print("✅ Data Validity: Scores are present and positive.")
                else:
                    print("❌ Data Validity: Scores are zero or missing.")
                    sys.exit(1)
        else:
            print(f"❌ FAIL: API Error {resp.status_code}")
            print(resp.text)
            sys.exit(1)

    except Exception as e:
        print(f"❌ Error during check: {e}")
        sys.exit(1)

if __name__ == "__main__":
    target = "20221003183"
    if len(sys.argv) > 1:
        target = sys.argv[1]
    check_consistency(target)
