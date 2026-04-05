package graphcoloring;

import sp.ShortestPath;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class GraphColoring {

    private final int V;
    private final int[][] adjMatrix;
    private final int[] colors;
    private final ReentrantLock[] locks;

    private final AtomicInteger minimizationIterations = new AtomicInteger(0);
    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
    private volatile boolean isOptimal = false;

    public GraphColoring(int[][] adjMatrix) {
        this.V = adjMatrix.length;
        this.adjMatrix = adjMatrix;
        this.colors = new int[V];
        this.locks = new ReentrantLock[V];

        // Initialize locks and assign unique colors to each vertex
        for (int i = 0; i < V; i++) {
            locks[i] = new ReentrantLock();
            colors[i] = i;
        }
    }

    public void colorGraph(int numThreads) throws InterruptedException {
        Thread[] threads = new Thread[numThreads];
        Random random = new Random();

        for (int i = 0; i < numThreads; i++) {
            threads[i] = new Thread(() -> {
                while (!isOptimal) {
                    // 1. Randomly choose v
                    int v = random.nextInt(V);

                    // 2. Perform minimization
                    boolean changed = minimize(v);

                    if (changed) {
                        minimizationIterations.incrementAndGet();
                        consecutiveFailures.set(0);
                    } else {
                        int fails = consecutiveFailures.incrementAndGet();
                        // 3. Probabilistic trigger for termination sweep
                        if (fails > V * 5 && !isOptimal) {
                            verifyOptimality();
                        }
                    }
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }
    }

    private boolean minimize(int v) {
        // Determine lock acquisition order to prevent deadlocks
        List<Integer> lockOrder = new ArrayList<>();
        lockOrder.add(v);
        for (int i = 0; i < V; i++) {
            if (adjMatrix[v][i] == 1) {
                lockOrder.add(i);
            }
        }
        Collections.sort(lockOrder);

        // Acquire locks
        for (int node : lockOrder) {
            locks[node].lock();
        }

        try {
            // Find colors currently used by neighbors
            Set<Integer> neighborColors = new HashSet<>();
            for (int i = 0; i < V; i++) {
                if (adjMatrix[v][i] == 1) {
                    neighborColors.add(colors[i]);
                }
            }

            // Find the minimum available color
            int minColor = 0;
            while (neighborColors.contains(minColor)) {
                minColor++;
            }

            // Apply minimization if a lower color is available
            if (minColor < colors[v]) {
                colors[v] = minColor;
                return true;
            }
            return false;
        } finally {
            // Release locks in reverse order
            for (int i = lockOrder.size() - 1; i >= 0; i--) {
                locks[lockOrder.get(i)].unlock();
            }
        }
    }

    private synchronized void verifyOptimality() {
        if (isOptimal) return; // Another thread already marked it optimal

        boolean anyChanged = false;
        // Sweep all vertices linearly to verify local optimality
        for (int i = 0; i < V; i++) {
            if (minimize(i)) {
                anyChanged = true;
                minimizationIterations.incrementAndGet();
            }
        }

        if (!anyChanged) {
            isOptimal = true;
        } else {
            consecutiveFailures.set(0);
        }
    }

    public int[] getColors() {
        return colors;
    }

    public int getIterations() {
        return minimizationIterations.get();
    }

    static void main(String[] args) throws InterruptedException {
        int[][] matrix = GraphExamples.getGraph(3);

        int maxThreadsToTest = 8;

        for (int threads = 1; threads <= maxThreadsToTest; threads *= 2) {
            GraphColoring graphColoring = new GraphColoring(matrix);

            System.out.println("Starting Graph Coloring...");
            System.out.println("Initial colors: " + Arrays.toString(graphColoring.getColors()));

            long startTime = System.nanoTime();
            graphColoring.colorGraph(threads);
            long endTime = System.nanoTime();

            System.out.println("\n--- Results ---");
            System.out.println("Final locally optimal coloring: " + Arrays.toString(graphColoring.getColors()));
            System.out.println("Total minimization iterations: " + graphColoring.getIterations());

            double durationMs = (endTime - startTime) / 1_000_000.0;
            System.out.printf("Threads: %2d | Execution Time: %8.3f ms\n", threads, durationMs);
        }
    }
}
