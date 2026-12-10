import java.util.*;

/**
 * Performance benchmark comparing Dijkstra's Algorithm O((V + E) log V)
 * against Bellman-Ford O(V * E) on synthetic sparse hospital campus networks.
 */
public class BenchmarkRunner {

    private static final long RANDOM_SEED = 42L;
    private static final int TRIALS = 5;
    private static final int[] GRAPH_SIZES = {100, 250, 500, 1000, 1500, 2000};

    public static void main(String[] args) {
        System.out.println("=== Routing Algorithm Benchmark: Dijkstra vs. Bellman-Ford ===");
        System.out.println("Graph Model : Sparse Directed Campus (~4 edges/node, ~10% offline units)");
        System.out.println("Methodology : Fixed seed (" + RANDOM_SEED + "), JVM warmup, " + TRIALS + " averaged trials per size\n");

        // Warm up the JVM JIT compiler so startup overhead does not skew the first measurement
        warmUpJvm();

        System.out.printf("%-10s | %-10s | %-18s | %-20s | %-12s | %-18s%n",
                "Nodes (V)", "Edges (E)", "Dijkstra Avg (ms)", "Bellman-Ford Avg (ms)", "Speedup", "Result Parity");
        System.out.println("----------------------------------------------------------------------------------------------------");

        for (int size : GRAPH_SIZES) {
            Random rng = new Random(RANDOM_SEED + size);
            List<CampusNode> nodes = new ArrayList<>(size);
            CampusGraph graph = buildSyntheticCampus(size, nodes, rng);

            CampusNode start = nodes.get(0);
            CampusNode target = nodes.get(size - 1);

            // Benchmark Dijkstra's Algorithm
            CampusGraph.RoutingResult dijkstraResult = null;
            long dijkstraTotalNanos = 0;
            for (int t = 0; t < TRIALS; t++) {
                long t0 = System.nanoTime();
                dijkstraResult = graph.findShortestPath(start, target);
                long t1 = System.nanoTime();
                dijkstraTotalNanos += (t1 - t0);
            }

            // Benchmark Bellman-Ford Algorithm
            CampusGraph.RoutingResult bellmanFordResult = null;
            long bellmanFordTotalNanos = 0;
            for (int t = 0; t < TRIALS; t++) {
                long t0 = System.nanoTime();
                bellmanFordResult = graph.findShortestPathBellmanFord(start, target);
                long t1 = System.nanoTime();
                bellmanFordTotalNanos += (t1 - t0);
            }

            double dijkstraAvgMs = (dijkstraTotalNanos / (double) TRIALS) / 1_000_000.0;
            double bellmanFordAvgMs = (bellmanFordTotalNanos / (double) TRIALS) / 1_000_000.0;
            double speedup = bellmanFordAvgMs / dijkstraAvgMs;

            boolean costsMatch = dijkstraResult.isReachable == bellmanFordResult.isReachable
                    && dijkstraResult.totalCost == bellmanFordResult.totalCost;
            String parityLabel = costsMatch
                    ? "MATCH (cost=" + dijkstraResult.totalCost + ")"
                    : "MISMATCH!";

            int vCount = graph.getNodeCount();
            int eCount = graph.getEdgeCount();

            System.out.printf("%-10d | %-10d | %-18.4f | %-20.4f | %-11.2fx | %-18s%n",
                    vCount, eCount, dijkstraAvgMs, bellmanFordAvgMs, speedup, parityLabel);
        }
    }

    /**
     * Runs both algorithms several times before timing begins so Java's JIT
     * compiler optimizes both code paths equally.
     */
    private static void warmUpJvm() {
        Random rng = new Random(RANDOM_SEED);
        List<CampusNode> nodes = new ArrayList<>(200);
        CampusGraph warmupGraph = buildSyntheticCampus(200, nodes, rng);
        CampusNode start = nodes.get(0);
        CampusNode target = nodes.get(nodes.size() - 1);

        for (int i = 0; i < 5; i++) {
            warmupGraph.findShortestPath(start, target);
            warmupGraph.findShortestPathBellmanFord(start, target);
        }
    }

    /**
     * Constructs a realistic sparse directed hospital graph with guaranteed connectivity
     * even after ~10% of interior odd-indexed nodes are deactivated to simulate outages.
     */
    private static CampusGraph buildSyntheticCampus(int nodeCount, List<CampusNode> outNodes, Random rng) {
        CampusGraph graph = new CampusGraph();

        for (int i = 0; i < nodeCount; i++) {
            CampusNode node = new CampusNode("Unit_" + i);
            outNodes.add(node);
            graph.addNode(node);
        }

        for (int i = 0; i < nodeCount; i++) {
            CampusNode current = outNodes.get(i);

            // Primary forward corridor
            if (i + 1 < nodeCount) {
                graph.addEdge(current, outNodes.get(i + 1), 1 + rng.nextInt(20));
            }
            // Bypass corridor (keeps even-indexed backbone reachable when odd nodes go offline)
            if (i + 2 < nodeCount) {
                graph.addEdge(current, outNodes.get(i + 2), 1 + rng.nextInt(20));
            }
            // Two additional random cross-campus corridors
            for (int r = 0; r < 2; r++) {
                int destIdx = rng.nextInt(nodeCount);
                if (destIdx != i) {
                    graph.addEdge(current, outNodes.get(destIdx), 1 + rng.nextInt(20));
                }
            }
        }

        // Deactivate ~10% of interior odd-indexed nodes to exercise RouteEdge.isPassable()
        for (int i = 1; i < nodeCount - 1; i += 2) {
            if (rng.nextDouble() < 0.10) {
                outNodes.get(i).setActive(false);
            }
        }

        return graph;
    }
}