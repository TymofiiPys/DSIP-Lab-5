package graphcoloring;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GraphExamples {
    public static int[][] getGraph(int i) {
        return getGraphExamples().get(i);
    }

    private static List<int[][]> getGraphExamples() {
        List<int[][]> examples = new ArrayList<>();

        // Index 0: cycle graph
        examples.add(new int[][]{
                {0, 1, 0, 1},
                {1, 0, 1, 0},
                {0, 1, 0, 1},
                {1, 0, 1, 0}
        });

        // Index 1: complete graph, size 8
        int size = 8;
        int[][] matrix = new int[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (i != j) matrix[i][j] = 1;
            }
        }
        examples.add(matrix);

        // Index 2: star graph
        int[][] matrix2 = new int[size][size];
        // Node 0 is the center, connected to all others
        for (int i = 1; i < size; i++) {
            matrix2[0][i] = 1;
            matrix2[i][0] = 1;
        }
        examples.add(matrix2);

        examples.add(new int[][]{
                {0, 1, 0, 0, 0, 1, 0, 0},
                {1, 0, 1, 0, 0, 0, 0, 0},
                {0, 1, 0, 1, 0, 0, 1, 0},
                {0, 0, 1, 0, 1, 0, 0, 0},
                {0, 0, 0, 1, 0, 0, 1, 1},
                {1, 0, 0, 0, 0, 0, 1, 0},
                {0, 0, 1, 0, 1, 1, 0, 1},
                {0, 0, 0, 0, 1, 0, 1, 0}
        });

        return examples;
}
}
