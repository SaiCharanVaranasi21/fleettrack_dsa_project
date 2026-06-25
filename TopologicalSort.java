import java.util.*;

/**
 * Topological Sort for scheduling vehicle dispatch operations.
 * Uses DFS-based topological ordering on a DAG of dispatch tasks.
 * Module: M4 - CO4 (Shortest Path Optimization)
 */
public class TopologicalSort {

    private final String[] tasks = {
            "Vehicle Inspection",   // 0
            "Fuel Loading",         // 1
            "Driver Assignment",    // 2
            "Route Planning",       // 3
            "Cargo Loading",        // 4
            "Departure Clearance",  // 5
            "Trip Dispatch"         // 6
    };

    private final int V = tasks.length;
    private List<List<Integer>> adjList;

    public TopologicalSort() {
        adjList = new ArrayList<>();
        for (int i = 0; i < V; i++) adjList.add(new ArrayList<>());
        // Dependency edges
        addDep(0, 1); addDep(0, 2);
        addDep(1, 4); addDep(2, 3);
        addDep(3, 5); addDep(4, 5);
        addDep(5, 6);
    }

    private void addDep(int from, int to) { adjList.get(from).add(to); }

    private void dfs(int node, boolean[] visited, Stack<Integer> stack) {
        visited[node] = true;
        for (int n : adjList.get(node)) {
            if (!visited[n]) dfs(n, visited, stack);
        }
        stack.push(node);
    }

    public void displayDispatchSchedule() {
        boolean[] visited = new boolean[V];
        Stack<Integer> stack = new Stack<>();
        for (int i = 0; i < V; i++) {
            if (!visited[i]) dfs(i, visited, stack);
        }
        List<Integer> order = new ArrayList<>();
        while (!stack.isEmpty()) order.add(stack.pop());

        System.out.println("\n====================================");
        System.out.println("  TOPOLOGICAL SORT");
        System.out.println("  VEHICLE DISPATCH SCHEDULE");
        System.out.println("====================================");
        System.out.println("Dependency-aware task ordering :");
        System.out.println("------------------------------------");
        int step = 1;
        for (int taskId : order) {
            System.out.printf("Step %-2d : %s\n", step++, tasks[taskId]);
        }
        System.out.println("------------------------------------");
        System.out.println("Tasks Scheduled : " + order.size());
        System.out.println("Method          : DFS Topological Sort");
        System.out.println("Status          : DISPATCH ORDER READY");
        System.out.println("====================================");
    }

    public void displayDependencyGraph() {
        System.out.println("\n====================================");
        System.out.println("  DISPATCH DEPENDENCY GRAPH");
        System.out.println("====================================");
        for (int i = 0; i < V; i++) {
            System.out.printf("%-22s ->", tasks[i]);
            if (adjList.get(i).isEmpty()) {
                System.out.println(" [END]");
            } else {
                for (int dep : adjList.get(i)) System.out.print(" [" + tasks[dep] + "]");
                System.out.println();
            }
        }
        System.out.println("====================================");
    }
}
