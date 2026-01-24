import numpy as np
from flask import Flask, request, jsonify
from stable_baselines3 import PPO

# Initialize Flask App
app = Flask(__name__)

# Load PPO Model
MODEL_PATH = "ppo_multicloud_agent"
try:
    print(f"🔄 Loading PPO model from {MODEL_PATH}...")
    model = PPO.load(MODEL_PATH)
    print("✅ PPO Agent loaded successfully.")
except Exception as e:
    print(f"❌ Error loading PPO Agent: {e}")
    model = None

@app.route('/predict', methods=['POST'])
def predict():
    if model is None:
        return jsonify({"error": "Model not loaded"}), 500

    data = request.json
    
    # Extract metrics with defaults (handling potential missing fields from older clients)
    cpu = float(data.get('cpu', 50.0))
    mem = float(data.get('memory', 4000.0))
    bw = float(data.get('bandwidth', 5000.0))
    lat = float(data.get('latency', 5.0))
    throughput = float(data.get('throughput', 1000.0))
    vm_count = float(data.get('vm_count', 20.0))
    cost = float(data.get('cost', 0.5))
    
    # Construct Observation Vector
    # [CPU, Mem, BW, Lat, Throughput, VmCount, Cost]
    obs = np.array([cpu, mem, bw, lat, throughput, vm_count, cost])
    
    # Predict Action using PPO Agent
    action, _states = model.predict(obs, deterministic=True)
    action_id = int(action)
    
    # Map RL Actions to CloudSim Control Signals
    # 0: Maintain
    # 1: Scale Up (AWS)     -> Scale Up
    # 2: Scale Up (Alibaba) -> Scale Up
    # 3: Scale Down         -> Scale Down
    
    action_map = {
        0: "Maintain",
        1: "Scale Up",
        2: "Scale Up",
        3: "Scale Down"
    }
    
    recommended_action = action_map.get(action_id, "Maintain")
    
    print(f"📥 Received: CPU={cpu:.1f}, Lat={lat:.1f}, VMs={int(vm_count)} -> 🧠 RL Action: {action_id} ({recommended_action})")
    
    return jsonify({
        "Predicted_State": {
            "Avg_CPU": cpu,       # Returning current state as proxy/echo
            "Avg_Memory": mem,
            "Horizon": "Next Step"
        },
        "Recommended_Action": recommended_action,
        "RL_Debug_Info": {
            "Action_ID": action_id,
            "Specific_Type": "Alibaba" if action_id == 2 else ("AWS" if action_id == 1 else "Generic")
        }
    })

if __name__ == '__main__':
    print("🚀 Starting PPO Cloud Scaling Bridge Server...")
    app.run(host='0.0.0.0', port=5000, debug=False)
