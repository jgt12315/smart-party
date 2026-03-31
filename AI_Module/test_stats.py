import requests
import json

BASE_URL = "http://localhost:8000"

def test_stats():
    print("Testing Stats API...")
    try:
        resp = requests.get(f"{BASE_URL}/api/stats")
        if resp.status_code == 200:
            data = resp.json()
            print("✅ API Success")
            print("Keys:", data.keys())
            print("Grade Counts:", json.dumps(data.get('grade_counts'), ensure_ascii=False, indent=2))
            print("Grade Hot Map Keys:", data.get('grade_hot_map', {}).keys())
            print("Global Hot:", json.dumps(data.get('global_hot'), ensure_ascii=False, indent=2))
        else:
            print(f"❌ API Failed: {resp.status_code} {resp.text}")
    except Exception as e:
        print(f"❌ Error: {e}")

if __name__ == "__main__":
    test_stats()
