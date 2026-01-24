package com.example.ai;

public class TestConnector {
    public static void main(String[] args) {
        System.out.println("Testing CloudAIConnector...");
        CloudAIConnector connector = new CloudAIConnector();
        // cpu, mem, bw, lat, throughput, vmCount, cost
        var response = connector.getPrediction(50.0, 1024.0, 100.0, 20.0, 500.0, 20, 0.5);
        
        if (response != null) {
            System.out.println("Response Received Successfully!");
            System.out.println("Recommended Action: " + response.Recommended_Action);
            if (response.Predicted_State != null) {
                System.out.println("Predicted State: " + response.Predicted_State.toString());
            } else {
                System.out.println("Predicted State: null");
            }
        } else {
            System.err.println("Failed to get prediction.");
        }
    }
}
