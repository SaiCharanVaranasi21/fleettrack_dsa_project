import java.util.*;

/**
 * Greedy Algorithms & Dynamic Programming for fleet management.
 * Activity Selection, Fractional Knapsack, 0/1 Knapsack, LIS.
 * Module: M6 - CO6
 */
public class GreedyDP {

    // ── Activity Selection ────────────────────────────────────────────────────

    public static class Activity {
        String name;
        int start, end;
        Activity(String name, int start, int end) {
            this.name = name; this.start = start; this.end = end;
        }
    }

    public void activitySelection(Activity[] activities) {
        Arrays.sort(activities, Comparator.comparingInt(a -> a.end));
        List<Activity> selected = new ArrayList<>();
        int lastEnd = -1;
        for (Activity a : activities) {
            if (a.start >= lastEnd) { selected.add(a); lastEnd = a.end; }
        }

        System.out.println("\n====================================");
        System.out.println("  ACTIVITY SELECTION (GREEDY)");
        System.out.println("  Vehicle Dispatch Scheduling");
        System.out.println("====================================");
        System.out.printf("%-18s | %-5s | %-5s\n", "Dispatch", "Start", "End");
        System.out.println("------------------------------------");
        for (Activity a : activities)
            System.out.printf("%-18s | %-5d | %-5d\n", a.name, a.start, a.end);

        System.out.println("\nOptimal Non-Overlapping Schedule :");
        System.out.println("------------------------------------");
        System.out.printf("%-18s | %-5s | %-5s\n", "Dispatch", "Start", "End");
        System.out.println("------------------------------------");
        for (Activity a : selected)
            System.out.printf("%-18s | %-5d | %-5d\n", a.name, a.start, a.end);

        System.out.println("------------------------------------");
        System.out.println("Max Dispatches : " + selected.size());
        System.out.println("Skipped        : " + (activities.length - selected.size()));
        System.out.println("Algorithm      : Greedy (earliest finish)");
        System.out.println("====================================");
    }

    // ── Fractional Knapsack ───────────────────────────────────────────────────

    public static class CargoItem {
        String name;
        double weight, value;
        CargoItem(String name, double weight, double value) {
            this.name = name; this.weight = weight; this.value = value;
        }
        double ratio() { return value / weight; }
    }

    public void fractionalKnapsack(CargoItem[] items, double capacity) {
        Arrays.sort(items, (a, b) -> Double.compare(b.ratio(), a.ratio()));
        double totalValue = 0, remaining = capacity;

        System.out.println("\n====================================");
        System.out.println("  FRACTIONAL KNAPSACK (GREEDY)");
        System.out.println("  Cargo Capacity Optimisation");
        System.out.println("====================================");
        System.out.printf("Vehicle Capacity : %.1f kg\n", capacity);
        System.out.println("------------------------------------");
        System.out.printf("%-16s | %-8s | %-8s | %-8s | %s\n",
                "Cargo Item", "Weight", "Value", "Ratio", "Taken");
        System.out.println("------------------------------------");

        for (CargoItem item : items) {
            if (remaining <= 0) break;
            double taken = Math.min(item.weight, remaining);
            double val   = taken * item.ratio();
            totalValue  += val;
            remaining   -= taken;
            String takenStr = (taken == item.weight) ?
                    "Full" : String.format("%.1f kg", taken);
            System.out.printf("%-16s | %-8.1f | %-8.1f | %-8.2f | %s\n",
                    item.name, item.weight, item.value, item.ratio(), takenStr);
        }
        System.out.println("------------------------------------");
        System.out.printf("Total Loaded : %.1f kg\n", capacity - remaining);
        System.out.printf("Total Value  : Rs.%.2f\n", totalValue);
        System.out.println("Status       : CARGO OPTIMISED");
        System.out.println("====================================");
    }

    // ── 0/1 Knapsack ─────────────────────────────────────────────────────────

    public static class Shipment {
        String name;
        int weight, value;
        Shipment(String name, int weight, int value) {
            this.name = name; this.weight = weight; this.value = value;
        }
    }

    public void knapsack01(Shipment[] shipments, int capacity) {
        int n = shipments.length;
        int[][] dp = new int[n + 1][capacity + 1];
        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= capacity; w++) {
                dp[i][w] = dp[i - 1][w];
                if (shipments[i - 1].weight <= w)
                    dp[i][w] = Math.max(dp[i][w],
                            dp[i - 1][w - shipments[i - 1].weight] + shipments[i - 1].value);
            }
        }
        List<Shipment> selected = new ArrayList<>();
        int w = capacity;
        for (int i = n; i >= 1; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                selected.add(shipments[i - 1]);
                w -= shipments[i - 1].weight;
            }
        }
        Collections.reverse(selected);

        System.out.println("\n====================================");
        System.out.println("  0/1 KNAPSACK (DYNAMIC PROGRAMMING)");
        System.out.println("  Shipment Selection Optimisation");
        System.out.println("====================================");
        System.out.println("Vehicle Capacity : " + capacity + " kg");
        System.out.println("\nAll Available Shipments :");
        System.out.println("------------------------------------");
        System.out.printf("%-18s | %-8s | %s\n", "Shipment", "Weight", "Value");
        System.out.println("------------------------------------");
        for (Shipment s : shipments)
            System.out.printf("%-18s | %-8d | Rs.%d\n", s.name, s.weight, s.value);

        System.out.println("\nOptimal Shipment Selection :");
        System.out.println("------------------------------------");
        System.out.printf("%-18s | %-8s | %s\n", "Shipment", "Weight", "Value");
        System.out.println("------------------------------------");
        int totalW = 0, totalV = 0;
        for (Shipment s : selected) {
            System.out.printf("%-18s | %-8d | Rs.%d\n", s.name, s.weight, s.value);
            totalW += s.weight; totalV += s.value;
        }
        System.out.println("------------------------------------");
        System.out.println("Total Weight : " + totalW + " kg");
        System.out.println("Total Value  : Rs." + totalV);
        System.out.println("Max Value    : Rs." + dp[n][capacity]);
        System.out.println("Algorithm    : 0/1 DP (Bottom-Up)");
        System.out.println("====================================");
    }

    // ── Longest Increasing Subsequence ────────────────────────────────────────

    public void longestIncreasingSubsequence(int[] utilisation) {
        int n = utilisation.length;
        int[] dp   = new int[n];
        int[] prev = new int[n];
        Arrays.fill(dp, 1);
        Arrays.fill(prev, -1);
        int maxLen = 1, maxIdx = 0;
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (utilisation[j] < utilisation[i] && dp[j] + 1 > dp[i]) {
                    dp[i] = dp[j] + 1; prev[i] = j;
                }
            }
            if (dp[i] > maxLen) { maxLen = dp[i]; maxIdx = i; }
        }
        List<Integer> lis = new ArrayList<>();
        int idx = maxIdx;
        while (idx != -1) { lis.add(utilisation[idx]); idx = prev[idx]; }
        Collections.reverse(lis);

        System.out.println("\n====================================");
        System.out.println("  LONGEST INCREASING SUBSEQUENCE");
        System.out.println("  Fleet Utilisation Trend Analysis");
        System.out.println("====================================");
        System.out.print("Utilisation Data : ");
        for (int i = 0; i < n; i++)
            System.out.print(utilisation[i] + (i < n - 1 ? ", " : "\n"));
        System.out.print("LIS Trend        : ");
        for (int i = 0; i < lis.size(); i++)
            System.out.print(lis.get(i) + (i < lis.size() - 1 ? " -> " : "\n"));
        System.out.println("------------------------------------");
        System.out.println("LIS Length    : " + maxLen);
        System.out.println("Trend Start   : " + lis.get(0) + "%");
        System.out.println("Trend End     : " + lis.get(lis.size() - 1) + "%");
        System.out.println("Trend Status  : " +
                (maxLen >= n / 2 ? "FLEET UTILISATION GROWING" : "UTILISATION FLUCTUATING"));
        System.out.println("Algorithm     : DP O(n^2)");
        System.out.println("====================================");
    }
}
