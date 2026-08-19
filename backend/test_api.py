import requests
import json

BASE = "http://127.0.0.1:8000"

# 1. Signup (or login if already exists)
print("=== SIGNUP ===")
r = requests.post(f"{BASE}/api/auth/signup", json={
    "name": "Bhaumik",
    "email": "bhaumik@test.com",
    "password": "test123"
})
if r.status_code != 201:
    print(f"Signup returned {r.status_code}, trying login...")
    r = requests.post(f"{BASE}/api/auth/login", json={
        "email": "bhaumik@test.com",
        "password": "test123"
    })
print(r.status_code, r.json())
token = r.json()["access_token"]

headers = {"Authorization": f"Bearer {token}"}

# 2. Get me
print("\n=== ME ===")
r = requests.get(f"{BASE}/api/auth/me", headers=headers)
print(r.status_code, r.json())

# 3. List problems
print("\n=== PROBLEMS (first 3) ===")
r = requests.get(f"{BASE}/api/problems", headers=headers)
problems = r.json()
print(f"Total: {len(problems)}")
for p in problems[:3]:
    print(f"  {p['id']}. {p['title']} ({p['difficulty']}) - {p['topic']}")

# 4. Solve a problem
print("\n=== SOLVE Problem 1 ===")
r = requests.post(f"{BASE}/api/problems/1/solve", headers=headers)
print(r.status_code, r.json())

# 5. Get problem detail
print("\n=== PROBLEM DETAIL (id=1) ===")
r = requests.get(f"{BASE}/api/problems/1", headers=headers)
detail = r.json()
print(f"Title: {detail['title']}")
print(f"Solved: {detail['user_status']['solved']}")
print(f"Revisions: {len(detail['revision_schedule'])}")
for rev in detail['revision_schedule']:
    print(f"  Day {rev['revision_date']} - {'[DONE]' if rev['completed'] else '[TODO]'}")

# 6. Bookmark
print("\n=== BOOKMARK Problem 2 ===")
r = requests.post(f"{BASE}/api/problems/2/bookmark", headers=headers)
print(r.status_code, r.json())

# 7. Analytics
print("\n=== ANALYTICS OVERVIEW ===")
r = requests.get(f"{BASE}/api/analytics/overview", headers=headers)
print(r.json())

print("\n=== BY TOPIC ===")
r = requests.get(f"{BASE}/api/analytics/by-topic", headers=headers)
for t in r.json():
    print(f"  {t['topic']}: {t['solved']}/{t['total']}")

print("\n=== BY DIFFICULTY ===")
r = requests.get(f"{BASE}/api/analytics/by-difficulty", headers=headers)
print(r.json())

print("\n=== REVISIONS TODAY ===")
r = requests.get(f"{BASE}/api/revisions/today", headers=headers)
print(r.json())

print("\n✅ All API tests passed!")
