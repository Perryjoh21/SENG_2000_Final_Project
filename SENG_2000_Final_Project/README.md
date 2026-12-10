# Hospital Healthcare Resource & Alert Network

A Java simulation of a fault-tolerant hospital logistics and emergency alert triage system. The project models a healthcare campus as a weighted directed graph to route urgent medical supplies around closed corridors, triages operational alerts using a custom binary Max-Heap, and benchmarks **Dijkstra's Algorithm** against the **Bellman-Ford Algorithm** across large synthetic campus networks.

## Key Features & Data Structures

* **Weighted Directed Graph (`CampusGraph`)**: Implemented with an adjacency list (`Map<CampusNode, List<RouteEdge>>`) for `O(V + E)` space efficiency on sparse hospital floor plans.
* **Decoupled Fault Tolerance (`CampusNode` & `RouteEdge`)**: Each node stores a mutable `isActive` flag, and `RouteEdge.isPassable()` evaluates `isPassable && destination.isActive()`. Taking a department offline immediately blocks all incoming routes to that unit in `O(1)` time without modifying the adjacency list.
* **Shortest-Path Algorithms**:
  * **Dijkstra's Algorithm (`findShortestPath`)**: Uses a binary Min-Heap (`PriorityQueue<NodeDistance>`) to compute shortest paths in `O((V + E) log V)` time.
  * **Bellman-Ford Algorithm (`findShortestPathBellmanFord`)**: Relaxes all passable edges `(V - 1)` times with a `V`-th negative-cycle check in `O(V * E)` time, serving as a comparative baseline.
* **Custom Array-Backed Max-Heap (`MaxPriorityQueue`)**: Built from scratch on a dynamically resizing `Alert[]` array (`DEFAULT_CAPACITY = 10`, `2x` growth via `System.arraycopy`). Supports `O(log n)` `offer()` and `poll()` operations, ordering alerts by descending severity score (`0` to `100`) with FIFO tie-breaking via `System.nanoTime()`.

## System Execution Flow

When running `SimulationDriver`, the program executes four sequential phases:

1. **Network & Triage Initialization**: Builds the 5-unit hospital network (`Central Supply`, `Pharmacy`, `Radiology`, `ICU`, `Emergency Room`) with 6 weighted directed edges in `CampusGraph` and loads 3 initial operational alerts into `MaxPriorityQueue`.
2. **Baseline Logistics**: Runs both Dijkstra and Bellman-Ford from `Central Supply` to `ICU`, computing the optimal baseline route (`Central Supply -> Pharmacy -> ICU`, Total Cost: `4`).
3. **Alert Triage & System Failure**: Polls the highest-severity alert from `MaxPriorityQueue` (`[95] CRITICAL: Pharmacy Corridor Chemical Spill`) and deactivates the `Pharmacy` node (`setActive(false)`), rendering all incoming Pharmacy corridors impassable.
4. **Dynamic Rerouting**: Re-runs both Dijkstra and Bellman-Ford from `Central Supply` to `ICU`, automatically bypassing the offline Pharmacy node and returning the backup route (`Central Supply -> Radiology -> ICU`, Total Cost: `8`), then polls the next alert in the queue.

## Project Structure
```text
.
├── lib/                              # TestNG and dependency JAR files
├── src/
│   ├── main/
│   │   └── java/
│   │       ├── Alert.java            # Operational alert model (Comparable by severity + timestamp)
│   │       ├── BenchmarkRunner.java  # Multi-scale Dijkstra vs. Bellman-Ford performance harness
│   │       ├── CampusGraph.java      # Adjacency-list graph with Dijkstra & Bellman-Ford
│   │       ├── CampusNode.java       # Hospital unit node with dynamic isActive state
│   │       ├── MaxPriorityQueue.java # Custom array-backed binary Max-Heap
│   │       ├── RouteEdge.java        # Weighted directed corridor with passability check
│   │       └── SimulationDriver.java # End-to-end 4-phase functional demonstration
│   └── test/
│       └── java/
│           ├── CampusGraphTest.java      # 9 TestNG tests (Dijkstra, Bellman-Ford, outages, parity)
│           └── MaxPriorityQueueTest.java # 5 TestNG tests (ordering, ties, resize boundaries, empty)
└── README.md
```
## Prerequisites

* **Java Development Kit (JDK)** 11 or higher
* **TestNG** JARs placed in the `lib/` directory (for compiling and running the unit tests)

## How to Compile and Run

Run all commands from the project root directory.

### 1. Compile Main Source Files

```powershell
javac -d bin/main src/main/java/*.java
```

### 2. Run the Functional Simulation

Runs the 5-unit hospital demo showing baseline routing (Cost: `4`), top-alert triage (Severity `95`), Pharmacy shutdown, and dynamic rerouting (Cost: `8`) using both Dijkstra and Bellman-Ford.

```powershell
java -cp bin/main SimulationDriver
```

### 3. Run the Performance Benchmark

Generates sparse directed hospital networks from `100` to `2,000` nodes (~4 edges per node, ~10% offline units) using a fixed random seed (`42L`), performs a JVM warmup pass, averages `5` trials per graph scale, and prints runtime, speedup, and result parity.

```powershell
java -cp bin/main BenchmarkRunner
```

### 4. Compile and Run Unit Tests (TestNG)

**Windows (PowerShell / Command Prompt):**

```powershell
javac -cp "bin/main;lib/*" -d bin/test src/test/java/*.java
java -cp "bin/main;bin/test;lib/*" org.testng.TestNG -testclass CampusGraphTest,MaxPriorityQueueTest
```

**macOS / Linux:**

```bash
javac -cp "bin/main:lib/*" -d bin/test src/test/java/*.java
java -cp "bin/main:bin/test:lib/*" org.testng.TestNG -testclass CampusGraphTest,MaxPriorityQueueTest
```

*(If using VS Code with the Test Runner for Java extension, you can also run `CampusGraphTest` and `MaxPriorityQueueTest` directly from the Testing sidebar.)*

## Testing Summary

The TestNG suite verifies **14 automated unit tests** covering Equivalence Partitioning and Boundary Value Analysis:

| Test Suite | Test Count | Scenarios Verified |
| :--- | :---: | :--- |
| `CampusGraphTest` | 9 | Optimal path calculation, cascading node failure rerouting, unreachable destination isolation, zero-distance self-routing (for both Dijkstra and Bellman-Ford), and multi-node parity |
| `MaxPriorityQueueTest` | 5 | Descending severity ordering, `System.nanoTime()` FIFO tie-breaking, capacity boundary (`10`), dynamic `2x` resize boundary (`11`), and empty-queue `NoSuchElementException` |
