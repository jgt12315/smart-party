import requests

def test_java_stats():
    # Login first
    try:
        resp = requests.post("http://localhost:8080/api/auth/login", json={"username": "admin", "password": "admin123"})
        token = resp.json().get("token")
        if not token:
            print("Login failed, no token")
            return
        
        headers = {"Authorization": f"Bearer {token}"}
        stats_resp = requests.get("http://localhost:8080/api/admin/ai/stats", headers=headers)
        
        if stats_resp.status_code == 200:
            print("Java Stats API: OK")
            print(stats_resp.json())
        else:
            print(f"Java Stats API Failed: {stats_resp.status_code}")
            print(stats_resp.text)
            
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    test_java_stats()
