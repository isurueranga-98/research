package com.example.ai;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * CloudAIConnector connects the CloudSim Plus simulation to the Python Flask AI server.
 * It sends current cloud metrics and receives predicted future states and recommended actions.
 */
public class CloudAIConnector {
    private static final String SERVER_URL = "http://localhost:5000/predict";
    private final HttpClient client;
    private final Gson gson;

    public CloudAIConnector() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.gson = new Gson();
    }

    /**
     * Sends current metrics to the Python AI server and returns the prediction.
     * 
     * @param cpu CPU Utilization (%)
     * @param mem Memory Usage (MB)
     * @param bw Network Bandwidth (Mbps)
     * @param lat Service Latency (ms)
     * @param throughput Throughput (Requests/sec)
     * @param vmCount Current number of active VMs
     * @param currentCost Current cost per hour ($)
     * @return CloudAIResponse or null if connection fails
     */
    public CloudAIResponse getPrediction(double cpu, double mem, double bw, double lat, double throughput, int vmCount, double currentCost) {
        try {
            JsonObject json = new JsonObject();
            json.addProperty("cpu", cpu);
            json.addProperty("memory", mem);
            json.addProperty("bandwidth", bw);
            json.addProperty("latency", lat);
            json.addProperty("throughput", throughput);
            json.addProperty("vm_count", vmCount);
            json.addProperty("cost", currentCost);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SERVER_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                    .build();

            // Synchronous call (blocking) - appropriate if simulation needs to wait for decision
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return gson.fromJson(response.body(), CloudAIResponse.class);
            } else {
                System.err.println("CloudAIConnector: Server returned error " + response.statusCode());
                return null;
            }

        } catch (Exception e) {
            System.err.println("CloudAIConnector: Connection failed - " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static class CloudAIResponse {
        public PredictedState Predicted_State;
        public String Recommended_Action;

        public static class PredictedState {
            public double Avg_CPU;
            public double Avg_Memory;
            public String Horizon;
            
            @Override
            public String toString() {
                return "CPU=" + Avg_CPU + ", Mem=" + Avg_Memory;
            }
        }
    }
}
