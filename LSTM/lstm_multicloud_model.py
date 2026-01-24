import pandas as pd
import numpy as np
import joblib
import os
# Load dataset
df = pd.read_csv("time_series_workload_data.csv")

# Convert timestamp
df["Timestamp"] = pd.to_datetime(df["Timestamp"])
df = df.sort_values("Timestamp")

# Drop identifiers
df.drop(columns=["Service_ID"], inplace=True)
categorical_cols = [
    "Service_Type",
    "Cloud_Provider",
    "Edge_Node_ID"
]

df = pd.get_dummies(df, columns=categorical_cols)
feature_cols = [
    "CPU_Utilization (%)",
    "Memory_Usage (MB)",
    "Storage_Usage (GB)",
    "Network_Bandwidth (Mbps)",
    "Service_Latency (ms)",
    "Response_Time (ms)",
    "Throughput (Requests/sec)",
    "Workload_Variability"
]
target_cols = [
    "CPU_Utilization (%)",
    "Memory_Usage (MB)",
    "Network_Bandwidth (Mbps)",
    "Service_Latency (ms)",
    "Throughput (Requests/sec)"
]
X_raw = df[feature_cols + 
           [c for c in df.columns if c.startswith(("Service_Type_", "Cloud_Provider_", "Edge_Node_ID_"))]]

y_raw = df[target_cols]
from sklearn.preprocessing import MinMaxScaler

X_scaler = MinMaxScaler()
y_scaler = MinMaxScaler()

X_scaled = X_scaler.fit_transform(X_raw)
y_scaled = y_scaler.fit_transform(y_raw)
INPUT_WINDOW = 12   # 2 hours
HORIZON = 6         # 1 hour ahead
def create_sequences(X, y, window, horizon):
    X_seq, y_seq = [], []
    for i in range(len(X) - window - horizon):
        X_seq.append(X[i:i+window])
        y_seq.append(y[i+window+horizon-1])
    return np.array(X_seq), np.array(y_seq)
X_seq, y_seq = create_sequences(
    X_scaled, y_scaled, INPUT_WINDOW, HORIZON
)

print("X shape:", X_seq.shape)
print("y shape:", y_seq.shape)
split = int(0.8 * len(X_seq))

X_train, X_test = X_seq[:split], X_seq[split:]
y_train, y_test = y_seq[:split], y_seq[split:]

import tensorflow as tf
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import LSTM, Dense, Dropout
model = Sequential([
    LSTM(128, return_sequences=True, input_shape=(X_train.shape[1], X_train.shape[2])),
    Dropout(0.2),

    LSTM(64),
    Dropout(0.2),

    Dense(len(target_cols))
])

model.compile(
    optimizer="adam",
    loss="mse",
    metrics=["mae"]
)

model.summary()
history = model.fit(
    X_train, y_train,
    epochs=40,
    batch_size=32,
    validation_split=0.1,
    verbose=1
)

# Save Model and Scalers
print("Saving model and scalers...")
model.save("lstm_model.h5")
joblib.dump(X_scaler, "X_scaler.pkl")
joblib.dump(y_scaler, "y_scaler.pkl")
print("Model saved to lstm_model.h5")
print("Scalers saved to X_scaler.pkl and y_scaler.pkl")
from sklearn.metrics import mean_squared_error, mean_absolute_error
y_pred = model.predict(X_test)

# Inverse scaling
y_test_inv = y_scaler.inverse_transform(y_test)
y_pred_inv = y_scaler.inverse_transform(y_pred)

rmse = np.sqrt(mean_squared_error(y_test_inv, y_pred_inv))
mae = mean_absolute_error(y_test_inv, y_pred_inv)

print("RMSE:", rmse)
print("MAE:", mae)
def recursive_predict(model, last_window, steps, target_feature_indices):
    """Recursively predict future steps by rolling the input window.

    Only the feature positions corresponding to the prediction targets
    are updated in the last time step of the window.
    """
    predictions = []
    current_window = last_window.copy()

    for _ in range(steps):
        pred = model.predict(current_window[np.newaxis, :, :])
        pred_vec = pred[0]
        predictions.append(pred_vec)

        # Shift window and update only target feature columns
        current_window = np.roll(current_window, -1, axis=0)
        for idx, feat_idx in enumerate(target_feature_indices):
            current_window[-1, feat_idx] = pred_vec[idx]

    return np.array(predictions)
# Map each target column to its index in the feature portion of X
feature_index_map = {col: i for i, col in enumerate(X_raw.columns)}

target_feature_indices = [
    feature_index_map[col] for col in target_cols
]


last_input = X_seq[-1]
future_preds_scaled = recursive_predict(model, last_input, 6, target_feature_indices)

future_preds = y_scaler.inverse_transform(future_preds_scaled)

print("Next 1-hour predictions:")
print(future_preds)

def recursive_predict_debug(model, last_window, steps, target_feature_indices):
    current_window = last_window.copy()

    for step in range(steps):
        print(f"\nSTEP {step+1}")
        print("Input (last timestep before prediction):")
        print(current_window[-1, target_feature_indices])

        pred = model.predict(current_window[np.newaxis, :, :], verbose=0)[0]

        print("Prediction:")
        print(pred)

        current_window = np.roll(current_window, -1, axis=0)

        for i, idx in enumerate(target_feature_indices):
            current_window[-1, idx] = pred[i]

        print("New input (after feeding prediction):")
        print(current_window[-1, target_feature_indices])

recursive_predict_debug(model, X_seq[-1], 3, target_feature_indices)

import matplotlib.pyplot as plt

plt.figure()
plt.plot(y_test_inv[:, 0], label="Actual CPU")
plt.plot(y_pred_inv[:, 0], label="Predicted CPU")
plt.xlabel("Time Steps")
plt.ylabel("CPU Utilization (%)")
plt.title("Actual vs Predicted CPU Utilization")
plt.legend()
plt.show()

time_steps = ["T+10m", "T+20m", "T+30m", "T+40m", "T+50m", "T+60m"]

plt.figure()
plt.plot(time_steps, future_preds[:, 0], marker='o')
plt.xlabel("Future Time")
plt.ylabel("CPU Utilization (%)")
plt.title("1-Hour Ahead CPU Utilization Forecast")
plt.show()

plt.figure()
plt.plot(time_steps, future_preds[:, 0], label="CPU (%)")
plt.plot(time_steps, future_preds[:, 1], label="Memory (MB)")
plt.plot(time_steps, future_preds[:, 3], label="Latency (ms)")
plt.xlabel("Future Time")
plt.ylabel("Value")
plt.title("Multi-Metric Workload Forecast (1 Hour)")
plt.legend()
plt.show()

scaled_cpu = []

current_window = X_seq[-1].copy()

for _ in range(6):
    pred = model.predict(current_window[np.newaxis, :, :], verbose=0)[0]
    scaled_cpu.append(pred[0])  # CPU only

    current_window = np.roll(current_window, -1, axis=0)
    current_window[-1, target_feature_indices[0]] = pred[0]

plt.figure()
plt.plot(scaled_cpu, marker='o')
plt.xlabel("Prediction Step")
plt.ylabel("Scaled CPU Value")
plt.title("Recursive CPU Prediction Feedback Loop")
plt.show()

errors = y_test_inv[:, 0] - y_pred_inv[:, 0]

plt.figure()
plt.hist(errors, bins=30)
plt.xlabel("Prediction Error")
plt.ylabel("Frequency")
plt.title("CPU Prediction Error Distribution")
plt.show()
