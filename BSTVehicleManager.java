public class BSTVehicleManager {

    BSTNode root;

    public BSTVehicleManager() {
        root = null;
    }

    // Insert Vehicle
    private BSTNode insert(BSTNode root, Vehicle vehicle) {

        if (root == null) {
            return new BSTNode(vehicle);
        }

        if (vehicle.getVehicleId() < root.vehicle.getVehicleId()) {
            root.left = insert(root.left, vehicle);
        }
        else if (vehicle.getVehicleId() > root.vehicle.getVehicleId()) {
            root.right = insert(root.right, vehicle);
        }

        return root;
    }

    public void insertVehicle(Vehicle vehicle) {

        root = insert(root, vehicle);

        System.out.println("\nVehicle Added Successfully!");
    }

    // Silent insert for DB restore (no console output)
    public void insertVehicleQuiet(Vehicle vehicle) {
        root = insert(root, vehicle);
    }

    // Search Vehicle
    private Vehicle search(BSTNode root, int vehicleId) {

        if (root == null) {
            return null;
        }

        if (vehicleId == root.vehicle.getVehicleId()) {
            return root.vehicle;
        }

        if (vehicleId < root.vehicle.getVehicleId()) {
            return search(root.left, vehicleId);
        }

        return search(root.right, vehicleId);
    }

    public void searchVehicle(int vehicleId) {

        Vehicle vehicle = search(root, vehicleId);

        if (vehicle == null) {

            System.out.println("\nVehicle Not Found!");
        }
        else {

            System.out.println("\nVehicle Found:");
            vehicle.displayVehicle();
        }
    }

    // Display Vehicles (Sorted)
    private void inorder(BSTNode root) {

        if (root != null) {

            inorder(root.left);

            root.vehicle.displayVehicle();

            inorder(root.right);
        }
    }

    public void displayVehicles() {

        if (root == null) {

            System.out.println("\nNo Vehicles Available.");
            return;
        }

        System.out.println("\n==================================");
        System.out.println("      VEHICLE RECORDS");
        System.out.println("==================================");

        inorder(root);
    }

    // Get all vehicles as list (inorder = sorted by ID)
    private void collectVehicles(BSTNode root, java.util.List<Vehicle> list) {
        if (root != null) {
            collectVehicles(root.left, list);
            list.add(root.vehicle);
            collectVehicles(root.right, list);
        }
    }

    public java.util.List<Vehicle> getVehicles() {
        java.util.List<Vehicle> list = new java.util.ArrayList<>();
        collectVehicles(root, list);
        return list;
    }

    // Count Vehicles
    private int count(BSTNode root) {

        if (root == null)
            return 0;

        return 1 + count(root.left) + count(root.right);
    }

    public int getTotalVehicles() {

        return count(root);
    }
}