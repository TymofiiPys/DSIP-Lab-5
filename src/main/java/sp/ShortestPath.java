package sp;

import java.util.Arrays;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

public class ShortestPath {
    private final int N;
    private final int[][] costMatrix;
    private final int[] dist;
    private final int[] nextDist;
    private volatile boolean changed;

    public ShortestPath(int[][] costMatrix) {
        this.N = costMatrix.length;
        this.costMatrix = costMatrix;
        this.dist = new int[N];
        this.nextDist = new int[N];
    }

    public void computeShortestPaths(int v0, int numThreads) throws InterruptedException {
        int actualThreads = Math.min(numThreads, N);

        // Initialize distances. Integer.MAX_VALUE acts as Infinity.
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[v0] = 0; // Distance from v0 to itself is 0
        System.arraycopy(dist, 0, nextDist, 0, N);

        // Barrier to synchronize threads at the end of each iteration
        CyclicBarrier barrier = new CyclicBarrier(actualThreads, () -> {
            changed = false;
            // Single-threaded barrier action: apply changes and check for early exit
            for (int i = 0; i < N; i++) {
                if (dist[i] != nextDist[i]) {
                    changed = true;
                    dist[i] = nextDist[i];
                }
            }
        });

        Thread[] threads = new Thread[actualThreads];
        int chunkSize = (N + actualThreads - 1) / actualThreads;

        for (int i = 0; i < actualThreads; i++) {
            final int start = i * chunkSize;
            final int end = Math.min(start + chunkSize, N);

            threads[i] = new Thread(() -> {
                // Bellman-Ford runs at most N - 1 time
                for (int iter = 0; iter < N - 1; iter++) {

                    // 1. Compute new distances for this thread's chunk of target vertices
                    for (int v = start; v < end; v++) {
                        int currentMin = dist[v];

                        // Check all possible incoming paths from vertex 'u' to vertex 'v'
                        for (int u = 0; u < N; u++) {
                            // Ensure 'u' is reachable and there is an edge from 'u' to 'v'
                            if (dist[u] != Integer.MAX_VALUE && costMatrix[u][v] != Integer.MAX_VALUE) {
                                int pathCost = dist[u] + costMatrix[u][v];
                                if (pathCost < currentMin) {
                                    currentMin = pathCost;
                                }
                            }
                        }
                        nextDist[v] = currentMin;
                    }

                    // 2. Wait for all threads to finish their chunk
                    try {
                        barrier.await();
                    } catch (InterruptedException | BrokenBarrierException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }

                    // 3. Early exit if the barrier action found no changes
                    if (!changed) {
                        break;
                    }
                }
            });
            threads[i].start();
        }

        for (Thread t : threads) {
            t.join();
        }
    }

    public void printResults(int v0) {
        System.out.println("Cost of shortest paths FROM starting vertex " + v0 + ":");
        for (int i = 0; i < N; i++) {
            if (dist[i] == Integer.MAX_VALUE) {
                System.out.println(v0 + " -> " + i + " : INFINITY (Unreachable)");
            } else {
                System.out.println(v0 + " -> " + i + " : " + dist[i]);
            }
        }
    }

    static void main() throws InterruptedException {
        int INF = Integer.MAX_VALUE;

        int[][] matrix = GraphExamples.getGraph(1);
        int v0 = 0;

        int maxThreadsToTest = 8;

        for (int threads = 1; threads <= maxThreadsToTest; threads *= 2) {
            ShortestPath solver = new ShortestPath(matrix);

            long startTime = System.nanoTime();
            solver.computeShortestPaths(v0, threads);
            long endTime = System.nanoTime();

            double durationMs = (endTime - startTime) / 1_000_000.0;
            System.out.printf("Threads: %2d | Execution Time: %8.3f ms\n", threads, durationMs);

            solver.printResults(v0);
        }

    }
}
