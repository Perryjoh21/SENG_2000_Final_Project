import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import java.util.NoSuchElementException;

public class MaxPriorityQueueTest {

    private MaxPriorityQueue queue;

    @BeforeMethod
    public void setUp() {
        // Initializes a fresh queue before every single test to prevent state leakage
        queue = new MaxPriorityQueue();
    }

    @Test
    public void testStandardTriageOrdering() {
        queue.offer(new Alert("Routine Restock", 10));
        queue.offer(new Alert("Code Blue", 100));
        queue.offer(new Alert("Elevator Jam", 50));

        // The heap should automatically bubble the 100-severity alert to the top
        Assert.assertEquals(queue.poll().getSeverityScore(), 100, "Code Blue should be processed first.");
        Assert.assertEquals(queue.poll().getSeverityScore(), 50, "Elevator Jam should be processed second.");
        Assert.assertEquals(queue.poll().getSeverityScore(), 10, "Routine Restock should be processed last.");
        Assert.assertTrue(queue.isEmpty(), "Queue should be empty after polling all elements.");
    }

    @Test
    public void testPriorityTieBreakerByTimestamp() throws InterruptedException {
        Alert firstAlert = new Alert("Pharmacy Spill", 75);
        // Micro-sleep to guarantee a distinct System.nanoTime() difference
        Thread.sleep(1); 
        Alert secondAlert = new Alert("Radiology Power Dip", 75);

        queue.offer(secondAlert);
        queue.offer(firstAlert);

        // Even though they have the same severity, Pharmacy Spill arrived first
        Assert.assertEquals(queue.poll().getMessage(), "Pharmacy Spill", "First-in should win severity ties.");
    }

    @Test
    public void testCapacityUpperBoundary() {
        // BVA: Testing exactly at the DEFAULT_CAPACITY limit (10 items)
        for (int i = 1; i <= 10; i++) {
            queue.offer(new Alert("Routine Alert " + i, i));
        }
        Assert.assertEquals(queue.getSize(), 10, "Queue should hold exactly 10 items without failing.");
    }

    @Test
    public void testDynamicArrayResizingBoundary() {
        // BVA: Testing exactly 1 value past the DEFAULT_CAPACITY limit
        for (int i = 1; i <= 11; i++) {
            queue.offer(new Alert("Boundary Alert " + i, i));
        }
        Assert.assertEquals(queue.getSize(), 11, "Queue should successfully resize to hold 11 items.");
        Assert.assertEquals(queue.poll().getSeverityScore(), 11, "The max item (11) must remain at the root after array expansion.");
    }

    @Test(expectedExceptions = NoSuchElementException.class)
    public void testEmptyQueueException() {
        // Polling an empty queue should throw the exception rather than returning null or crashing silently
        queue.poll();
    }
}