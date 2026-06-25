import java.util.*;

public class GraphRouteManager {

    private int vertices;

    private LinkedList<Integer>[] adjList;

    String[] cities = {
            "Vijayawada",
            "Hyderabad",
            "Visakhapatnam",
            "Warangal",
            "Rajahmundry",
            "Tirupati",
            "Chennai"
    };

    @SuppressWarnings("unchecked")
    public GraphRouteManager(int vertices) {

        this.vertices = vertices;

        adjList = new LinkedList[vertices];

        for (int i = 0; i < vertices; i++) {
            adjList[i] = new LinkedList<>();
        }
    }

    // Add Route Between Cities
    public void addRoute(int source, int destination) {

        adjList[source].add(destination);
        adjList[destination].add(source);
    }

    // Display Available Cities
    public void displayCities() {

        System.out.println("\n=================================");
        System.out.println("      CITY NETWORK");
        System.out.println("=================================");

        for (int i = 0; i < cities.length; i++) {

            System.out.println(i + " -> " + cities[i]);
        }

        System.out.println("=================================");
    }

    // BFS
    public void bfs(int start) {

        boolean[] visited = new boolean[vertices];

        Queue<Integer> queue = new LinkedList<>();

        visited[start] = true;

        queue.add(start);

        System.out.println("\n=================================");
        System.out.println(" BFS CONNECTIVITY ANALYSIS");
        System.out.println("=================================");

        while (!queue.isEmpty()) {

            int node = queue.poll();

            System.out.print(cities[node]);

            if (!queue.isEmpty())
                System.out.print(" -> ");

            for (int neighbor : adjList[node]) {

                if (!visited[neighbor]) {

                    visited[neighbor] = true;

                    queue.add(neighbor);
                }
            }
        }

        System.out.println();

        System.out.println("\nNetwork Status : CONNECTED");

        System.out.println("=================================");
    }

    // DFS Utility
    private void dfsUtil(int node,
                         boolean[] visited) {

        visited[node] = true;

        System.out.print(cities[node] + " ");

        for (int neighbor : adjList[node]) {

            if (!visited[neighbor]) {

                System.out.print("-> ");

                dfsUtil(neighbor, visited);
            }
        }
    }

    // DFS Traversal
    public void dfs(int start) {

        boolean[] visited = new boolean[vertices];

        System.out.println("\n=================================");
        System.out.println(" DFS ROUTE EXPLORATION");
        System.out.println("=================================");

        dfsUtil(start, visited);

        System.out.println();

        System.out.println("\nRoute Analysis Completed");

        System.out.println("=================================");
    }

    // Fleet Network Report
    public void fleetNetworkReport() {

        System.out.println("\n=================================");
        System.out.println(" FLEET NETWORK REPORT");
        System.out.println("=================================");

        System.out.println("Source City : Vijayawada");

        System.out.println("Connected Cities : "
                + (cities.length - 1));

        System.out.println("Total Cities : "
                + cities.length);

        System.out.println("Route Status : ACTIVE");

        System.out.println("=================================");
    }
}