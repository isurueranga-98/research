import gymnasium as gym
from gymnasium import spaces
import numpy as np

class CloudScalingEnv(gym.Env):
    """
    Custom Environment that follows gym interface
    Represents the Multi-Cloud Scaling decision process.
    """
    metadata = {'render_modes': ['human']}

    def __init__(self):
        super(CloudScalingEnv, self).__init__()
        
        # Action Space: 4 Discrete Actions
        # 0: Maintain
        # 1: Scale Up (AWS)
        # 2: Scale Up (Alibaba)
        # 3: Scale Down
        self.action_space = spaces.Discrete(4)
        
        # Observation Space: 7 Continuous metrics
        # [CPU (%), Memory (MB), Bandwidth (Mbps), Latency (ms), Throughput (req/s), VmCount, Cost ($/hr)]
        # We define reasonable bounds for normalization if needed, but for now using high limits.
        self.observation_space = spaces.Box(
            low=np.array([0, 0, 0, 0, 0, 1, 0]), 
            high=np.array([100, 100000, 100000, 1000, 10000, 100, 1000]),
            dtype=np.float32
        )
        
        # Simulation State
        self.state = None
        self.steps_left = 100 # Steps per episode
        self.current_vm_count = 20
        self.current_cost_per_sec = 0.5 # Initial approximation

    def reset(self, seed=None, options=None):
        super().reset(seed=seed)
        
        # Initial State: Balanced load
        # CPU=50%, Mem=4000, BW=5000, Lat=5.0, Throughput=1000, VmCount=20, Cost=0.5
        self.state = np.array([50.0, 4000.0, 5000.0, 5.0, 1000.0, 20.0, 0.5], dtype=np.float32)
        self.steps_left = 100
        self.current_vm_count = 20
        self.current_cost_per_sec = 0.5
        
        return self.state, {}

    def step(self, action):
        self.steps_left -= 1
        
        cpu, mem, bw, lat, throughput, vm_count, cost = self.state
        
        reward = 0
        terminated = False
        truncated = False
        
        # --- Execute Action & Simulate Transition ---
        # Note: In a real scenario, this would interact with the simulation.
        # Here we simulate the effect of scaling on metrics for training purposes.
        
        # Load simulator: Random fluctuation representing workload change
        workload_change = np.random.uniform(-5, 10) 
        
        if action == 1: # Scale Up AWS
            self.current_vm_count += 1
            self.current_cost_per_sec += 0.15 / 3600.0 * 600 # Adding cost for interval (approx for scaling)
            # Expect load to decrease
            cpu -= 15 
            lat -= 2
            reward -= 0.15 # Direct cost penalty

        elif action == 2: # Scale Up Alibaba
            self.current_vm_count += 1
            self.current_cost_per_sec += 0.07 / 3600.0 * 600
            # Expect load to decrease slightly less (assumed perf diff) but cheaper
            cpu -= 12
            lat -= 1
            reward -= 0.07

        elif action == 3: # Scale Down
            if self.current_vm_count > 1:
                self.current_vm_count -= 1
                self.current_cost_per_sec -= 0.10 / 3600.0 * 600 # Avg saving
                # Expect load to increase
                cpu += 20
                lat += 3
            else:
                reward -= 50 # Penalty for trying to kill last VM
        
        # Apply workload drift
        cpu += workload_change
        
        # Clip values to realistic bounds
        cpu = np.clip(cpu, 0, 100)
        lat = np.clip(lat, 1, 500)
        vm_count = self.current_vm_count
        
        # Update State
        self.state = np.array([cpu, mem, bw, lat, throughput, vm_count, cost], dtype=np.float32)
        
        # --- Calculate Reward ---
        
        # SLA Penalty
        if lat > 20 or cpu > 90:
            reward -= 100
        
        # Stability Reward
        if 40 <= cpu <= 70 and lat < 10:
            reward += 10
            
        # Check termination
        if self.steps_left <= 0:
            terminated = True
            
        return self.state, reward, terminated, truncated, {}

    def render(self):
        print(f"State: {self.state}")
