import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * DBManager - PostgreSQL persistence layer for FleetTrack.
 * Handles all database operations for Vehicles and Trips.
 * Credentials are loaded from db.properties (not hardcoded).
 */
public class DBManager {

    private static Connection conn = null;

    // ── Connect ───────────────────────────────────────────────────────────────

    public static boolean connect() {
        try {
            Properties props = new Properties();
            InputStream in = DBManager.class
                    .getClassLoader()
                    .getResourceAsStream("db.properties");

            // fallback: load from working directory
            if (in == null) {
                in = new java.io.FileInputStream("db.properties");
            }

            props.load(in);
            in.close();

            String url  = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String pass = props.getProperty("db.password");

            conn = DriverManager.getConnection(url, user, pass);
            conn.setAutoCommit(true); // ensure every write is immediately committed
            System.out.println("\n[DB] Connected to PostgreSQL - fleettrack");
            createTables();
            return true;

        } catch (Exception e) {
            System.out.println("\n[DB] Connection failed: " + e.getMessage());
            System.out.println("[DB] Running in memory-only mode.");
            return false;
        }
    }

    public static boolean isConnected() {
        try {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    // ── Create Tables ─────────────────────────────────────────────────────────

    private static void createTables() throws SQLException {

        Statement st = conn.createStatement();

        st.execute(
            "CREATE TABLE IF NOT EXISTS vehicles (" +
            "  vehicle_id    INTEGER PRIMARY KEY," +
            "  vehicle_name  VARCHAR(100) NOT NULL," +
            "  reg_number    VARCHAR(50)  NOT NULL" +
            ")"
        );

        st.execute(
            "CREATE TABLE IF NOT EXISTS trips (" +
            "  trip_id   INTEGER PRIMARY KEY," +
            "  distance  INTEGER        NOT NULL," +
            "  fuel_used DECIMAL(10,2)  NOT NULL" +
            ")"
        );

        st.close();
        System.out.println("[DB] Tables verified/created successfully.");
    }

    // ── Vehicle Operations ────────────────────────────────────────────────────

    public static void saveVehicle(Vehicle v) {
        if (!isConnected()) {
            System.out.println("[DB] Not connected - vehicle not saved to DB.");
            return;
        }
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO vehicles (vehicle_id, vehicle_name, reg_number) " +
                "VALUES (?, ?, ?) " +
                "ON CONFLICT (vehicle_id) DO UPDATE " +
                "SET vehicle_name = EXCLUDED.vehicle_name, " +
                "    reg_number   = EXCLUDED.reg_number"
            );
            ps.setInt(1, v.getVehicleId());
            ps.setString(2, v.getVehicleName());
            ps.setString(3, v.getRegistrationNumber());
            int rows = ps.executeUpdate();
            ps.close();
            if (rows > 0)
                System.out.println("[DB] Vehicle ID " + v.getVehicleId() + " saved to database.");
            else
                System.out.println("[DB] Vehicle save returned 0 rows.");
        } catch (SQLException e) {
            System.out.println("[DB] Failed to save vehicle: " + e.getMessage());
        }
    }

    public static void deleteVehicle(int vehicleId) {
        if (!isConnected()) return;
        try {
            PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM vehicles WHERE vehicle_id = ?"
            );
            ps.setInt(1, vehicleId);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            System.out.println("[DB] Failed to delete vehicle: " + e.getMessage());
        }
    }

    public static List<Vehicle> loadAllVehicles() {
        List<Vehicle> list = new ArrayList<>();
        if (!isConnected()) return list;
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT vehicle_id, vehicle_name, reg_number FROM vehicles ORDER BY vehicle_id"
            );
            while (rs.next()) {
                list.add(new Vehicle(
                    rs.getInt("vehicle_id"),
                    rs.getString("vehicle_name"),
                    rs.getString("reg_number")
                ));
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            System.out.println("[DB] Failed to load vehicles: " + e.getMessage());
        }
        return list;
    }

    // ── Trip Operations ───────────────────────────────────────────────────────

    public static void saveTrip(Trip t) {
        if (!isConnected()) {
            System.out.println("[DB] Not connected - trip not saved to DB.");
            return;
        }
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO trips (trip_id, distance, fuel_used) " +
                "VALUES (?, ?, ?) " +
                "ON CONFLICT (trip_id) DO UPDATE " +
                "SET distance  = EXCLUDED.distance, " +
                "    fuel_used = EXCLUDED.fuel_used"
            );
            ps.setInt(1, t.getTripId());
            ps.setInt(2, t.getDistance());
            ps.setDouble(3, t.getFuelUsed());
            int rows = ps.executeUpdate();
            ps.close();
            if (rows > 0)
                System.out.println("[DB] Trip ID " + t.getTripId() + " saved to database.");
            else
                System.out.println("[DB] Trip save returned 0 rows.");
        } catch (SQLException e) {
            System.out.println("[DB] Failed to save trip: " + e.getMessage());
        }
    }

    public static void deleteTrip(int tripId) {
        if (!isConnected()) return;
        try {
            PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM trips WHERE trip_id = ?"
            );
            ps.setInt(1, tripId);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            System.out.println("[DB] Failed to delete trip: " + e.getMessage());
        }
    }

    public static List<Trip> loadAllTrips() {
        List<Trip> list = new ArrayList<>();
        if (!isConnected()) return list;
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT trip_id, distance, fuel_used FROM trips ORDER BY trip_id"
            );
            while (rs.next()) {
                list.add(new Trip(
                    rs.getInt("trip_id"),
                    rs.getInt("distance"),
                    rs.getDouble("fuel_used")
                ));
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            System.out.println("[DB] Failed to load trips: " + e.getMessage());
        }
        return list;
    }

    // ── Disconnect ────────────────────────────────────────────────────────────

    public static void disconnect() {
        if (isConnected()) {
            try {
                conn.close();
                System.out.println("[DB] Connection closed.");
            } catch (SQLException e) {
                System.out.println("[DB] Error closing connection: " + e.getMessage());
            }
        }
    }
}
