/**
 * Floyd-Warshall algorithm for all-city distance analysis.
 * Computes shortest paths between every pair of cities in the fleet network.
 * Module: M4 - CO4 (Shortest Path Optimization)
 */
public class FloydWarshall {

    private final String[] cities = {
            "Vijayawada", "Hyderabad", "Visakhapatnam",
            "Warangal", "Rajahmundry", "Tirupati", "Chennai"
    };

    private final int V = cities.length;
    static final int INF = 99999;

    private final int[][] graph = {
            {0,   275, 120, INF, INF, INF, INF},
            {275, 0,   INF, 150, INF, INF, INF},
            {120, INF, 0,   INF, 190, INF, INF},
            {INF, 150, INF, 0,   INF, 350, INF},
            {INF, INF, 190, INF, 0,   420, INF},
            {INF, INF, INF, 350, 420, 0,   140},
            {INF, INF, INF, INF, INF, 140, 0  }
    };

    public void computeAllPairs() {
        int[][] dist = new int[V][V];
        int[][] next = new int[V][V];

        for (int i = 0; i < V; i++) {
            for (int j = 0; j < V; j++) {
                dist[i][j] = graph[i][j];
                next[i][j] = (graph[i][j] != INF && i != j) ? j : -1;
            }
        }

        for (int k = 0; k < V; k++) {
            for (int i = 0; i < V; i++) {
                for (int j = 0; j < V; j++) {
                    if (dist[i][k] != INF && dist[k][j] != INF &&
                        dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        displayDistanceMatrix(dist);
        displayPathReport(dist, next);
    }

    private void displayDistanceMatrix(int[][] dist) {
        System.out.println("\n====================================");
        System.out.println("   FLOYD-WARSHALL DISTANCE MATRIX");
        System.out.println("   (All-City Distance Analysis)");
        System.out.println("====================================");
        System.out.printf("%-15s", "");
        for (String c : cities) System.out.printf("%-15s", abbr(c));
        System.out.println();
        System.out.println("-".repeat(15 + 15 * V));
        for (int i = 0; i < V; i++) {
            System.out.printf("%-15s", abbr(cities[i]));
            for (int j = 0; j < V; j++) {
                String val = (i == j) ? "0" :
                             (dist[i][j] >= INF) ? "-" : dist[i][j] + " km";
                System.out.printf("%-15s", val);
            }
            System.out.println();
        }
        System.out.println("====================================");
    }

    private void displayPathReport(int[][] dist, int[][] next) {
        System.out.println("\n====================================");
        System.out.println("  FLOYD-WARSHALL OPTIMAL PATHS");
        System.out.println("  (Source: Each city -> Chennai)");
        System.out.println("====================================");

        int maxDist = 0, maxI = 0, maxJ = 0;
        for (int i = 0; i < V; i++) {
            for (int j = 0; j < V; j++) {
                if (i != j && dist[i][j] < INF && dist[i][j] > maxDist) {
                    maxDist = dist[i][j]; maxI = i; maxJ = j;
                }
            }
        }
        System.out.println("Network Diameter : " + cities[maxI] +
                " -> " + cities[maxJ] + " = " + maxDist + " KM");
        System.out.println("------------------------------------");

        for (int i = 0; i < V - 1; i++) {
            System.out.printf("%-16s -> %-10s : %d KM\n",
                    cities[i], cities[V - 1], dist[i][V - 1]);
            System.out.print("  Path : ");
            printPath(next, i, V - 1);
            System.out.println();
        }
        System.out.println("====================================");
    }

    private void printPath(int[][] next, int u, int v) {
        if (next[u][v] == -1) { System.out.print("No path"); return; }
        System.out.print(cities[u]);
        while (u != v) { u = next[u][v]; System.out.print(" -> " + cities[u]); }
    }

    private String abbr(String city) {
        return city.length() > 12 ? city.substring(0, 11) + "." : city;
    }
}
