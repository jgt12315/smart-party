import requests

BASE_URL = "http://localhost:8000"

def test_export():
    try:
        print("Testing Python backend export directly...")
        resp = requests.get(f"{BASE_URL}/admin/export-blacklist")
        print(f"Status Code: {resp.status_code}")
        if resp.status_code == 200:
            print("Content-Type:", resp.headers.get("Content-Type"))
            print("Content Preview (first 100 bytes):")
            print(resp.content[:100])
        else:
            print("Response:", resp.text)
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    test_export()
