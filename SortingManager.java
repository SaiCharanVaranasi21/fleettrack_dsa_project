/**
 * Advanced Sorting & Data Ranking for fleet performance analytics.
 * Algorithms: Merge Sort, Quick Sort, Heap Sort, Counting Sort.
 * Module: M5 - CO5
 */
public class SortingManager {

    // ── Merge Sort ────────────────────────────────────────────────────────────

    public void mergeSort(int[] arr, int left, int right) {
        if (left < right) {
            int mid = (left + right) / 2;
            mergeSort(arr, left, mid);
            mergeSort(arr, mid + 1, right);
            merge(arr, left, mid, right);
        }
    }

    private void merge(int[] arr, int left, int mid, int right) {
        int n1 = mid - left + 1, n2 = right - mid;
        int[] L = new int[n1], R = new int[n2];
        for (int i = 0; i < n1; i++) L[i] = arr[left + i];
        for (int j = 0; j < n2; j++) R[j] = arr[mid + 1 + j];
        int i = 0, j = 0, k = left;
        while (i < n1 && j < n2) arr[k++] = (L[i] <= R[j]) ? L[i++] : R[j++];
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }

    // ── Quick Sort ────────────────────────────────────────────────────────────

    public void quickSort(int[] arr, int low, int high) {
        if (low < high) {
            int pi = partition(arr, low, high);
            quickSort(arr, low, pi - 1);
            quickSort(arr, pi + 1, high);
        }
    }

    private int partition(int[] arr, int low, int high) {
        int pivot = arr[high], i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] <= pivot) {
                i++;
                int tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
            }
        }
        int tmp = arr[i + 1]; arr[i + 1] = arr[high]; arr[high] = tmp;
        return i + 1;
    }

    // ── Heap Sort ─────────────────────────────────────────────────────────────

    public void heapSort(int[] arr) {
        int n = arr.length;
        for (int i = n / 2 - 1; i >= 0; i--) heapify(arr, n, i);
        for (int i = n - 1; i > 0; i--) {
            int tmp = arr[0]; arr[0] = arr[i]; arr[i] = tmp;
            heapify(arr, i, 0);
        }
    }

    private void heapify(int[] arr, int n, int i) {
        int largest = i, left = 2 * i + 1, right = 2 * i + 2;
        if (left  < n && arr[left]  > arr[largest]) largest = left;
        if (right < n && arr[right] > arr[largest]) largest = right;
        if (largest != i) {
            int tmp = arr[i]; arr[i] = arr[largest]; arr[largest] = tmp;
            heapify(arr, n, largest);
        }
    }

    // ── Counting Sort ─────────────────────────────────────────────────────────

    public int[] countingSort(int[] arr, int maxVal) {
        int[] count = new int[maxVal + 1], output = new int[arr.length];
        for (int x : arr) count[x]++;
        for (int i = 1; i <= maxVal; i++) count[i] += count[i - 1];
        for (int i = arr.length - 1; i >= 0; i--) output[--count[arr[i]]] = arr[i];
        return output;
    }

    // ── Display ───────────────────────────────────────────────────────────────

    public void display(int[] arr) {
        for (int x : arr) System.out.print(x + " ");
        System.out.println();
    }

    // ── Main analytics report (Merge Sort) ───────────────────────────────────

    public void analyticsReport(int[] trips) {
        mergeSort(trips, 0, trips.length - 1);
        int min = trips[0], max = trips[trips.length - 1], total = 0;
        for (int x : trips) total += x;
        double avg = (double) total / trips.length;

        System.out.println("\n================================");
        System.out.println(" FLEET PERFORMANCE ANALYTICS");
        System.out.println("================================");
        System.out.println("Sorted Trip Distances");
        System.out.println("--------------------------------");
        for (int x : trips) System.out.println(x + " KM");
        System.out.println("\nHighest Distance : " + max + " KM");
        System.out.println("Lowest Distance  : " + min + " KM");
        System.out.printf( "Average Distance : %.2f KM\n", avg);
        System.out.println("\nPerformance Status : EXCELLENT");
        System.out.println("================================");
    }
}
