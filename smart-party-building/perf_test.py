import requests
import time
import threading
import statistics
import datetime
import json
import os

# Configuration
BASE_URL = "http://localhost:8080/api"
CONCURRENT_USERS = 50
TOTAL_REQUESTS = 200
TEST_USER = {"username": "admin", "password": "123456"} 

class PerformanceTest:
    def __init__(self):
        self.results = []
        self.lock = threading.Lock()
        self.token = self.get_token()

    def get_token(self):
        try:
            # Try admin first
            resp = requests.post(f"{BASE_URL}/auth/login", json=TEST_USER)
            if resp.status_code == 200:
                return resp.json().get('token')
            
            # Fallback to student
            resp = requests.post(f"{BASE_URL}/auth/login", json={"username": "20221009999", "password": "Password123"})
            if resp.status_code == 200:
                return resp.json().get('token')
        except:
            pass
        return None

    def single_request(self, endpoint):
        start = time.time()
        try:
            headers = {"Authorization": f"Bearer {self.token}"} if self.token else {}
            resp = requests.get(f"{BASE_URL}{endpoint}", headers=headers)
            duration = (time.time() - start) * 1000
            with self.lock:
                self.results.append({
                    "endpoint": endpoint,
                    "status": resp.status_code,
                    "duration": duration
                })
        except Exception as e:
            with self.lock:
                self.results.append({
                    "endpoint": endpoint,
                    "status": "ERR",
                    "duration": 0
                })

    def run_concurrency_test(self):
        threads = []
        endpoints = [
            "/profile/me", 
            "/growth/user/13", # Assuming ID 13 from previous logs
            "/materials/my"
        ]
        
        print(f"Starting concurrency test with {CONCURRENT_USERS} users...")
        
        for _ in range(CONCURRENT_USERS):
            endpoint = endpoints[_ % len(endpoints)]
            t = threading.Thread(target=self.single_request, args=(endpoint,))
            threads.append(t)
            t.start()
            
        for t in threads:
            t.join()

    def generate_metrics(self):
        durations = [r['duration'] for r in self.results if r['status'] == 200]
        if not durations: return None
        
        return {
            "total_requests": len(self.results),
            "success_rate": len(durations) / len(self.results) * 100,
            "avg_response_time": statistics.mean(durations),
            "p95_response_time": statistics.quantiles(durations, n=20)[18],
            "p99_response_time": statistics.quantiles(durations, n=100)[98],
            "min_response_time": min(durations),
            "max_response_time": max(durations),
            "tps": len(durations) / (sum(durations)/1000/CONCURRENT_USERS) # Approx TPS
        }

if __name__ == "__main__":
    test = PerformanceTest()
    if test.token:
        test.run_concurrency_test()
        metrics = test.generate_metrics()
        
        # Output for report generation
        with open("perf_metrics.json", "w") as f:
            json.dump(metrics, f, indent=2)
        print("Performance test completed. Metrics saved.")
    else:
        print("Failed to login for performance test.")
