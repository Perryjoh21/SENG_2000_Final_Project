import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class CampusGraphTest {

    private CampusGraph graph;
    private CampusNode er;
    private CampusNode icu;
    private CampusNode pharmacy;
    private CampusNode supply;

    @BeforeMethod
    public void setUp() {
        // Initializes a fresh graph and nodes to ensure isolated test environments
        graph = new CampusGraph();
        er = new CampusNode("ER");
        icu = new CampusNode("ICU");
        pharmacy = new CampusNode("Pharmacy");
        supply = new CampusNode("Central Supply");
    }

    // --- Dijkstra's Algorithm Tests ---

    @Test
    public void testOptimalPathCalculation() {
        // Setup: ER -> Pharmacy (Cost 5), Pharmacy -> ICU (Cost 5), ER -> ICU (Cost 15)
        graph.addEdge(er, pharmacy, 5);
        graph.addEdge(pharmacy, icu, 5);
        graph.addEdge(er, icu, 15);

        CampusGraph.RoutingResult result = graph.findShortestPath(er, icu);

        Assert.assertTrue(result.isReachable, "ICU should be reachable from ER.");
        Assert.assertEquals(result.totalCost, 10, "Shortest path cost should be exactly 10 (ER -> Pharmacy -> ICU).");
        Assert.assertEquals(result.path.size(), 3, "Path should contain exactly 3 nodes.");
        Assert.assertEquals(result.path.get(1), pharmacy, "The optimal route must pass through the Pharmacy.");
    }

    @Test
    public void testCascadingNodeFailureRerouting() {
        // Setup: ER -> Pharmacy (Cost 5), Pharmacy -> ICU (Cost 5), ER -> ICU (Cost 15)
        graph.addEdge(er, pharmacy, 5);
        graph.addEdge(pharmacy, icu, 5);
        graph.addEdge(er, icu, 15);

        // System Failure: Pharmacy goes offline. 
        // Based on the RouteEdge implementation, this should invalidate the 5-cost path.
        pharmacy.setActive(false);

        CampusGraph.RoutingResult result = graph.findShortestPath(er, icu);

        Assert.assertTrue(result.isReachable, "ICU should still be reachable via the backup route.");
        Assert.assertEquals(result.totalCost, 15, "Cost must recalculate to 15 to reflect the bypassed Pharmacy.");
        Assert.assertEquals(result.path.size(), 2, "Path should contain exactly 2 nodes (ER -> ICU).");
    }

    @Test
    public void testUnreachableDestinationIsolation() {
        // Setup: ER connects to Pharmacy, but Supply is entirely disconnected from the network
        graph.addEdge(er, pharmacy, 5);

        CampusGraph.RoutingResult result = graph.findShortestPath(er, supply);

        Assert.assertFalse(result.isReachable, "Disconnected node should immediately evaluate as unreachable.");
        Assert.assertNotNull(result.path, "Path list should be an empty list, not null, to prevent NPEs.");
        Assert.assertTrue(result.path.isEmpty(), "Unreachable path list must contain exactly 0 nodes.");
    }

    @Test
    public void testZeroDistanceRoutingBoundary() {
        // Boundary Value Analysis: Routing a node to itself
        graph.addEdge(er, pharmacy, 5);

        CampusGraph.RoutingResult result = graph.findShortestPath(er, er);

        Assert.assertTrue(result.isReachable, "A node should always be reachable to itself.");
        Assert.assertEquals(result.totalCost, 0, "Transit cost to the exact same node must evaluate to 0.");
        Assert.assertEquals(result.path.size(), 1, "Path should contain exactly 1 node (itself).");
    }

    // --- Bellman-Ford Algorithm & Parity Tests ---

    @Test
    public void testBellmanFordOptimalPathCalculation() {
        graph.addEdge(er, pharmacy, 5);
        graph.addEdge(pharmacy, icu, 5);
        graph.addEdge(er, icu, 15);

        CampusGraph.RoutingResult result = graph.findShortestPathBellmanFord(er, icu);

        Assert.assertTrue(result.isReachable, "Bellman-Ford: ICU should be reachable from ER.");
        Assert.assertEquals(result.totalCost, 10, "Bellman-Ford: Shortest path cost should be 10.");
        Assert.assertEquals(result.path.size(), 3, "Bellman-Ford: Path should contain exactly 3 nodes.");
        Assert.assertEquals(result.path.get(1), pharmacy, "Bellman-Ford: Optimal route must pass through Pharmacy.");
    }

    @Test
    public void testBellmanFordCascadingNodeFailureRerouting() {
        graph.addEdge(er, pharmacy, 5);
        graph.addEdge(pharmacy, icu, 5);
        graph.addEdge(er, icu, 15);

        pharmacy.setActive(false);

        CampusGraph.RoutingResult result = graph.findShortestPathBellmanFord(er, icu);

        Assert.assertTrue(result.isReachable, "Bellman-Ford: ICU should still be reachable via backup route.");
        Assert.assertEquals(result.totalCost, 15, "Bellman-Ford: Cost must recalculate to 15.");
        Assert.assertEquals(result.path.size(), 2, "Bellman-Ford: Path should contain 2 nodes (ER -> ICU).");
    }

    @Test
    public void testBellmanFordUnreachableDestinationIsolation() {
        graph.addEdge(er, pharmacy, 5);

        CampusGraph.RoutingResult result = graph.findShortestPathBellmanFord(er, supply);

        Assert.assertFalse(result.isReachable, "Bellman-Ford: Disconnected node must evaluate as unreachable.");
        Assert.assertNotNull(result.path, "Bellman-Ford: Path list must not be null.");
        Assert.assertTrue(result.path.isEmpty(), "Bellman-Ford: Unreachable path list must be empty.");
    }

    @Test
    public void testBellmanFordZeroDistanceRoutingBoundary() {
        graph.addEdge(er, pharmacy, 5);

        CampusGraph.RoutingResult result = graph.findShortestPathBellmanFord(er, er);

        Assert.assertTrue(result.isReachable, "Bellman-Ford: A node should always be reachable to itself.");
        Assert.assertEquals(result.totalCost, 0, "Bellman-Ford: Self-routing cost must be 0.");
        Assert.assertEquals(result.path.size(), 1, "Bellman-Ford: Self-routing path must contain 1 node.");
    }

    @Test
    public void testDijkstraAndBellmanFordParity() {
        CampusNode radiology = new CampusNode("Radiology");
        graph.addEdge(supply, pharmacy, 2);
        graph.addEdge(pharmacy, icu, 2);
        graph.addEdge(supply, radiology, 5);
        graph.addEdge(radiology, icu, 3);
        graph.addEdge(supply, er, 6);
        graph.addEdge(er, radiology, 1);

        CampusGraph.RoutingResult dijkstraBaseline = graph.findShortestPath(supply, icu);
        CampusGraph.RoutingResult bfBaseline = graph.findShortestPathBellmanFord(supply, icu);

        Assert.assertEquals(bfBaseline.isReachable, dijkstraBaseline.isReachable);
        Assert.assertEquals(bfBaseline.totalCost, dijkstraBaseline.totalCost,
                "Baseline shortest path cost must match between Dijkstra and Bellman-Ford.");

        // Trigger failure and verify parity on rerouting
        pharmacy.setActive(false);

        CampusGraph.RoutingResult dijkstraReroute = graph.findShortestPath(supply, icu);
        CampusGraph.RoutingResult bfReroute = graph.findShortestPathBellmanFord(supply, icu);

        Assert.assertEquals(bfReroute.isReachable, dijkstraReroute.isReachable);
        Assert.assertEquals(bfReroute.totalCost, dijkstraReroute.totalCost,
                "Rerouted shortest path cost must match between Dijkstra and Bellman-Ford.");
    }
}