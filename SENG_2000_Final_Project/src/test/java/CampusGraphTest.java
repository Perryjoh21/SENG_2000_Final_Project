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
}