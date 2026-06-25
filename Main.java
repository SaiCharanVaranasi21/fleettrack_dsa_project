import java.util.Scanner;

/**
 * FleetTrack - Smart Vehicle Fleet Management System
 * ===================================================
 * M1 - CO1 : BST (Vehicle Mgmt) + AVL Tree (Trip Mgmt)
 * M2 - CO2 : B+ Tree + Fenwick Tree + Segment Tree
 * M3 - CO3 : Graph BFS/DFS + MST Kruskal's
 * M4 - CO4 : Dijkstra + Bellman-Ford + Floyd-Warshall
 * M5 - CO5 : Merge Sort + Quick Sort + Heap Sort + Counting Sort
 * M6 - CO6 : Activity Selection + Fractional Knapsack + 0/1 Knapsack + LIS
 */
public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // M1
        BSTVehicleManager vehicleManager = new BSTVehicleManager();
        AVLTripManager    tripManager    = new AVLTripManager();

        // M3 + M4
        GraphRouteManager graph = new GraphRouteManager(7);
        DijkstraShortestPath dsp = new DijkstraShortestPath();
        MSTManager        mst   = new MSTManager();
        BellmanFord       bf    = new BellmanFord();
        FloydWarshall     fw    = new FloydWarshall();

        // M5
        SortingManager sorting = new SortingManager();

        // M6
        GreedyDP greedy = new GreedyDP();

        // Dashboard
        FleetDashboard dashboard = new FleetDashboard();

        // M2 - B+ Trees
        BPlusTree fuelTree     = new BPlusTree("Fuel (L)");
        BPlusTree distanceTree = new BPlusTree("Distance (KM)");

        // M2 - Fenwick Trees
        FenwickTree fuelFenwick = new FenwickTree(20, "Fuel Usage (L)");
        FenwickTree distFenwick = new FenwickTree(20, "Distance (KM)");

        // M2 - Segment Tree (trip frequency by distance bucket)
        int[]    distBuckets  = new int[8];
        String[] bucketLabels = {
            "0-100 KM", "101-200 KM", "201-300 KM", "301-400 KM",
            "401-500 KM", "501-600 KM", "601-700 KM", "701+ KM"
        };
        SegmentTree segTree = new SegmentTree(distBuckets);

        // ── Connect to PostgreSQL and load persisted data ──────────────────────
        DBManager.connect();

        // Load vehicles from DB into BST
        java.util.List<Vehicle> savedVehicles = DBManager.loadAllVehicles();
        for (Vehicle v : savedVehicles) {
            vehicleManager.insertVehicleQuiet(v);
        }

        // Load trips from DB into AVL + M2 structures
        java.util.List<Trip> savedTrips = DBManager.loadAllTrips();
        for (Trip t : savedTrips) {
            tripManager.addTripQuiet(t);
            distanceTree.insert(t.getTripId(), t.getDistance());
            fuelTree.insert(t.getTripId(), t.getFuelUsed());
            if (t.getTripId() >= 1 && t.getTripId() <= 20) {
                distFenwick.update(t.getTripId(), t.getDistance());
                fuelFenwick.update(t.getTripId(), t.getFuelUsed());
            }
            int b;
            int d = t.getDistance();
            if      (d <= 100) b = 0;
            else if (d <= 200) b = 1;
            else if (d <= 300) b = 2;
            else if (d <= 400) b = 3;
            else if (d <= 500) b = 4;
            else if (d <= 600) b = 5;
            else if (d <= 700) b = 6;
            else               b = 7;
            distBuckets[b]++;
            segTree.update(b, distBuckets[b]);
        }

        if (!savedVehicles.isEmpty() || !savedTrips.isEmpty()) {
            System.out.println("[DB] Restored " + savedVehicles.size() +
                " vehicle(s) and " + savedTrips.size() + " trip(s) from database.");
        }

        // Fleet network routes
        graph.addRoute(0, 1);
        graph.addRoute(0, 2);
        graph.addRoute(1, 3);
        graph.addRoute(2, 4);
        graph.addRoute(3, 5);
        graph.addRoute(4, 5);
        graph.addRoute(5, 6);

        // Dijkstra distance matrix
        int[][] routes = {
                {0, 275, 120, 0,   0,   0,   0  },
                {275, 0,  0,  150, 0,   0,   0  },
                {120, 0,  0,  0,   190, 0,   0  },
                {0, 150,  0,  0,   0,   350, 0  },
                {0,  0, 190,  0,   0,   420, 0  },
                {0,  0,  0, 350,  420,  0,   140},
                {0,  0,  0,  0,   0,   140,  0  }
        };

        int choice;

        do {
            System.out.println(
                "\n============================================================");
            System.out.println(
                "          FLEETTRACK MANAGEMENT SYSTEM");
            System.out.println(
                "============================================================");
            System.out.printf(" %-28s  %-28s%n",
                "[ M1 - CO1 ] Vehicles & Trips", "[ M2 - CO2 ] Range Queries");
            System.out.println(
                "------------------------------------------------------------");
            System.out.printf("  %-27s  %-27s%n", "1.  Add Vehicle",        "8.  B+ Tree Range Query");
            System.out.printf("  %-27s  %-27s%n", "2.  Display Vehicles",   "9.  Fenwick Cumulative Stats");
            System.out.printf("  %-27s  %-27s%n", "3.  Search Vehicle",     "10. Segment Tree Frequency");
            System.out.printf("  %-27s%n",         "4.  Add Trip");
            System.out.printf("  %-27s%n",         "5.  Display Trips");
            System.out.printf("  %-27s%n",         "6.  Search Trip");
            System.out.printf("  %-27s%n",         "7.  Delete Trip");
            System.out.println(
                "------------------------------------------------------------");
            System.out.printf(" %-28s  %-28s%n",
                "[ M3 - CO3 ] Graph & Network", "[ M4 - CO4 ] Shortest Path");
            System.out.println(
                "------------------------------------------------------------");
            System.out.printf("  %-27s  %-27s%n", "11. Fleet Route Network", "13. Shortest Route");
            System.out.printf("  %-27s  %-27s%n", "12. Optimal Road Network","14. Variable Fuel Costs");
            System.out.printf("  %-27s  %-27s%n", "",                        "15. All-City Distance Matrix");
            System.out.println(
                "------------------------------------------------------------");
            System.out.printf(" %-28s  %-28s%n",
                "[ M5 - CO5 ] Sorting",         "[ M6 - CO6 ] Greedy & DP");
            System.out.println(
                "------------------------------------------------------------");
            System.out.printf("  %-27s  %-27s%n", "17. Trip Analytics",     "19. Dispatch Scheduling");
            System.out.printf("  %-27s  %-27s%n", "",                       "20. Cargo Optimisation");
            System.out.printf("  %-27s  %-27s%n", "",                       "21. Shipment Selection");
            System.out.printf("  %-27s  %-27s%n", "",                       "22. Utilisation Trend");
            System.out.println(
                "------------------------------------------------------------");
            System.out.printf("  %-27s  %-27s%n", "23. Fleet Dashboard",    "0.  Exit");
            System.out.println(
                "============================================================");
            System.out.print("Enter Choice : ");

            choice = sc.nextInt();

            switch (choice) {

                // ── M1 ───────────────────────────────────────────────────────

                case 1: {
                    System.out.print("\nEnter Vehicle ID : ");
                    int id = sc.nextInt(); sc.nextLine();
                    System.out.print("Enter Vehicle Name : ");
                    String name = sc.nextLine();
                    System.out.print("Enter Registration Number : ");
                    String reg = sc.nextLine();
                    Vehicle newV = new Vehicle(id, name, reg);
                    vehicleManager.insertVehicle(newV);
                    DBManager.saveVehicle(newV);
                    break;
                }

                case 2:
                    vehicleManager.displayVehicles();
                    break;

                case 3: {
                    System.out.print("\nEnter Vehicle ID to Search : ");
                    vehicleManager.searchVehicle(sc.nextInt());
                    break;
                }

                case 4: {
                    System.out.print("\nEnter Trip ID : ");
                    int tid = sc.nextInt();
                    System.out.print("Enter Distance Travelled (KM) : ");
                    int dist = sc.nextInt();
                    System.out.print("Enter Fuel Used (Liters) : ");
                    double fuel = sc.nextDouble();

                    Trip t = new Trip(tid, dist, fuel);
                    tripManager.addTrip(t);
                    DBManager.saveTrip(t);

                    // feed B+ Trees and Fenwick Trees automatically
                    distanceTree.insert(tid, dist);
                    fuelTree.insert(tid, fuel);
                    if (tid >= 1 && tid <= 20) {
                        distFenwick.update(tid, dist);
                        fuelFenwick.update(tid, fuel);
                    }

                    // update segment tree distance bucket
                    int bucket;
                    if      (dist <= 100) bucket = 0;
                    else if (dist <= 200) bucket = 1;
                    else if (dist <= 300) bucket = 2;
                    else if (dist <= 400) bucket = 3;
                    else if (dist <= 500) bucket = 4;
                    else if (dist <= 600) bucket = 5;
                    else if (dist <= 700) bucket = 6;
                    else                  bucket = 7;
                    distBuckets[bucket]++;
                    segTree.update(bucket, distBuckets[bucket]);
                    break;
                }

                case 5:
                    tripManager.displayTrips();
                    tripManager.showAnalytics();
                    break;

                case 6: {
                    System.out.print("\nEnter Trip ID to Search : ");
                    tripManager.findTrip(sc.nextInt());
                    break;
                }

                case 7: {
                    System.out.print("\nEnter Trip ID to Delete : ");
                    int tid = sc.nextInt();
                    tripManager.deleteTrip(tid);
                    DBManager.deleteTrip(tid);
                    break;
                }

                // ── M2 ───────────────────────────────────────────────────────

                case 8: {
                    System.out.println("\nB+ Tree Options:");
                    System.out.println("1. All Fuel records");
                    System.out.println("2. All Distance records");
                    System.out.println("3. Fuel range query (by Trip ID range)");
                    System.out.println("4. Distance range query (by Trip ID range)");
                    System.out.print("Choose : ");
                    int sub = sc.nextInt();
                    if (sub == 1) fuelTree.displayAllLeaves();
                    else if (sub == 2) distanceTree.displayAllLeaves();
                    else if (sub == 3) {
                        System.out.print("Low Trip ID  : "); int lo = sc.nextInt();
                        System.out.print("High Trip ID : "); int hi = sc.nextInt();
                        fuelTree.displayRangeReport(lo, hi);
                    } else {
                        System.out.print("Low Trip ID  : "); int lo = sc.nextInt();
                        System.out.print("High Trip ID : "); int hi = sc.nextInt();
                        distanceTree.displayRangeReport(lo, hi);
                    }
                    break;
                }

                case 9: {
                    System.out.println("\nFenwick Tree Options:");
                    System.out.println("1. Cumulative Fuel Usage");
                    System.out.println("2. Cumulative Distance");
                    System.out.println("3. Fuel Range Sum");
                    System.out.println("4. Distance Range Sum");
                    System.out.print("Choose : ");
                    int sub = sc.nextInt();
                    if (sub == 1) fuelFenwick.displayCumulativeReport();
                    else if (sub == 2) distFenwick.displayCumulativeReport();
                    else if (sub == 3) {
                        System.out.print("Start Trip ID : "); int lo = sc.nextInt();
                        System.out.print("End Trip ID   : "); int hi = sc.nextInt();
                        fuelFenwick.displayRangeSumReport(lo, hi);
                    } else {
                        System.out.print("Start Trip ID : "); int lo = sc.nextInt();
                        System.out.print("End Trip ID   : "); int hi = sc.nextInt();
                        distFenwick.displayRangeSumReport(lo, hi);
                    }
                    break;
                }

                case 10: {
                    System.out.println("\nSegment Tree Options:");
                    System.out.println("1. Full Distance Bucket Frequency Report");
                    System.out.println("2. Range Query (enter bucket index 0-7)");
                    System.out.println("\nBuckets: 0=0-100KM  1=101-200KM  2=201-300KM  3=301-400KM");
                    System.out.println("         4=401-500KM 5=501-600KM  6=601-700KM  7=701+KM");
                    System.out.print("Choose : ");
                    int sub = sc.nextInt();
                    if (sub == 1) segTree.displayFrequencyReport(bucketLabels);
                    else {
                        System.out.print("Start bucket index (0-7) : "); int lo = sc.nextInt();
                        System.out.print("End   bucket index (0-7) : "); int hi = sc.nextInt();
                        segTree.displayRangeReport(lo, hi, bucketLabels);
                    }
                    break;
                }

                // ── M3 ───────────────────────────────────────────────────────

                case 11:
                    graph.displayCities();
                    graph.bfs(0);
                    graph.dfs(0);
                    graph.fleetNetworkReport();
                    break;

                case 12:
                    mst.displayAllEdges();
                    mst.displayMST();
                    break;

                // ── M4 ───────────────────────────────────────────────────────

                case 13: {
                    dsp.displayDestinations();
                    System.out.print("\nSelect Destination (1-6) : ");
                    dsp.shortestPath(routes, 0, sc.nextInt());
                    break;
                }

                case 14: {
                    bf.displayCities();
                    System.out.print("\nSelect Source City (0-6) : ");
                    bf.findShortestPaths(sc.nextInt());
                    break;
                }

                case 15:
                    fw.computeAllPairs();
                    break;

                // ── M5 ───────────────────────────────────────────────────────

                case 17: {
                    int[] td = tripManager.getTripDistances();
                    if (td.length == 0) {
                        System.out.println("\nNo trips available. Add trips first (Option 4).");
                    } else {
                        sorting.analyticsReport(td);
                    }
                    break;
                }

                // ── M6 ───────────────────────────────────────────────────────

                case 19: {
                    java.util.List<Vehicle> vehicles = vehicleManager.getVehicles();
                    if (vehicles.isEmpty()) {
                        System.out.println("\nNo vehicles found. Add vehicles first (Option 1).");
                        break;
                    }
                    System.out.println("\nEnter dispatch time window for each vehicle:");
                    System.out.println("(Use hours in 24h format, e.g. start=8 end=12)");
                    System.out.println("--------------------------------------------");
                    GreedyDP.Activity[] acts = new GreedyDP.Activity[vehicles.size()];
                    for (int i = 0; i < vehicles.size(); i++) {
                        Vehicle v = vehicles.get(i);
                        System.out.println("\nVehicle : [" + v.getVehicleId() + "] " + v.getVehicleName());
                        System.out.print("  Start Hour : ");
                        int s = sc.nextInt();
                        System.out.print("  End   Hour : ");
                        int e = sc.nextInt();
                        acts[i] = new GreedyDP.Activity(v.getVehicleName(), s, e);
                    }
                    greedy.activitySelection(acts);
                    break;
                }

                case 20: {
                    System.out.print("\nEnter number of cargo items : ");
                    int n = sc.nextInt();
                    GreedyDP.CargoItem[] cargo = new GreedyDP.CargoItem[n];
                    for (int i = 0; i < n; i++) {
                        sc.nextLine();
                        System.out.print("Item " + (i+1) + " Name   : ");
                        String iname = sc.nextLine();
                        System.out.print("Item " + (i+1) + " Weight (kg) : ");
                        double wt = sc.nextDouble();
                        System.out.print("Item " + (i+1) + " Value  (Rs) : ");
                        double val = sc.nextDouble();
                        cargo[i] = new GreedyDP.CargoItem(iname, wt, val);
                    }
                    System.out.print("Enter Vehicle Capacity (kg) : ");
                    double cap = sc.nextDouble();
                    greedy.fractionalKnapsack(cargo, cap);
                    break;
                }

                case 21: {
                    System.out.print("\nEnter number of shipments : ");
                    int n = sc.nextInt();
                    GreedyDP.Shipment[] ship = new GreedyDP.Shipment[n];
                    for (int i = 0; i < n; i++) {
                        sc.nextLine();
                        System.out.print("Shipment " + (i+1) + " Name   : ");
                        String sname = sc.nextLine();
                        System.out.print("Shipment " + (i+1) + " Weight (kg) : ");
                        int wt = sc.nextInt();
                        System.out.print("Shipment " + (i+1) + " Value  (Rs) : ");
                        int val = sc.nextInt();
                        ship[i] = new GreedyDP.Shipment(sname, wt, val);
                    }
                    System.out.print("Enter Vehicle Weight Limit (kg) : ");
                    int limit = sc.nextInt();
                    greedy.knapsack01(ship, limit);
                    break;
                }

                case 22: {
                    int[] td = tripManager.getTripDistances();
                    if (td.length < 2) {
                        System.out.println("\nNeed at least 2 trips for trend analysis. Add more trips (Option 4).");
                    } else {
                        greedy.longestIncreasingSubsequence(td);
                    }
                    break;
                }

                // ── Dashboard ────────────────────────────────────────────────

                case 23:
                    dashboard.showDashboard(vehicleManager, tripManager);
                    break;

                case 0:
                    DBManager.disconnect();
                    System.out.println("\n================================");
                    System.out.println(" Thank You For Using FleetTrack");
                    System.out.println(" System Closed Successfully");
                    System.out.println("================================");
                    break;

                default:
                    System.out.println("\nInvalid Choice. Please enter a valid option.");
            }

        } while (choice != 0);

        sc.close();
    }
}
