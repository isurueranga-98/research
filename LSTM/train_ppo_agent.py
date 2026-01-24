import os
from stable_baselines3 import PPO
from cloud_scaling_env import CloudScalingEnv

def train_agent():
    print("🚀 Starting PPO Training for Multi-Cloud Scaling...")
    
    # 1. Create Environment
    env = CloudScalingEnv()
    
    # 2. Define PPO Agent
    model = PPO("MlpPolicy", env, verbose=1, learning_rate=0.0003)
    
    # 3. Train Agent
    # Training for 10,000 timesteps for demonstration
    model.learn(total_timesteps=10000)
    
    # 4. Save Model
    save_path = "ppo_multicloud_agent"
    model.save(save_path)
    print(f"✅ Model saved to {save_path}.zip")

    # 5. Evaluate (Optional simple check)
    obs, _ = env.reset()
    print("\n🔍 Testing trained agent with a few steps:")
    for _ in range(5):
        action, _states = model.predict(obs)
        obs, reward, terminated, truncated, info = env.step(action)
        actions = ["Maintain", "Scale Up (AWS)", "Scale Up (Alibaba)", "Scale Down"]
        print(f"   Obs: {obs[:1]}... -> Action: {actions[action]} -> Reward: {reward}")

if __name__ == "__main__":
    train_agent()
