/**
 * Main driver to demonstrate the Campus Healthcare Resource Network.
 * Simulates resource routing, alert triage, and dynamic path recalculation
 * using both Dijkstra's and Bellman-Ford algorithms.
 */
public class SimulationDriver {

    public static void main(String[] args) {
        System.out.println("=== Initializing Campus Network ===");
        
        // 1. Initialize System Elements (Nodes)
        CampusNode centralSupply = new CampusNode("Central Supply");
        CampusNode pharmacy = new CampusNode("Pharmacy");
        CampusNode radiology = new CampusNode("Radiology");
        CampusNode icu = new CampusNode("ICU");
        CampusNode er = new CampusNode("Emergency Room");

        // 2. Build the Routing Interface (Graph & Edges)
        CampusGraph campusNetwork = new CampusGraph();
        
        // Primary route: Supply -> Pharmacy -> ICU (Total Cost: 4)
        campusNetwork.addEdge(centralSupply, pharmacy, 2);
        campusNetwork.addEdge(pharmacy, icu, 2);
        
        // Backup route: Supply -> Radiology -> ICU (Total Cost: 8)
        campusNetwork.addEdge(centralSupply, radiology, 5);
        campusNetwork.addEdge(radiology, icu, 3);
        
        // Unrelated ER routes
        campusNetwork.addEdge(er, radiology, 1);
        campusNetwork.addEdge(centralSupply, er, 6);

        // 3. Initialize the Alert Triage Engine (Max-Heap)
        MaxPriorityQueue alertQueue = new MaxPriorityQueue();
        alertQueue.offer(new Alert("Routine Restock: ER Bandages", 20));
        alertQueue.offer(new Alert("CRITICAL: Pharmacy Corridor Chemical Spill", 95));
        alertQueue.offer(new Alert("HVAC Fluctuation in Radiology", 40));

        // 4. Run Baseline Scenario
        System.out.println("\n[SCENARIO 1] Baseline Route Calculation");
        System.out.println("Request: Route crash cart from Central Supply to ICU.");
        CampusGraph.RoutingResult baselineDijkstra = campusNetwork.findShortestPath(centralSupply, icu);
        CampusGraph.RoutingResult baselineBellmanFord = campusNetwork.findShortestPathBellmanFord(centralSupply, icu);
        System.out.println("Dijkstra     -> " + baselineDijkstra.toString());
        System.out.println("Bellman-Ford -> " + baselineBellmanFord.toString());

        // 5. Triage Alerts
        System.out.println("\n[SCENARIO 2] Processing Network Alerts");
        Alert topAlert = alertQueue.poll();
        System.out.println("Highest Priority Alert Pulled: [" + topAlert.getSeverityScore() + "] " + topAlert.getMessage());
        
        // 6. Simulate Network Disruption based on Alert
        System.out.println("Action: Closing Pharmacy Corridor interfaces...");
        CampusNode disconnectedPharmacy = new CampusNode("Pharmacy");
        disconnectedPharmacy.setActive(false); 
        
        // Overwriting the network with the downed node
        CampusGraph faultNetwork = new CampusGraph();
        faultNetwork.addEdge(centralSupply, disconnectedPharmacy, 2);
        faultNetwork.addEdge(disconnectedPharmacy, icu, 2);
        faultNetwork.addEdge(centralSupply, radiology, 5);
        faultNetwork.addEdge(radiology, icu, 3);
        // Mark the edge impassable
        disconnectedPharmacy.setActive(false); // Cascades to edge.isPassable() returning false

        // 7. Recalculate Route
        System.out.println("\n[SCENARIO 3] Dynamic Rerouting");
        System.out.println("Request: Recalculate route to ICU bypassing dead zones.");
        CampusGraph.RoutingResult backupDijkstra = faultNetwork.findShortestPath(centralSupply, icu);
        CampusGraph.RoutingResult backupBellmanFord = faultNetwork.findShortestPathBellmanFord(centralSupply, icu);
        System.out.println("Dijkstra     -> " + backupDijkstra.toString());
        System.out.println("Bellman-Ford -> " + backupBellmanFord.toString());
        
        System.out.println("\nNext Alert in Queue: " + alertQueue.poll().getMessage());
    }
}