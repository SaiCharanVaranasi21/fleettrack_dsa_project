import java.util.*;

/**
 * Bellman-Ford algorithm for fleet networks with variable fuel costs.
 * Handles negative weight edges and detects negative cycles.
 * Module: M4 - CO4 (Shortest Path Optimization)
 */
public class BellmanFord {

    private final String[] cities = {
            "Vijayawada", "Hyderabad", "Visakhapatnam",
            "Warangal", "Rajahmundry", "Tirupati", "Chennai"
    };

    private final int V = cities.length;
    static final int INF = Integer.MAX_VALUE / 2;

    private static class Edge {
        int src, dest, weight;
        Edge(int s, int d, int w) { src = s; dest = d; weight = w; }
    }

    private final List<Edge> edges = new ArrayList<>(Arrays.asList(
            new Edge(0, 1, 275), new Edge(0, 2, 120),
            new Edge(1, 3, 150), new Edge(2, 4, 190),
            new Edge(3, 5, 350), new Edge(4, 5, 420),
            new Edge(5, 6, 140),
            // bidirectional
            new Edge(1, 0, 275), new Edge(2, 0, 120),
            new Edge(3, 1, 150), new Edge(4, 2, 190),
            new Edge(5, 3, 350), new Edge(5, 4, 420),
            new Edge(6, 5, 140)
    ));

    public void findShortestPaths(int source) {
        int[] dist   = new int[V];
        int[] parent = new int[V];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);
        dist[source] = 0;

        for (int i = 1; i <= V - 1; i++) {
            for (Edge e : edges) {
                if (dist[e.src] != INF && dist[e.src] + e.weight < dist[e.dest]) {
                    dist[e.dest]   = dist[e.src] + e.weight;
                    parent[e.dest] = e.src;
                }
            }
        }

        boolean hasNegCycle = false;
        for (Edge e : edges) {
            if (dist[e.src] != INF && dist[e.src] + e.weight < dist[e.dest]) {
                hasNegCycle = true;
                break;
            }
        }

        System.out.println("\n====================================");
        System.out.println("  BELLMAN-FORD SHORTEST PATHS");
        System.out.println("====================================");
        System.out.println("Source : " + cities[source]);
        System.out.println("------------------------------------");
        if (hasNegCycle) System.out.println("WARNING: Negative cycle detected!");

        System.out.printf("%-20s | %-10s | %s\n", "Destination", "Distance", "Route");
        System.out.println("------------------------------------");

        for (int i = 0; i < V; i++) {
            if (i == source) continue;
            String distStr = (dist[i] == INF) ? "UNREACHABLE" : dist[i] + " KM";
            System.out.printf("%-20s | %-10s | ", cities[i], distStr);
            if (dist[i] != INF) printPath(parent, i);
            else System.out.print("N/A");
            System.out.println();
        }

        System.out.println("------------------------------------");
        System.out.println("Algorithm  : Bellman-Ford");
        System.out.println("Use Case   : Variable fuel-cost routes");
        System.out.println("Neg Cycle  : " + (hasNegCycle ? "DETECTED" : "None"));
        System.out.println("====================================");
    }

    private void printPath(int[] parent, int city) {
        if (parent[city] == -1) { System.out.print(cities[city]); return; }
        printPath(parent, parent[city]);
        System.out.print(" -> " + cities[city]);
    }

    public void displayCities() {
        System.out.println("\nAvailable Source Cities");
        System.out.println("--------------------------------");
        for (int i = 0; i < cities.length; i++)
            System.out.println(i + ". " + cities[i]);
    }
}
