# import pandas as pd
# import numpy as np
# import random
# from datetime import datetime, timedelta

# # --- Configuration ---
# PROVIDERS = ['AWS', 'AZURE', 'GCP', 'EDGE', 'ALIBABA', 'IBM']
# TASK_TYPES = ['Web-App', 'Data-Processing', 'ML-Training', 'IoT-Edge', 'Batch-Processing']
# VM_TYPES = ['High-Performance', 'Standard', 'Burstable', 'Micro-Edge']

# def generate_dataset(num_rows=1000):
#     data = []
#     # Start date set to your project timeline
#     start_time = datetime(2025, 11, 26, 8, 0, 0) 
    
#     # Simulating a daily traffic trend (Sine wave)
#     time_steps = np.linspace(0, 4 * np.pi, num_rows)
#     base_load = 50 + 30 * np.sin(time_steps) 

#     for i in range(num_rows):
#         timestamp = start_time + timedelta(seconds=i*30) # Data every 30 seconds
        
#         # 1. Randomly select categorical features
#         provider = random.choice(PROVIDERS)
#         task_type = random.choice(TASK_TYPES)
#         vm_type = random.choice(VM_TYPES)
        
#         # 2. Calculate CPU/RAM Usage based on Task Type + Trend + Random Noise
#         noise = np.random.normal(0, 5) 
        
#         if task_type == 'ML-Training':
#             cpu_usage = base_load[i] + 20 + noise
#             ram_usage = base_load[i] + 30 + noise
#         elif task_type == 'IoT-Edge':
#             cpu_usage = base_load[i] - 30 + noise
#             ram_usage = base_load[i] - 20 + noise
#         elif task_type == 'Batch-Processing':
#             cpu_usage = base_load[i] + 10 + noise
#             ram_usage = base_load[i] + 10 + noise
#         else:
#             cpu_usage = base_load[i] + noise
#             ram_usage = base_load[i] + noise

#         # Clamp values between 5 and 100 to keep it realistic
#         cpu_usage = np.clip(cpu_usage, 5, 100)
#         ram_usage = np.clip(ram_usage, 5, 100)
        
#         # 3. Request count (Correlated with CPU usage)
#         requests = int(cpu_usage * 10) + random.randint(0, 50)
        
#         data.append([
#             timestamp, 
#             provider, 
#             task_type, 
#             vm_type, 
#             round(cpu_usage, 2), 
#             round(ram_usage, 2), 
#             requests
#         ])

#     columns = ['Timestamp', 'Provider', 'Task_Type', 'VM_Type', 'CPU_Usage_%', 'RAM_Usage_%', 'Requests_Per_Sec']
#     df = pd.DataFrame(data, columns=columns)
    
#     return df

# # --- Execution ---
# print("Generating dataset...")
# df = generate_dataset(1000)

# # Save to CSV
# filename = 'multicloud.csv'
# df.to_csv(filename, index=False)

# print(f"✅ Success! Dataset saved as '{filename}' with {len(df)} rows.")
# print("First 5 rows preview:")
# print(df.head())

import pandas as pd
import numpy as np
import random
from datetime import datetime, timedelta

# Configuration
NUM_SERVICES = 5  # We will track 5 specific services over time
TIME_STEPS = 1000 # 1000 data points per service
START_TIME = datetime(2025, 12, 10, 8, 0, 0)

services = [f"S{str(i).zfill(4)}" for i in range(1, NUM_SERVICES + 1)]
service_types = ["Database", "AI Model", "Network", "Storage"]
providers = ["IBM", "AWS", "GCP", "Azure"]
edge_nodes = ["E1", "E2", "E3", "E4"]

data = []

for service_id in services:
    # Assign static properties to the service (Type doesn't change over time)
    s_type = random.choice(service_types)
    provider = random.choice(providers)
    
    # Generate a trend (sine wave) for this specific service
    # This mimics daily traffic rising and falling
    trend_noise = np.random.normal(0, 0.1, TIME_STEPS)
    trend = np.sin(np.linspace(0, 4 * np.pi, TIME_STEPS)) + trend_noise
    
    for t in range(TIME_STEPS):
        timestamp = START_TIME + timedelta(seconds=t*30)
        
        # Calculate dynamic metrics based on the trend
        base_cpu = 50 + (trend[t] * 30) 
        cpu_util = np.clip(base_cpu + random.uniform(-5, 5), 5, 99)
        
        # Correlate other metrics to CPU (higher load = more memory/bandwidth)
        mem_usage = (cpu_util * 80) + random.uniform(500, 2000)
        bandwidth = (cpu_util * 10) + random.uniform(100, 300)
        latency = random.uniform(20, 100) + (cpu_util * 0.5) # Higher load = higher latency
        
        # Determine QoS Score (Inverse to latency)
        qos_score = np.clip(1 - (latency / 500), 0.1, 1.0)
        
        # Optimal Placement Logic (Simple rule for labeling)
        # If CPU > 80 or Latency > 200, maybe it needs migration (Label 1)
        optimal_placement = 1 if (cpu_util > 80 or latency > 200) else 0

        row = [
            timestamp,
            service_id,
            s_type,
            provider,
            random.choice(edge_nodes),
            round(cpu_util, 2),          # CPU_Utilization (%)
            int(mem_usage),              # Memory_Usage (MB)
            random.randint(50, 500),     # Storage_Usage (GB)
            round(bandwidth, 2),         # Network_Bandwidth (Mbps)
            round(latency, 2),           # Service_Latency (ms)
            round(latency * 1.5, 2),     # Response_Time (ms)
            round(cpu_util * 12, 2),     # Throughput
            round(random.uniform(40, 95), 2), # Load_Balancing
            round(qos_score, 4),         # QoS_Score
            random.randint(1, 5),        # Workload_Variability
            optimal_placement            # Optimal_Service_Placement
        ]
        data.append(row)

# Columns matching your request
columns = [
    "Timestamp", "Service_ID", "Service_Type", "Cloud_Provider", "Edge_Node_ID",
    "CPU_Utilization (%)", "Memory_Usage (MB)", "Storage_Usage (GB)",
    "Network_Bandwidth (Mbps)", "Service_Latency (ms)", "Response_Time (ms)",
    "Throughput (Requests/sec)", "Load_Balancing (%)", "QoS_Score",
    "Workload_Variability", "Optimal_Service_Placement"
]

df = pd.DataFrame(data, columns=columns)

# Sort by Timestamp to simulate real-time data flow
df = df.sort_values(by="Timestamp")

# Save
df.to_csv("time_series_workload_data.csv", index=False)
print("✅ Dataset generated successfully with Timestamps!")
print(df.head())