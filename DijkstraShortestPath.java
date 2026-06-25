import java.util.*;

public class DijkstraShortestPath {

    private final String[] cities = {
            "Vijayawada",
            "Hyderabad",
            "Visakhapatnam",
            "Warangal",
            "Rajahmundry",
            "Tirupati",
            "Chennai"
    };

    static final int INF = Integer.MAX_VALUE;

    public void shortestPath(int[][] graph,
                             int source,
                             int destination) {

        int n = graph.length;

        int[] distance = new int[n];

        boolean[] visited = new boolean[n];

        int[] parent = new int[n];

        Arrays.fill(distance, INF);

        Arrays.fill(parent, -1);

        distance[source] = 0;

        for (int i = 0; i < n - 1; i++) {

            int u = minDistance(distance,
                    visited);

            visited[u] = true;

            for (int v = 0; v < n; v++) {

                if (!visited[v]
                        && graph[u][v] != 0
                        && distance[u] != INF
                        && distance[u]
                        + graph[u][v]
                        < distance[v]) {

                    distance[v] =
                            distance[u]
                                    + graph[u][v];

                    parent[v] = u;
                }
            }
        }

        printRouteReport(parent,
                destination,
                distance[destination]);
    }

    private int minDistance(int[] dist,
                            boolean[] visited) {

        int min = INF;

        int index = -1;

        for (int i = 0; i < dist.length; i++) {

            if (!visited[i]
                    && dist[i] < min) {

                min = dist[i];

                index = i;
            }
        }

        return index;
    }

    private void printPath(int[] parent, int city) {

        // Reconstruct path into a list
        List<Integer> path = new ArrayList<>();
        int cur = city;
        while (cur != -1) {
            path.add(cur);
            cur = parent[cur];
        }
        Collections.reverse(path);

        // Print with " -> " only between cities
        for (int i = 0; i < path.size(); i++) {
            if (i > 0) System.out.print(" -> ");
            System.out.print(cities[path.get(i)]);
        }
    }

    private void printRouteReport(int[] parent,
                                  int destination,
                                  int totalDistance) {

        double fuelNeeded =
                totalDistance / 15.0;

        double fuelCost =
                fuelNeeded * 105;

        System.out.println(
                "\n====================================");

        System.out.println(
                " SMART ROUTE OPTIMIZATION");

        System.out.println(
                "====================================");

        System.out.println(
                "Source City      : Vijayawada");

        System.out.println(
                "Destination City : "
                        + cities[destination]);

        System.out.println(
                "\nOptimal Route");

        printPath(parent,
                destination);

        System.out.println();

        System.out.println(
                "\n------------------------------------");

        System.out.println(
                "Total Distance : "
                        + totalDistance
                        + " KM");

        System.out.printf(
                "Estimated Fuel : %.2f Liters\n",
                fuelNeeded);

        System.out.printf(
                "Estimated Cost : ₹%.2f\n",
                fuelCost);

        System.out.println(
                "\nFuel Efficient Route Generated");

        System.out.println(
                "Network Status : OPTIMIZED");

        System.out.println(
                "====================================");
    }

    public void displayDestinations() {

        System.out.println(
                "\nAvailable Destinations");

        System.out.println(
                "--------------------------------");

        for (int i = 1;
             i < cities.length;
             i++) {

            System.out.println(
                    i + ". "
                            + cities[i]);
        }
    }
}