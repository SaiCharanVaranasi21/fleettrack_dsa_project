/**
 * Fenwick Tree (Binary Indexed Tree) for cumulative fuel usage statistics.
 * Supports point update and prefix-sum queries in O(log n).
 * Module: M2 - CO2 (Multiway Trees & Range Query Structures)
 */
public class FenwickTree {

    private double[] tree;
    private int size;
    private String label;

    public FenwickTree(int size, String label) {
        this.size  = size;
        this.tree  = new double[size + 1];
        this.label = label;
    }

    public void update(int index, double delta) {
        for (; index <= size; index += index & (-index))
            tree[index] += delta;
    }

    public double prefixSum(int index) {
        double sum = 0;
        for (; index > 0; index -= index & (-index))
            sum += tree[index];
        return sum;
    }

    public double rangeSum(int left, int right) {
        if (left > right || left < 1 || right > size) return 0;
        return prefixSum(right) - prefixSum(left - 1);
    }

    public void displayCumulativeReport() {
        System.out.println("\n================================");
        System.out.println("  FENWICK TREE - CUMULATIVE");
        System.out.println("    " + label.toUpperCase() + " STATISTICS");
        System.out.println("================================");
        System.out.println("Trip ID  |  Cumulative Total");
        System.out.println("--------------------------------");
        for (int i = 1; i <= size; i++) {
            double cum = prefixSum(i);
            if (cum > 0) System.out.printf("Trip %-4d | %.2f\n", i, cum);
        }
        System.out.println("--------------------------------");
        System.out.printf("Grand Total [1-%d] : %.2f\n", size, prefixSum(size));
        System.out.println("================================");
    }

    public void displayRangeSumReport(int left, int right) {
        System.out.println("\n================================");
        System.out.println("  FENWICK RANGE SUM REPORT");
        System.out.println("================================");
        System.out.printf("Range     : Trip %d to Trip %d\n", left, right);
        System.out.printf("Label     : %s\n", label);
        System.out.printf("Range Sum : %.2f\n", rangeSum(left, right));
        System.out.println("================================");
    }
}
