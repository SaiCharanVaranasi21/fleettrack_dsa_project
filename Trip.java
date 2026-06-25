public class Trip {

    private int tripId;
    private int distance;
    private double fuelUsed;

    public Trip(int tripId,
                int distance,
                double fuelUsed) {

        this.tripId = tripId;
        this.distance = distance;
        this.fuelUsed = fuelUsed;
    }

    public int getTripId() {
        return tripId;
    }

    public int getDistance() {
        return distance;
    }

    public double getFuelUsed() {
        return fuelUsed;
    }

    public double getFuelEfficiency() {

        if (fuelUsed == 0)
            return 0;

        return distance / fuelUsed;
    }

    public void displayTrip() {

        System.out.println("--------------------------------");
        System.out.println("Trip ID         : " + tripId);
        System.out.println("Distance        : " + distance + " KM");
        System.out.println("Fuel Used       : " + fuelUsed + " Liters");
        System.out.printf("Efficiency      : %.2f KM/L\n",
                getFuelEfficiency());
        System.out.println("--------------------------------");
    }
}