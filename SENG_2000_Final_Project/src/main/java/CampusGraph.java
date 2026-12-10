import java.util.*;

/**
 * Represents the hospital routing network using an adjacency list.
 * Implements both Dijkstra's Algorithm and the Bellman-Ford Algorithm to
 * navigate around blocked pathways and support comparative benchmarking.
 */
public class CampusGraph {
    
    // Adjacency list mapping a node to its outgoing edges
    private Map<CampusNode, List<RouteEdge>> adjList;

    public CampusGraph() {
        this.adjList = new HashMap<>();
    }

    // Adds a system element (node) to the network.
    public void addNode(CampusNode node) {
        adjList.putIfAbsent(node, new ArrayList<>());
    }

    /**
     * Creates a directional interface (edge) between two nodes with a specific transit cost.
     */
    public void addEdge(CampusNode source, CampusNode dest, int cost) {
        if (!adjList.containsKey(source)) addNode(source);
        if (!adjList.containsKey(dest)) addNode(dest);
        
        RouteEdge edge = new RouteEdge(dest, cost);
        adjList.get(source).add(edge);
    }

    /**
     * Returns the total number of vertices (V) currently in the graph.
     */
    public int getNodeCount() {
        return adjList.size();
    }

    /**
     * Returns the total number of directed edges (E) currently in the graph.
     */
    public int getEdgeCount() {
        int count = 0;
        for (List<RouteEdge> edges : adjList.values()) {
            count += edges.size();
        }
        return count;
    }

    /**
     * Calculates the shortest path using Dijkstra's Algorithm.
     * Time Complexity: O((V + E) log V) with a binary Min-Heap.
     * Maps directly to the initialization and relaxation logic from the course slides.
     */
    public RoutingResult findShortestPath(CampusNode start, CampusNode target) {
        // Initialization: Set every distance to infinity and predecessor to null
        Map<CampusNode, Integer> distances = new HashMap<>();
        Map<CampusNode, CampusNode> predecessors = new HashMap<>();
        Set<CampusNode> visited = new HashSet<>();
        
        for (CampusNode node : adjList.keySet()) {
            distances.put(node, Integer.MAX_VALUE);
            predecessors.put(node, null);
        }
        
        // Set the start distance to 0
        distances.put(start, 0);

        // Min-Heap priority queue to select the unvisited vertex with the smallest tentative distance
        PriorityQueue<NodeDistance> pq = new PriorityQueue<>();
        pq.offer(new NodeDistance(start, 0));

        while (!pq.isEmpty()) {
            // Select the unvisited vertex with the smallest tentative distance
            CampusNode current = pq.poll().node;

            // Stop if the target is finalized
            if (current.equals(target)) {
                break;
            }

            // Mark the current vertex visited and continue
            if (visited.contains(current)) {
                continue;
            }
            visited.add(current);

            // For each neighbor, calculate: current distance + edge weight
            for (RouteEdge edge : adjList.get(current)) {
                CampusNode neighbor = edge.getDestination();
                
                // Skip inactive nodes or impassable edges (e.g., closed corridors)
                if (!edge.isPassable() || visited.contains(neighbor)) {
                    continue;
                }

                int newDistance = distances.get(current) + edge.getTransitCost();

                // If this total is smaller, update the neighbor's distance and predecessor
                if (newDistance < distances.get(neighbor)) {
                    distances.put(neighbor, newDistance);
                    predecessors.put(neighbor, current);
                    pq.offer(new NodeDistance(neighbor, newDistance));
                }
            }
        }

        return buildRouteResult(start, target, distances, predecessors);
    }

    /**
     * Calculates the shortest path using the Bellman-Ford Algorithm.
     * Time Complexity: O(V * E). Relaxes all passable edges (V - 1) times and
     * performs a V-th pass to verify no negative-weight cycles exist.
     */
    public RoutingResult findShortestPathBellmanFord(CampusNode start, CampusNode target) {
        // Initialization: Set every distance to infinity and predecessor to null
        Map<CampusNode, Integer> distances = new HashMap<>();
        Map<CampusNode, CampusNode> predecessors = new HashMap<>();

        for (CampusNode node : adjList.keySet()) {
            distances.put(node, Integer.MAX_VALUE);
            predecessors.put(node, null);
        }

        // Set the start distance to 0
        distances.put(start, 0);

        int vertexCount = adjList.size();

        // Relax all passable edges (V - 1) times
        for (int i = 0; i < vertexCount - 1; i++) {
            for (Map.Entry<CampusNode, List<RouteEdge>> entry : adjList.entrySet()) {
                CampusNode u = entry.getKey();
                int distU = distances.get(u);

                // Skip unreachable nodes to prevent integer overflow on distU + transitCost
                if (distU == Integer.MAX_VALUE) {
                    continue;
                }

                for (RouteEdge edge : entry.getValue()) {
                    // Skip inactive destination nodes or impassable edges
                    if (!edge.isPassable()) {
                        continue;
                    }

                    CampusNode v = edge.getDestination();
                    int newDistance = distU + edge.getTransitCost();

                    if (newDistance < distances.get(v)) {
                        distances.put(v, newDistance);
                        predecessors.put(v, u);
                    }
                }
            }
        }

        // V-th pass: Check for negative-weight cycles
        for (Map.Entry<CampusNode, List<RouteEdge>> entry : adjList.entrySet()) {
            CampusNode u = entry.getKey();
            int distU = distances.get(u);

            if (distU == Integer.MAX_VALUE) {
                continue;
            }

            for (RouteEdge edge : entry.getValue()) {
                if (!edge.isPassable()) {
                    continue;
                }

                CampusNode v = edge.getDestination();
                if (distU + edge.getTransitCost() < distances.get(v)) {
                    throw new IllegalStateException("Negative-weight cycle detected in campus network.");
                }
            }
        }

        return buildRouteResult(start, target, distances, predecessors);
    }

    /**
     * Follows predecessors backward from the target to the start to reconstruct the route.
     */
    private RoutingResult buildRouteResult(CampusNode start, CampusNode target, 
                                           Map<CampusNode, Integer> distances, 
                                           Map<CampusNode, CampusNode> predecessors) {
        
        Integer wrappedCost = distances.get(target);
        
        // GUARD CLAUSE: If the target is not in the distances map (null), 
        // or the distance is still infinity, the target is unreachable.
        if (wrappedCost == null || wrappedCost == Integer.MAX_VALUE) {
            return new RoutingResult(Collections.emptyList(), -1, false);
        }

        // Now it is 100% safe to auto-unbox to a primitive int
        int totalCost = wrappedCost;
        
        List<CampusNode> path = new ArrayList<>();
        CampusNode step = target;
        
        // Read the path backward
        while (step != null) {
            path.add(step);
            step = predecessors.get(step);
        }
        
        // Reverse the predecessor sequence to read the route from the start
        Collections.reverse(path);
        return new RoutingResult(path, totalCost, true);
    }

    // --- Helper Classes ---

    /**
     * Helper class to store distance and path data for the final output.
     */
    public static class RoutingResult {
        public List<CampusNode> path;
        public int totalCost;
        public boolean isReachable;

        public RoutingResult(List<CampusNode> path, int totalCost, boolean isReachable) {
            this.path = path;
            this.totalCost = totalCost;
            this.isReachable = isReachable;
        }
        
        @Override
        public String toString() {
            if (!isReachable) return "Destination Unreachable.";
            
            StringBuilder sb = new StringBuilder("Shortest Path (Cost: " + totalCost + "): ");
            for (int i = 0; i < path.size(); i++) {
                sb.append(path.get(i).getId());
                if (i < path.size() - 1) sb.append(" -> ");
            }
            return sb.toString();
        }
    }

    /**
     * Wrapper class for the PriorityQueue to sort nodes by their distance.
     * Implements Comparable for the Min-Heap.
     */
    private static class NodeDistance implements Comparable<NodeDistance> {
        CampusNode node;
        int distance;

        public NodeDistance(CampusNode node, int distance) {
            this.node = node;
            this.distance = distance;
        }

        @Override
        public int compareTo(NodeDistance other) {
            return Integer.compare(this.distance, other.distance);
        }
    }
}