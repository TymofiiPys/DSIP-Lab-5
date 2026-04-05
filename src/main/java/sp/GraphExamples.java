package sp;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GraphExamples {
    private static final int INF = Integer.MAX_VALUE;

    public static int[][] getGraph(int i) {
        return getGraphExamples().get(i);
    }

    private static List<int[][]> getGraphExamples() {
        List<int[][]> examples = new ArrayList<>();

        // Index 0: 5x5 Graph (The original example)
        examples.add(new int[][] {
                { 0,   4,   1,   INF, INF },
                { INF, 0,   INF, INF, 3   },
                { INF, 2,   0,   5,   INF },
                { INF, INF, INF, 0,   2   },
                { INF, INF, INF, INF, 0   }
        });

        // Index 1: 8x8 Graph
        examples.add(new int[][] {
                { 0,   2,   INF, INF, INF, 5,   INF, INF },
                { INF, 0,   1,   INF, INF, INF, INF, INF },
                { INF, INF, 0,   2,   INF, INF, 4,   INF },
                { INF, INF, INF, 0,   3,   INF, INF, INF },
                { INF, INF, INF, INF, 0,   INF, INF, 2   },
                { INF, INF, INF, INF, INF, 0,   6,   INF },
                { INF, INF, INF, INF, 7,   INF, 0,   1   },
                { INF, INF, INF, INF, INF, INF, INF, 0   }
        });

        // Index 2: 12x12 Disconnected Graph (To test unreachable nodes)
        int[][] graph12 = new int[12][12];
        for (int[] row : graph12) Arrays.fill(row, INF);
        for (int i = 0; i < 12; i++) graph12[i][i] = 0;
        graph12[0][1] = 5; graph12[1][2] = 5; graph12[2][3] = 5; // Island 1
        graph12[4][5] = 2; graph12[5][6] = 2;                    // Island 2
        graph12[0][8] = 10; graph12[8][11] = 10;                 // Path to 11
        examples.add(graph12);

        return examples;
    }
}
