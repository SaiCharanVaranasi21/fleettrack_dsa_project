public class FleetDashboard {

    public void showDashboard(
            BSTVehicleManager vehicleManager,
            AVLTripManager tripManager) {

        int totalVehicles =
                vehicleManager.getTotalVehicles();

        int totalTrips =
                tripManager.getTotalTrips();

        int totalDistance =
                tripManager.getTotalDistance();

        double totalFuel =
                tripManager.getTotalFuel();

        double avgEfficiency = 0;

        if (totalFuel > 0) {

            avgEfficiency =
                    totalDistance / totalFuel;
        }

        System.out.println(
                "\n================================================");

        System.out.println(
                "           FLEETTRACK DASHBOARD");

        System.out.println(
                "================================================");

        System.out.println(
                " Vehicle Management");

        System.out.println(
                "------------------------------------------------");

        System.out.println(
                "Total Vehicles : "
                        + totalVehicles);

        System.out.println();

        System.out.println(
                " Trip Statistics");

        System.out.println(
                "------------------------------------------------");

        System.out.println(
                "Total Trips : "
                        + totalTrips);

        System.out.println(
                "Total Distance Covered : "
                        + totalDistance
                        + " KM");

        System.out.printf(
                "Total Fuel Used : %.2f Liters\n",
                totalFuel);

        System.out.printf(
                "Average Efficiency : %.2f KM/L\n",
                avgEfficiency);

        System.out.println();

        System.out.println(
                " Network Information");

        System.out.println(
                "------------------------------------------------");

        System.out.println(
                "Source City : Vijayawada");

        System.out.println(
                "Connected Cities : 6");

        System.out.println(
                "Network Status : ACTIVE");

        System.out.println();

        System.out.println(
                " Fleet Health");

        System.out.println(
                "------------------------------------------------");

        if (avgEfficiency >= 10) {

            System.out.println(
                    "Status : EXCELLENT");
        }
        else if (avgEfficiency >= 7) {

            System.out.println(
                    "Status : GOOD");
        }
        else {

            System.out.println(
                    "Status : NEEDS IMPROVEMENT");
        }

        System.out.println(
                "================================================");
    }
}