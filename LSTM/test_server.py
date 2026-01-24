import requests
import json

url = "http://localhost:5000/predict"
data = {"cpu": 50, "memory": 1000, "bandwidth": 100, "latency": 20, "throughput": 500}
headers = {'Content-Type': 'application/json'}

try:
    response = requests.post(url, data=json.dumps(data), headers=headers)
    print("Status Code:", response.status_code)
    print("Response:", response.json())
except Exception as e:
    print("Error:", e)
