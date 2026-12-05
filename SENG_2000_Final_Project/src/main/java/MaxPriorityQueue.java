import java.util.NoSuchElementException;

/**
 * A Max-Heap implementation backed by an array.
 * Ensures the Alert with the highest severity is always processed first.
 */
public class MaxPriorityQueue {
    private Alert[] heap;
    private int size;
    private static final int DEFAULT_CAPACITY = 10;

    public MaxPriorityQueue() {
        this.heap = new Alert[DEFAULT_CAPACITY];
        this.size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int getSize() {
        return size;
    }

    /**
     * Inserts a new Alert into the heap and restores the max-heap property.
     */
    public void offer(Alert alert) {
        if (size == heap.length) {
            resize();
        }
        heap[size] = alert; // Place at the bottom of the tree
        siftUp(size);       // Bubble it up to its correct position
        size++;
    }

    /**
     * Removes and returns the highest priority Alert (the root).
     */
    public Alert poll() {
        if (isEmpty()) {
            throw new NoSuchElementException("Priority Queue is empty.");
        }
        Alert maxAlert = heap[0];
        
        // Move the last element to the root and bubble it down
        heap[0] = heap[size - 1];
        heap[size - 1] = null; // Clear the reference
        size--;
        
        if (size > 0) {
            siftDown(0);
        }
        return maxAlert;
    }

    /**
     * Returns the highest priority Alert without removing it.
     */
    public Alert peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Priority Queue is empty.");
        }
        return heap[0];
    }

    // --- Helper Methods for Heap Index Math ---

    private int parent(int index) { return (index - 1) / 2; }
    private int leftChild(int index) { return (2 * index) + 1; }
    private int rightChild(int index) { return (2 * index) + 2; }

    private void siftUp(int index) {
        // While not at the root and the current alert evaluates as "less than" its parent 
        // (which, based on Alert.compareTo, means it has a HIGHER severity)
        while (index > 0 && heap[index].compareTo(heap[parent(index)]) < 0) {
            swap(index, parent(index));
            index = parent(index);
        }
    }

    private void siftDown(int index) {
        int maxIndex = index;
        int left = leftChild(index);
        int right = rightChild(index);

        // Check if left child has a higher priority than current max
        if (left < size && heap[left].compareTo(heap[maxIndex]) < 0) {
            maxIndex = left;
        }
        // Check if right child has a higher priority than current max
        if (right < size && heap[right].compareTo(heap[maxIndex]) < 0) {
            maxIndex = right;
        }
        // If the largest is not the current index, swap and continue sifting down
        if (maxIndex != index) {
            swap(index, maxIndex);
            siftDown(maxIndex);
        }
    }

    private void swap(int i, int j) {
        Alert temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    private void resize() {
        Alert[] newHeap = new Alert[heap.length * 2];
        System.arraycopy(heap, 0, newHeap, 0, heap.length);
        heap = newHeap;
    }
}