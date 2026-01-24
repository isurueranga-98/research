# AI-Driven Multi-Cloud Resource Manager

This project implements an intelligent Multi-Cloud Resource Manager that uses **Reinforcement Learning (PPO Agent)** and **Long Short-Term Memory (LSTM)** networks to dynamically scale cloud resources. It integrates a **Java-based CloudSim Plus simulation** with a **Python-based AI Brain**.

## 🚀 Key Features
*   **Hybrid AI Architecture**: Combines **LSTM-based Forecasting** (Trend Projection) and **PPO (RL)** for proactive decision making.
*   **Proactive Scaling**: The AI predicts future load (e.g., 1 hour ahead) and scales resources *before* the spike occurs.
*   **Dynamic Scaling**: Automatically "Scales Up" (provisioning AWS/Edge VMs) or "Scales Down" based on real-time metrics.
*   **Multi-Cloud Simulation**: Simulates AWS, Azure, GCP, Alibaba, IBM, and Edge environments.
*   **Real-Time Bridge**: Uses a local REST API (`Flask`) to connect the Java simulation with the Python AI model.

---

## 📋 Prerequisites
Ensure you have the following installed:
1.  **Java JDK 17+** (Found in PATH).
2.  **Maven 3.8+** (Found in PATH).
3.  **Python 3.8+** (Found in PATH).

---

## 📂 Project Structure
*   **`multicloud/`** (Java): Contains the CloudSim Plus simulation and the `CloudAIConnector`.
*   **`LSTM/`** (Python): Contains the PPO Agent, Gym Environment (`CloudScalingEnv`), and the Flask Bridge Server (`bridge_server.py`).
*   **`run_simulation.bat`**: A helper script to run the entire system with one click.

---

## ⚡ How to Run (One-Click)
We have provided a unified batch script to handle everything.

1.  Navigate to the `researchdevelopment` folder on your Desktop.
2.  Double-click **`run_simulation.bat`**.

**What happens next?**
1.  A new window acts as the **AI Server**, loading the trained PPO model.
2.  The main window compiles the Java code and starts the **Simulation**.
3.  You will see logs showing the Simulation sending metrics to the AI, and the AI replying with actions (`Scale Up`, `Maintain`, etc.).
4.  Once the simulation finishes (simulated 2 hours), it will generate a `results.csv`.
5.  An **Analysis Report (`simulation_analysis.png`)** will automatically open, showing cost and latency graphs.

---

## 🛠️ How to Run (Manual)
If you prefer running components individually:

### Step 1: Start the AI Brain (Python)
1.  Open a terminal/command prompt.
2.  Navigate to the `LSTM` directory:
    ```cmd
    cd LSTM
    ```
3.  (Optional) Train the agent if not already trained:
    ```cmd
    python train_ppo_agent.py
    ```
4.  Start the bridge server:
    ```cmd
    python bridge_server.py
    ```
    *Keep this terminal open!*

### Step 2: Run the Simulation (Java)
1.  Open a second terminal.
2.  Navigate to the `multicloud` directory:
    ```cmd
    cd multicloud
    ```
3.  Compile and run:
    ```cmd
    mvn clean compile
    mvn dependency:copy-dependencies -DoutputDirectory=target/lib
    
    # Run the Main Class (PowerShell example)
    $cp = "target\classes;" + ((Get-ChildItem target\lib\*.jar | % { $_.FullName }) -join ";")
    java -cp $cp com.example.AdvancedMultiCloudSimulation
    ```

### Step 3: Analyze Results
1.  Navigate to the `LSTM` directory.
2.  Run the analysis script:
    ```cmd
    python analyze_results.py
    ```
3.  Open `simulation_analysis.png` to view the charts.

---

## 📊 How to Interpret Results

### 1. Real-Time Logs
Check the **Python Server** logs during execution. You should see interaction like this:
```
LSTM Forecast (T+6): Current CPU=70.0% -> Pred CPU=85.0%
Input: CPU=70.0% | Proactive Obs: Pred_CPU=85.0% | RL Decision: Scale Up
```
*   **Meaning**: The AI **Predicted** that CPU will rise to 85% in the next hour. Even though current CPU is only 70%, the RL Agent acted **Proactively** to **Scale Up** now, preventing future slowness.

### 2. Analysis Graphs (`simulation_analysis.png`)
*   **Hourly Operational Cost**: Shows the cost fluctuation. The **RL_AGENT** line should generally be lower or more optimized than a static baseline.
*   **Active VM Count**: Shows the "heartbeat" of the scaling. You should see stepping up (adding VMs) when load increases and stepping down when it decreases.
*   **Average Latency**: Should remain stable and low (e.g., < 20ms). Spikes indicate where the agent might have reacted too slowly or workload burst occurred.

### 3. T-Test Output
The `analyze_results.py` script prints a statistical comparison:
```
T-Test (Cost): P-Value=0.002
```
If **P-Value < 0.05**, it proves the AI-based scaling is **statistically significantly cheaper** (or better) than the baseline logic.
