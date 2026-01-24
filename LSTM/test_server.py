import requests
import json
import time

url = "http://localhost:5000/predict"
headers = {'Content-Type': 'application/json'}

print("Sending 5 sequential requests to trigger Forecast...")

for i in range(5):
    payload = {
        "cpu": 60.0 + (i * 5), # 60, 65, 70, 75, 80
        "memory": 4000.0,
        "bandwidth": 5000.0,
        "latency": 5.0,
        "throughput": 1000.0,
        "vm_count": 20,
        "cost": 0.5
    }
    
    try:
        response = requests.post(url, data=json.dumps(payload), headers=headers)
        try:
            print(f"Req {i+1}: CPU={payload['cpu']} -> Response: {response.json()['Predicted_State']}")
        except:
            print(f"Req {i+1} Failed. Status: {response.status_code}. Text: {response.text}")
    except Exception as e:
        print("Error:", e)

