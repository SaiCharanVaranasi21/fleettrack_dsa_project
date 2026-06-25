public class Vehicle {

    private int vehicleId;
    private String vehicleName;
    private String registrationNumber;

    public Vehicle(int vehicleId,
                   String vehicleName,
                   String registrationNumber) {

        this.vehicleId = vehicleId;
        this.vehicleName = vehicleName;
        this.registrationNumber = registrationNumber;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public String getVehicleName() {
        return vehicleName;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void displayVehicle() {

        System.out.println("--------------------------------");
        System.out.println("Vehicle ID       : " + vehicleId);
        System.out.println("Vehicle Name     : " + vehicleName);
        System.out.println("Registration No  : " + registrationNumber);
        System.out.println("--------------------------------");
    }
}