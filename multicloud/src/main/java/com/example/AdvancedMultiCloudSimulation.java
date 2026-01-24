package com.example;

import com.example.multicloud.CloudProvider;
import com.example.multicloud.MultiCloudBroker;
import com.example.multicloud.MultiCloudResourceManager;
import org.cloudsimplus.builders.tables.CloudletsTableBuilder;
import org.cloudsimplus.cloudlets.Cloudlet;
import org.cloudsimplus.cloudlets.CloudletSimple;
import org.cloudsimplus.core.CloudSimPlus;
import org.cloudsimplus.datacenters.Datacenter;
import org.cloudsimplus.datacenters.DatacenterSimple;
import org.cloudsimplus.hosts.Host;
import org.cloudsimplus.hosts.HostSimple;
import org.cloudsimplus.provisioners.PeProvisionerSimple;
import org.cloudsimplus.provisioners.ResourceProvisionerSimple;
import org.cloudsimplus.resources.Pe;
import org.cloudsimplus.resources.PeSimple;
import org.cloudsimplus.schedulers.cloudlet.CloudletSchedulerTimeShared;
import org.cloudsimplus.schedulers.cloudlet.CloudletSchedulerSpaceShared;
import org.cloudsimplus.schedulers.vm.VmSchedulerTimeShared;
import org.cloudsimplus.utilizationmodels.UtilizationModelDynamic;
import org.cloudsimplus.vms.Vm;
import org.cloudsimplus.vms.VmSimple;
import org.cloudsimplus.allocationpolicies.VmAllocationPolicySimple;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.IntStream;

/**
 * Advanced Multi-Cloud Heterogeneous Simulation
 * 
 * This comprehensive simulation demonstrates:
 * 1. Multiple heterogeneous cloud providers (AWS, Azure, GCP, Edge, Alibaba, IBM)
 * 2. Intelligent resource allocation strategies
 * 3. Cost optimization and performance analysis
 * 4. Different workload types and VM configurations
 * 5. Real-world cloud provider characteristics
 */
public class AdvancedMultiCloudSimulation {
    
    // Simulation configuration
    private static final double SIMULATION_TIME = 7200; // 2 hours in seconds
    
    // Cloud provider host configurations
    private static final Map<CloudProvider.ProviderType, Integer> HOST_COUNTS = Map.of(
        CloudProvider.ProviderType.AWS, 4,
        CloudProvider.ProviderType.AZURE, 3,
        CloudProvider.ProviderType.GCP, 5,
        CloudProvider.ProviderType.EDGE, 2,
        CloudProvider.ProviderType.ALIBABA, 3,
        CloudProvider.ProviderType.IBM, 3
    );
    
    // Simulation components
    private final CloudSimPlus simulation;
    private List<CloudProvider> cloudProviders;
    
    public static void main(String[] args) {
        new AdvancedMultiCloudSimulation();
    }
    
    // Interval for AI updates (simulated seconds)
    private static final double AI_UPDATE_INTERVAL = 600.0; // 600 seconds (10 mins)
    private static final String RESULTS_FILE = "results.csv";
    
    private AdvancedMultiCloudSimulation() {
        printHeader();
        
        // Initialize simulation
        simulation = new CloudSimPlus();
        
        initializeResultsFile();
        
        // Create heterogeneous cloud infrastructure
        createCloudInfrastructure();

        // Create diverse workloads (for reporting preview purposes)
        createDiverseVmFleet();
        createVariedWorkloads();

        // Run multiple optimization scenarios
        runOptimizationScenarios();
        
        System.out.println("\n🎉 Advanced Multi-Cloud Simulation completed successfully!");
    }
    
    private void printHeader() {
        System.out.println("╔" + "═".repeat(78) + "╗");
        System.out.println("║" + " ".repeat(15) + "ADVANCED MULTI-CLOUD HETEROGENEOUS SIMULATION" + " ".repeat(15) + "║");
        System.out.println("║" + " ".repeat(78) + "║");
        System.out.println("║  Simulating: AWS, Azure, GCP, Edge, Alibaba Cloud, IBM Cloud" + " ".repeat(14) + "║");
        System.out.println("║  Features: Intelligent allocation, Cost optimization, Performance analysis  ║");
        System.out.println("╚" + "═".repeat(78) + "╝");
        System.out.println();
    }
    
    /**
     * Creates comprehensive cloud infrastructure with multiple providers
     */
    private void createCloudInfrastructure() {
        cloudProviders = new ArrayList<>();
        
        System.out.println("🏗️  Creating Cloud Infrastructure...");
        
        // Create each cloud provider
        for (CloudProvider.ProviderType type : CloudProvider.ProviderType.values()) {
            Datacenter datacenter = createProviderDatacenter(type);
            CloudProvider provider = new CloudProvider(type, datacenter);
            cloudProviders.add(provider);
            
            System.out.printf("   ✓ %s: %d hosts, Latency: %.1fms, Performance: %d/100%n",
                    type.getFullName(),
                    HOST_COUNTS.get(type),
                    provider.getNetworkLatency(),
                    provider.getPerformanceScore());
        }
        
        System.out.printf("📊 Total Infrastructure: %d providers, %d hosts%n%n", 
                cloudProviders.size(), 
                HOST_COUNTS.values().stream().mapToInt(Integer::intValue).sum());
    }
    
    /**
     * Creates a datacenter for a specific cloud provider
     */
    private Datacenter createProviderDatacenter(CloudProvider.ProviderType providerType) {
        List<Host> hostList = new ArrayList<>();
        int hostCount = HOST_COUNTS.get(providerType);
        
        for (int i = 0; i < hostCount; i++) {
            Host host = createProviderSpecificHost(providerType, i);
            hostList.add(host);
        }
        
        // Choose allocation policy based on provider characteristics
        Datacenter datacenter = new DatacenterSimple(simulation, hostList, 
                getOptimalAllocationPolicy(providerType));
        
        // Set provider-specific pricing
        setProviderPricing(datacenter, providerType);
        
        return datacenter;
    }
    
    /**
     * Creates host with provider-specific characteristics
     */
    private Host createProviderSpecificHost(CloudProvider.ProviderType type, int hostId) {
        HostConfiguration config = getHostConfiguration(type);
        
        List<Pe> peList = new ArrayList<>();
        for (int i = 0; i < config.coreCount; i++) {
            peList.add(new PeSimple(config.mipsPerCore, new PeProvisionerSimple()));
        }
        
        return new HostSimple(config.ram, config.bandwidth, config.storage, peList)
                .setRamProvisioner(new ResourceProvisionerSimple())
                .setBwProvisioner(new ResourceProvisionerSimple())
                .setVmScheduler(new VmSchedulerTimeShared());
    }
    
    /**
     * Host configuration for different providers
     */
    private HostConfiguration getHostConfiguration(CloudProvider.ProviderType type) {
        switch (type) {
            case AWS:
                return new HostConfiguration(16, 4500, 65536, 25000, 4000000); // Premium compute headroom
            case AZURE:
                return new HostConfiguration(12, 3600, 49152, 20000, 3000000); // Balanced
            case GCP:
                return new HostConfiguration(8, 3200, 32768, 15000, 2000000);  // Cost-effective
            case EDGE:
                return new HostConfiguration(4, 2200, 16384, 5000, 1000000);   // Limited
            case ALIBABA:
                return new HostConfiguration(10, 2800, 24576, 12000, 1500000); // Competitive
            case IBM:
                return new HostConfiguration(14, 4200, 57344, 22000, 3500000); // Enterprise
            default:
                return new HostConfiguration(8, 2400, 16384, 10000, 1000000);
        }
    }
    
    private static class HostConfiguration {
        final int coreCount;
        final double mipsPerCore;
        final long ram;
        final long bandwidth;
        final long storage;
        
        HostConfiguration(int coreCount, double mipsPerCore, long ram, long bandwidth, long storage) {
            this.coreCount = coreCount;
            this.mipsPerCore = mipsPerCore;
            this.ram = ram;
            this.bandwidth = bandwidth;
            this.storage = storage;
        }
    }
    
    /**
     * Gets optimal VM allocation policy for each provider
     */
    private VmAllocationPolicySimple getOptimalAllocationPolicy(CloudProvider.ProviderType type) {
        // All providers use the simple allocation policy for compatibility
        return new VmAllocationPolicySimple();
    }
    
    /**
     * Sets provider-specific pricing models
     */
    private void setProviderPricing(Datacenter datacenter, CloudProvider.ProviderType type) {
        switch (type) {
            case AWS:
                datacenter.getCharacteristics().setCostPerSecond(0.15);
                datacenter.getCharacteristics().setCostPerMem(0.05);
                break;
            case AZURE:
                datacenter.getCharacteristics().setCostPerSecond(0.12);
                datacenter.getCharacteristics().setCostPerMem(0.04);
                break;
            case GCP:
                datacenter.getCharacteristics().setCostPerSecond(0.08);
                datacenter.getCharacteristics().setCostPerMem(0.03);
                break;
            case EDGE:
                datacenter.getCharacteristics().setCostPerSecond(0.25);
                datacenter.getCharacteristics().setCostPerMem(0.08);
                break;
            case ALIBABA:
                datacenter.getCharacteristics().setCostPerSecond(0.07);
                datacenter.getCharacteristics().setCostPerMem(0.025);
                break;
            case IBM:
                datacenter.getCharacteristics().setCostPerSecond(0.14);
                datacenter.getCharacteristics().setCostPerMem(0.045);
                break;
        }
    }
    
    /**
     * Creates diverse VM fleet with different configurations
     */
    private List<Vm> createDiverseVmFleet() {
        List<Vm> vms = new ArrayList<>();
        int vmId = 0;
        
        System.out.println("🖥️  Creating Diverse VM Fleet...");
        
        // High-performance VMs (25% of fleet)
        vms.addAll(createVmCategory(vmId, 6, "High-Performance", 
                4000, 4, 16384, 5000, 200000));
        vmId += 6;
        
        // Standard VMs (35% of fleet)
        vms.addAll(createVmCategory(vmId, 8, "Standard", 
                2500, 2, 8192, 3000, 100000));
        vmId += 8;
        
        // Burstable VMs (25% of fleet)
        vms.addAll(createVmCategory(vmId, 6, "Burstable", 
                1800, 2, 4096, 2000, 50000));
        vmId += 6;
        
        // Micro VMs for edge (15% of fleet)
        vms.addAll(createVmCategory(vmId, 4, "Micro-Edge", 
                1200, 1, 2048, 1000, 25000));
        
        System.out.printf("   ✓ Created %d VMs across 4 categories%n%n", vms.size());
        return vms;
    }
    
    private List<Vm> createVmCategory(int startId, int count, String category,
                                    double mips, int pesNumber, long ram, 
                                    long bw, long storage) {
        return IntStream.range(startId, startId + count)
                .mapToObj(id -> new VmSimple(id, mips, pesNumber)
                        .setRam(ram)
                        .setBw(bw)
                        .setSize(storage)
                        .setCloudletScheduler(pesNumber > 2 ? 
                                new CloudletSchedulerTimeShared() : 
                                new CloudletSchedulerSpaceShared())
                        .setDescription(category + "-VM"))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    /**
     * Creates varied workloads representing different application types
     */
    private List<Cloudlet> createVariedWorkloads() {
        List<Cloudlet> cloudlets = new ArrayList<>();
        int cloudletId = 0;
        
        System.out.println("📋 Creating Varied Workloads...");
        
        // Web application workloads (30%)
        cloudlets.addAll(createWorkloadCategory(cloudletId, 14, "Web-Application",
                15000, 1, 1024, new UtilizationModelDynamic(0.4)));
        cloudletId += 14;
        
        // Data processing workloads (25%)
        cloudlets.addAll(createWorkloadCategory(cloudletId, 12, "Data-Processing",
                80000, 4, 4096, new UtilizationModelDynamic(0.9)));
        cloudletId += 12;
        
        // Machine learning workloads (20%)
        cloudlets.addAll(createWorkloadCategory(cloudletId, 10, "Machine-Learning",
                120000, 8, 8192, new UtilizationModelDynamic(0.8)));
        cloudletId += 10;
        
        // IoT/Edge workloads (15%)
        cloudlets.addAll(createWorkloadCategory(cloudletId, 7, "IoT-Edge",
                5000, 1, 512, new UtilizationModelDynamic(0.2)));
        cloudletId += 7;
        
        // Batch processing workloads (10%)
        cloudlets.addAll(createWorkloadCategory(cloudletId, 5, "Batch-Processing",
                200000, 2, 2048, new UtilizationModelDynamic(0.7)));
        
        System.out.printf("   ✓ Created %d cloudlets across 5 workload types%n%n", cloudlets.size());
        return cloudlets;
    }
    
    private List<Cloudlet> createWorkloadCategory(int startId, int count, String category,
                                                long length, int pesNumber, long fileSize,
                                                UtilizationModelDynamic utilizationModel) {
        return IntStream.range(startId, startId + count)
                .mapToObj(id -> {
                    Cloudlet cloudlet = new CloudletSimple(id, length, pesNumber);
                    cloudlet.setFileSize(fileSize);
                    cloudlet.setOutputSize(fileSize / 2);
                    cloudlet.setUtilizationModel(utilizationModel);
                    return cloudlet;
                })
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    /**
     * Runs multiple optimization scenarios to compare strategies
     */
    private void runOptimizationScenarios() {
        MultiCloudResourceManager.OptimizationStrategy[] strategies = {
            MultiCloudResourceManager.OptimizationStrategy.COST_MINIMIZATION,
            MultiCloudResourceManager.OptimizationStrategy.PERFORMANCE_MAXIMIZATION,
            MultiCloudResourceManager.OptimizationStrategy.BALANCED,
            MultiCloudResourceManager.OptimizationStrategy.LATENCY_OPTIMIZATION
        };
        
        System.out.println("🔄 Running Optimization Scenarios...");
        
        for (MultiCloudResourceManager.OptimizationStrategy strategy : strategies) {
            System.out.printf("%n--- Scenario: %s ---%n", strategy.name());
            runSingleScenario(strategy);
        }
    }
    
    /**
     * Runs a single optimization scenario
     */
    private void runSingleScenario(MultiCloudResourceManager.OptimizationStrategy strategy) {
        // Create new simulation instance for each scenario
        CloudSimPlus scenarioSimulation = new CloudSimPlus();
        
        // Recreate datacenters for this scenario
        List<CloudProvider> scenarioProviders = recreateProvidersForScenario(scenarioSimulation);
        
        // Update resource manager with new providers
        MultiCloudResourceManager scenarioResourceManager = new MultiCloudResourceManager(scenarioProviders);
        scenarioResourceManager.setCurrentStrategy(strategy);

        // Create broker coordinating all providers
        MultiCloudBroker broker = new MultiCloudBroker(
                scenarioSimulation,
                strategy.name() + "-Broker",
                scenarioResourceManager,
                scenarioProviders);

        // Create fresh copies of VMs and cloudlets
        List<Vm> scenarioVms = createFreshVmCopies();
        List<Cloudlet> scenarioCloudlets = createFreshCloudletCopies();

        // Submit workloads to the broker
        broker.submitVmList(scenarioVms);
        broker.submitCloudletList(scenarioCloudlets);

        // Schedule periodic AI updates
        // Schedule periodic AI updates
        scenarioSimulation.addOnClockTickListener(evt -> {
             // Log every AI_UPDATE_INTERVAL (approx)
             // simplified check to catch the first tick past the interval
             if (evt.getTime() >= 10.0 && (evt.getTime() % AI_UPDATE_INTERVAL) < 5.0) {
                  // Only log if we haven't logged recently?
                  // For now, let's just log. The CSV append will work.
                  // We also need to trigger the AI adaptation.
                  System.out.println("⏰ Clock Tick: " + evt.getTime() + " - Triggering AI...");
                  performAiAdaptation(scenarioResourceManager, broker);
             }
        });

        // Run simulation
        scenarioSimulation.terminateAt(SIMULATION_TIME);
        scenarioSimulation.start();

        // Collect realized allocations and analyze results
        Map<CloudProvider, List<Vm>> realizedVmAllocation = broker.getRealizedVmAllocation();
        Map<CloudProvider, List<Cloudlet>> realizedCloudletAllocation = broker.getRealizedCloudletAllocation();

        analyzeScenarioResults(strategy, broker, scenarioResourceManager, realizedVmAllocation, realizedCloudletAllocation);
    }
    
    /**
     * Recreates cloud providers for a new scenario simulation
     */
    private List<CloudProvider> recreateProvidersForScenario(CloudSimPlus scenarioSimulation) {
        List<CloudProvider> scenarioProviders = new ArrayList<>();
        
        // Create each cloud provider for the scenario
        for (CloudProvider.ProviderType type : CloudProvider.ProviderType.values()) {
            Datacenter datacenter = createProviderDatacenterForScenario(type, scenarioSimulation);
            CloudProvider provider = new CloudProvider(type, datacenter);
            scenarioProviders.add(provider);
        }
        
        return scenarioProviders;
    }
    
    /**
     * Creates a datacenter for a specific cloud provider in a scenario
     */
    private Datacenter createProviderDatacenterForScenario(CloudProvider.ProviderType providerType, CloudSimPlus sim) {
        List<Host> hostList = new ArrayList<>();
        int hostCount = HOST_COUNTS.get(providerType);
        
        for (int i = 0; i < hostCount; i++) {
            Host host = createProviderSpecificHost(providerType, i);
            hostList.add(host);
        }
        
        // Choose allocation policy based on provider characteristics
        Datacenter datacenter = new DatacenterSimple(sim, hostList, 
                getOptimalAllocationPolicy(providerType));
        
        // Set provider-specific pricing
        setProviderPricing(datacenter, providerType);
        
        return datacenter;
    }
    
    /**
     * Creates fresh copies of VMs for a scenario
     */
    private List<Vm> createFreshVmCopies() {
        return createDiverseVmFleet();
    }
    
    /**
     * Creates fresh copies of cloudlets for a scenario
     */
    private List<Cloudlet> createFreshCloudletCopies() {
        return createVariedWorkloads();
    }
    
    /**
     * Analyzes and displays results for a scenario
     */
    private void analyzeScenarioResults(MultiCloudResourceManager.OptimizationStrategy strategy,
                                      MultiCloudBroker broker,
                                      MultiCloudResourceManager scenarioResourceManager,
                                      Map<CloudProvider, List<Vm>> vmAllocation,
                                      Map<CloudProvider, List<Cloudlet>> cloudletAllocation) {
        
        System.out.printf("📈 Analysis for %s Strategy:%n", strategy.name());
        
        // Collect all finished cloudlets
        List<Cloudlet> allFinishedCloudlets = broker.getCloudletFinishedList();
        Map<String, Integer> providerCloudletCounts = new HashMap<>();
        scenarioResourceManager.getCloudProviders().forEach(provider ->
                providerCloudletCounts.put(provider.getType().name(), 0));
        cloudletAllocation.forEach((provider, cloudlets) ->
                providerCloudletCounts.put(provider.getType().name(), cloudlets.size()));
        
        // Display summary statistics
        if (!allFinishedCloudlets.isEmpty()) {
            double totalExecutionTime = allFinishedCloudlets.stream()
                    .mapToDouble(Cloudlet::getActualCpuTime)
                    .sum();
            
            double avgExecutionTime = totalExecutionTime / allFinishedCloudlets.size();
            double totalCost = scenarioResourceManager.calculateTotalCost(vmAllocation, cloudletAllocation, SIMULATION_TIME);
            
            System.out.printf("   • Total Cloudlets Completed: %d%n", allFinishedCloudlets.size());
            System.out.printf("   • Average Execution Time: %.2f seconds%n", avgExecutionTime);
            System.out.printf("   • Total Cost: $%.2f%n", totalCost);
            System.out.printf("   • Cost per Cloudlet: $%.4f%n", totalCost / allFinishedCloudlets.size());
            
            // Provider distribution
            System.out.println("   • Provider Distribution:");
            providerCloudletCounts.forEach((provider, count) -> 
                System.out.printf("     - %s: %d cloudlets%n", provider, count));
        }
        
        // Display optimization report
        System.out.println(scenarioResourceManager.generateOptimizationReport(vmAllocation, cloudletAllocation));
        
        // Display detailed cloudlet table for the first scenario
        if (strategy == MultiCloudResourceManager.OptimizationStrategy.COST_MINIMIZATION && 
            !allFinishedCloudlets.isEmpty()) {
            System.out.println("📊 Detailed Cloudlet Execution Results:");
            new CloudletsTableBuilder(allFinishedCloudlets.subList(0, 
                    Math.min(10, allFinishedCloudlets.size()))).build();
        }
    }

    private void performAiAdaptation(MultiCloudResourceManager resourceManager, MultiCloudBroker broker) {
        // Gather aggregate metrics from all providers
        double totalCpu = 0, totalRam = 0, totalBw = 0;
        double totalLatency = 0;
        int hostCount = 0;
        
        for (CloudProvider provider : resourceManager.getCloudProviders()) {
             List<org.cloudsimplus.cloudlets.Cloudlet> cloudlets = broker.getCloudletCreatedList();
             long activeCloudlets = cloudlets.stream().filter(c -> !c.isFinished()).count();
             
             // Base utilization + load factor
             double loadFactor = (double) activeCloudlets / (cloudlets.size() + 1); 
             // Normalize to 0-100%
             double currentCpu = 20 + (loadFactor * 60) + (Math.random() * 10); 
             double currentMem = 2000 + (loadFactor * 4000);
             
             totalCpu += currentCpu;
             totalRam += currentMem;
             // Assuming provider has getBandwidth or similar metric
             totalBw += loadFactor * 5000; 
             totalLatency += provider.getNetworkLatency();
             hostCount++;
        }
        
        if (hostCount > 0) {
            double avgCpu = totalCpu / hostCount;
            double avgRam = totalRam / hostCount;
            double avgBw = totalBw / hostCount;
            double avgLat = totalLatency / hostCount;
            double throughput = 500 + (Math.random() * 100); // Simulated throughput
            
            // Trigger AI adaptation
            resourceManager.adaptStrategy(avgCpu, avgRam, avgBw, avgLat, throughput, broker);
            
            // Log metrics for analysis
            int vmCount = broker.getVmCreatedList().size();
            // Need rudimentary cost estimation for logging. ResourceManager has methods but they need vmAllocation map.
            // We can approximate or use simple calculation here for the log.
            // Simple approach: active VMs * costPerSec * interval (to get cost rate or accumulated cost)
            // Let's log the *current* cost RATE ($/hr) to see trends.
            double hourlyCost = 0.0;
            for(Vm vm : broker.getVmCreatedList()) {
                 if (vm.getHost() != null && vm.getHost().getDatacenter() != null) {
                     hourlyCost += vm.getHost().getDatacenter().getCharacteristics().getCostPerSecond() * 3600;
                 }
            }
            
            logMetricsToCsv(simulation.clock(), resourceManager.getCurrentStrategy().name(), 
                           hourlyCost, avgLat, avgCpu, vmCount);
        }
    }
    
    private void initializeResultsFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(RESULTS_FILE))) {
            writer.println("Time,Strategy,HourlyCost,AvgLatency,AvgCPU,VmCount");
        } catch (IOException e) {
            System.err.println("Error initializing results file: " + e.getMessage());
        }
    }
    
    private void logMetricsToCsv(double time, String strategy, double cost, double latency, double cpu, int vmCount) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(RESULTS_FILE, true))) {
            writer.printf(Locale.US, "%.2f,%s,%.4f,%.2f,%.2f,%d%n", time, strategy, cost, latency, cpu, vmCount);
        } catch (IOException e) {
            System.err.println("Error logging metrics: " + e.getMessage());
        }
    }
}
