import java.util.*;

/**
 * Minimum Spanning Tree using Kruskal's algorithm.
 * Designs the optimal fleet route network minimising total road distance.
 * Module: M3 - CO3 (Graph Algorithms for Fleet Networks)
 */
public class MSTManager {

    private static class Edge implements Comparable<Edge> {
        int src, dest, weight;
        Edge(int src, int dest, int weight) {
            this.src = src; this.dest = dest; this.weight = weight;
        }
        @Override
        public int compareTo(Edge other) { return this.weight - other.weight; }
    }

    private int[] parent, rank;

    private void makeSet(int n) {
        parent = new int[n];
        rank   = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
    }

    private int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]);
        return parent[x];
    }

    private boolean union(int x, int y) {
        int px = find(x), py = find(y);
        if (px == py) return false;
        if      (rank[px] < rank[py]) parent[px] = py;
        else if (rank[px] > rank[py]) parent[py] = px;
        else { parent[py] = px; rank[px]++; }
        return true;
    }

    private final String[] cities = {
            "Vijayawada", "Hyderabad", "Visakhapatnam",
            "Warangal", "Rajahmundry", "Tirupati", "Chennai"
    };

    private final int V = cities.length;

    private final List<Edge> edges = new ArrayList<>(Arrays.asList(
            new Edge(0, 1, 275),
            new Edge(0, 2, 120),
            new Edge(1, 3, 150),
            new Edge(2, 4, 190),
            new Edge(3, 5, 350),
            new Edge(4, 5, 420),
            new Edge(5, 6, 140),
            new Edge(1, 5, 500),
            new Edge(0, 5, 600),
            new Edge(3, 4, 280)
    ));

    public void displayMST() {
        Collections.sort(edges);
        makeSet(V);
        List<Edge> mst = new ArrayList<>();
        int totalWeight = 0;
        for (Edge e : edges) {
            if (union(e.src, e.dest)) {
                mst.add(e);
                totalWeight += e.weight;
                if (mst.size() == V - 1) break;
            }
        }
        System.out.println("\n================================");
        System.out.println(" MINIMUM SPANNING TREE");
        System.out.println(" (KRUSKAL'S ALGORITHM)");
        System.out.println("================================");
        System.out.println("Optimal Fleet Road Network :");
        System.out.println("--------------------------------");
        System.out.printf("%-20s | %-20s | %s\n", "City A", "City B", "Distance");
        System.out.println("--------------------------------");
        for (Edge e : mst) {
            System.out.printf("%-20s | %-20s | %d KM\n",
                    cities[e.src], cities[e.dest], e.weight);
        }
        System.out.println("--------------------------------");
        System.out.println("Total MST Edges    : " + mst.size());
        System.out.println("Total MST Distance : " + totalWeight + " KM");
        System.out.println("Edges Removed      : " + (edges.size() - mst.size()));
        System.out.println("\nNetwork Optimisation : COMPLETE");
        System.out.println("================================");
    }

    public void displayAllEdges() {
        System.out.println("\n================================");
        System.out.println(" FULL FLEET ROUTE NETWORK");
        System.out.println("================================");
        System.out.printf("%-20s | %-20s | %s\n", "City A", "City B", "Distance");
        System.out.println("--------------------------------");
        int total = 0;
        for (Edge e : edges) {
            System.out.printf("%-20s | %-20s | %d KM\n",
                    cities[e.src], cities[e.dest], e.weight);
            total += e.weight;
        }
        System.out.println("--------------------------------");
        System.out.println("Total Routes   : " + edges.size());
        System.out.println("Total Distance : " + total + " KM");
        System.out.println("================================");
    }
}
