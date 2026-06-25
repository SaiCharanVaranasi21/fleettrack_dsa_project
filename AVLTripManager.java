/**
 * AVL Tree for balanced trip log database.
 * Supports insert, delete (with rebalancing), search, and analytics.
 * Module: M1 - CO1 (Trees & Balanced Search Structures)
 */
public class AVLTripManager {

    AVLNode root;

    // ── Height ────────────────────────────────────────────────────────────────

    int height(AVLNode node) {
        return (node == null) ? 0 : node.height;
    }

    // ── Balance Factor ────────────────────────────────────────────────────────

    int getBalance(AVLNode node) {
        return (node == null) ? 0 : height(node.left) - height(node.right);
    }

    // ── Rotations ─────────────────────────────────────────────────────────────

    AVLNode rightRotate(AVLNode y) {
        AVLNode x = y.left, t2 = x.right;
        x.right = y; y.left = t2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }

    AVLNode leftRotate(AVLNode x) {
        AVLNode y = x.right, t2 = y.left;
        y.left = x; x.right = t2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    // ── Insert ────────────────────────────────────────────────────────────────

    AVLNode insert(AVLNode node, Trip trip) {
        if (node == null) return new AVLNode(trip);
        if      (trip.getTripId() < node.trip.getTripId()) node.left  = insert(node.left,  trip);
        else if (trip.getTripId() > node.trip.getTripId()) node.right = insert(node.right, trip);
        else return node; // duplicate

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        if (balance > 1  && trip.getTripId() < node.left.trip.getTripId())  return rightRotate(node);
        if (balance < -1 && trip.getTripId() > node.right.trip.getTripId()) return leftRotate(node);
        if (balance > 1  && trip.getTripId() > node.left.trip.getTripId())  { node.left  = leftRotate(node.left);   return rightRotate(node); }
        if (balance < -1 && trip.getTripId() < node.right.trip.getTripId()) { node.right = rightRotate(node.right); return leftRotate(node);  }
        return node;
    }

    public void addTrip(Trip trip) {
        root = insert(root, trip);
        System.out.println("\nTrip Added Successfully");
    }

    // Silent insert for DB restore (no console output)
    public void addTripQuiet(Trip trip) {
        root = insert(root, trip);
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    private AVLNode minValueNode(AVLNode node) {
        AVLNode curr = node;
        while (curr.left != null) curr = curr.left;
        return curr;
    }

    AVLNode delete(AVLNode node, int tripId) {
        if (node == null) return null;

        if      (tripId < node.trip.getTripId()) node.left  = delete(node.left,  tripId);
        else if (tripId > node.trip.getTripId()) node.right = delete(node.right, tripId);
        else {
            if (node.left == null || node.right == null) {
                AVLNode child = (node.left != null) ? node.left : node.right;
                if (child == null) return null;
                node = child;
            } else {
                AVLNode successor = minValueNode(node.right);
                node.trip  = successor.trip;
                node.right = delete(node.right, successor.trip.getTripId());
            }
        }

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        if (balance > 1  && getBalance(node.left)  >= 0) return rightRotate(node);
        if (balance > 1  && getBalance(node.left)  <  0) { node.left  = leftRotate(node.left);   return rightRotate(node); }
        if (balance < -1 && getBalance(node.right) <= 0) return leftRotate(node);
        if (balance < -1 && getBalance(node.right) >  0) { node.right = rightRotate(node.right); return leftRotate(node);  }
        return node;
    }

    public void deleteTrip(int tripId) {
        if (searchTrip(root, tripId) == null) {
            System.out.println("\nTrip ID " + tripId + " Not Found!");
            return;
        }
        root = delete(root, tripId);
        System.out.println("\nTrip ID " + tripId + " Deleted Successfully");
    }

    // ── Search ────────────────────────────────────────────────────────────────

    private Trip searchTrip(AVLNode node, int tripId) {
        if (node == null) return null;
        if (tripId == node.trip.getTripId()) return node.trip;
        if (tripId  < node.trip.getTripId()) return searchTrip(node.left,  tripId);
        return searchTrip(node.right, tripId);
    }

    public void findTrip(int tripId) {
        Trip t = searchTrip(root, tripId);
        if (t == null) System.out.println("\nTrip ID " + tripId + " Not Found!");
        else           { System.out.println("\nTrip Found:"); t.displayTrip(); }
    }

    // ── Display (Inorder) ─────────────────────────────────────────────────────

    void inorder(AVLNode node) {
        if (node != null) {
            inorder(node.left);
            node.trip.displayTrip();
            inorder(node.right);
        }
    }

    public void displayTrips() {
        if (root == null) { System.out.println("\nNo Trips Available"); return; }
        System.out.println("\n================================");
        System.out.println("      TRIP RECORDS");
        System.out.println("================================");
        inorder(root);
    }

    // ── Aggregate helpers ─────────────────────────────────────────────────────

    int countTrips(AVLNode node) {
        return (node == null) ? 0 : 1 + countTrips(node.left) + countTrips(node.right);
    }

    public int getTotalTrips() { return countTrips(root); }

    int totalDistance(AVLNode node) {
        return (node == null) ? 0 : node.trip.getDistance()
                + totalDistance(node.left) + totalDistance(node.right);
    }

    public int getTotalDistance() { return totalDistance(root); }

    double totalFuel(AVLNode node) {
        return (node == null) ? 0 : node.trip.getFuelUsed()
                + totalFuel(node.left) + totalFuel(node.right);
    }

    public double getTotalFuel() { return totalFuel(root); }

    // ── Get all distances as array (inorder = sorted) ────────────────────────

    private void collectDistances(AVLNode node, java.util.List<Integer> list) {
        if (node != null) {
            collectDistances(node.left, list);
            list.add(node.trip.getDistance());
            collectDistances(node.right, list);
        }
    }

    public int[] getTripDistances() {
        java.util.List<Integer> list = new java.util.ArrayList<>();
        collectDistances(root, list);
        int[] arr = new int[list.size()];
        for (int i = 0; i < list.size(); i++) arr[i] = list.get(i);
        return arr;
    }

    // ── Analytics Report ──────────────────────────────────────────────────────

    public void showAnalytics() {
        System.out.println("\n================================");
        System.out.println("    FLEET ANALYTICS REPORT");
        System.out.println("================================");
        System.out.println("Total Trips    : " + getTotalTrips());
        System.out.println("Total Distance : " + getTotalDistance() + " KM");
        System.out.printf( "Total Fuel     : %.2f Liters\n", getTotalFuel());
        if (getTotalFuel() > 0) {
            System.out.printf("Avg Efficiency : %.2f KM/L\n",
                    getTotalDistance() / getTotalFuel());
        }
        System.out.println("================================");
    }
}
