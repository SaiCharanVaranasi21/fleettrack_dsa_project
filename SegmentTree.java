/**
 * Segment Tree for trip frequency analytics over a time range.
 * Supports range sum queries and point updates in O(log n).
 * Module: M2 - CO2 (Multiway Trees & Range Query Structures)
 */
public class SegmentTree {

    private int[] tree;
    private int[] data;
    private int n;

    public SegmentTree(int[] data) {
        this.n    = data.length;
        this.data = data.clone();
        this.tree = new int[4 * n];
        build(0, 0, n - 1);
    }

    private void build(int node, int start, int end) {
        if (start == end) {
            tree[node] = data[start];
        } else {
            int mid = (start + end) / 2;
            build(2 * node + 1, start, mid);
            build(2 * node + 2, mid + 1, end);
            tree[node] = tree[2 * node + 1] + tree[2 * node + 2];
        }
    }

    public void update(int index, int newValue) {
        update(0, 0, n - 1, index, newValue);
    }

    private void update(int node, int start, int end, int index, int value) {
        if (start == end) {
            data[index] = value;
            tree[node]  = value;
        } else {
            int mid = (start + end) / 2;
            if (index <= mid) update(2 * node + 1, start, mid, index, value);
            else              update(2 * node + 2, mid + 1, end, index, value);
            tree[node] = tree[2 * node + 1] + tree[2 * node + 2];
        }
    }

    public int rangeQuery(int left, int right) {
        return query(0, 0, n - 1, left, right);
    }

    private int query(int node, int start, int end, int left, int right) {
        if (right < start || end < left) return 0;
        if (left <= start && end <= right) return tree[node];
        int mid = (start + end) / 2;
        return query(2 * node + 1, start, mid, left, right)
             + query(2 * node + 2, mid + 1, end, left, right);
    }

    public void displayFrequencyReport(String[] labels) {
        System.out.println("\n================================");
        System.out.println("  SEGMENT TREE - TRIP FREQUENCY");
        System.out.println("       OVER TIME REPORT");
        System.out.println("================================");
        System.out.println("Period       | Trips | Bar");
        System.out.println("--------------------------------");
        for (int i = 0; i < n; i++) {
            String bar = "#".repeat(Math.min(data[i], 20));
            System.out.printf("%-12s | %-5d | %s\n",
                    (labels != null ? labels[i] : "Week " + (i + 1)),
                    data[i], bar);
        }
        System.out.println("--------------------------------");
        int total = rangeQuery(0, n - 1);
        System.out.println("Total Trips  : " + total);
        int maxVal = 0, maxIdx = 0;
        for (int i = 0; i < n; i++) {
            if (data[i] > maxVal) { maxVal = data[i]; maxIdx = i; }
        }
        System.out.println("Peak Period  : " +
                (labels != null ? labels[maxIdx] : "Week " + (maxIdx + 1)) +
                " (" + maxVal + " trips)");
        System.out.println("================================");
    }

    public void displayRangeReport(int left, int right, String[] labels) {
        System.out.println("\n================================");
        System.out.println("  SEGMENT TREE RANGE QUERY");
        System.out.println("================================");
        String l = (labels != null && left  < labels.length) ? labels[left]  : "Index " + left;
        String r = (labels != null && right < labels.length) ? labels[right] : "Index " + right;
        System.out.println("Range  : " + l + " to " + r);
        System.out.println("Result : " + rangeQuery(left, right) + " trips");
        System.out.println("================================");
    }
}
