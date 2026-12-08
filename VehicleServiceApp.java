package jdbc.crud;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VehicleServiceApp {
    public static void main(String[] args) {
        boolean running = true;
        System.out.println("Vehicle Service Management");

        while (running) {
            System.out.println("\n1. Register service request");
            System.out.println("2. Display all service records");
            System.out.println("3. Search by vehicle number");
            System.out.println("4. Update service status");
            System.out.println("5. Update service charge");
            System.out.println("6. Delete a completed service record");
            System.out.println("0. Exit");
            int choice = ConsoleInput.readInt("Choose an option: ");

            switch (choice) {
                case 1 -> registerService();
                case 2 -> displayServices(null);
                case 3 -> searchByVehicleNumber();
                case 4 -> updateStatus();
                case 5 -> updateCharge();
                case 6 -> deleteCompletedService();
                case 0 -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void registerService() {
        String customer = ConsoleInput.readText("Customer name: ");
        String vehicleNumber = ConsoleInput.readText("Vehicle number: ");
        String model = ConsoleInput.readText("Vehicle model: ");
        String type = ConsoleInput.readText("Service type: ");
        double charge = ConsoleInput.readNonNegativeDouble("Service charge: ");
        String sql = "INSERT INTO vehicle_services "
                + "(customer_name, vehicle_number, vehicle_model, service_type, "
                + "service_charge, service_status) VALUES (?, ?, ?, ?, ?, 'PENDING')";

        try (Connection connection = JdbcConfig.connect("vehicle_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customer);
            statement.setString(2, vehicleNumber);
            statement.setString(3, model);
            statement.setString(4, type);
            statement.setDouble(5, charge);
            System.out.println(statement.executeUpdate() == 1
                    ? "Service request registered." : "Service request was not registered.");
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Service registration failed: " + exception.getMessage());
        }
    }

    private static void displayServices(String vehicleNumber) {
        String sql = "SELECT service_id, customer_name, vehicle_number, vehicle_model, "
                + "service_type, service_charge, service_status FROM vehicle_services"
                + (vehicleNumber == null ? "" : " WHERE vehicle_number = ?")
                + " ORDER BY service_id";
        try (Connection connection = JdbcConfig.connect("vehicle_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (vehicleNumber != null) {
                statement.setString(1, vehicleNumber);
            }
            try (ResultSet results = statement.executeQuery()) {
                printServices(results);
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Could not display service records: " + exception.getMessage());
        }
    }

    private static void searchByVehicleNumber() {
        String number = ConsoleInput.readText("Vehicle number: ");
        displayServices(number);
    }

    private static void updateStatus() {
        int id = ConsoleInput.readInt("Service ID: ");
        String status = ConsoleInput.readText("New service status: ");
        String sql = "UPDATE vehicle_services SET service_status = ? WHERE service_id = ?";
        try (Connection connection = JdbcConfig.connect("vehicle_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, id);
            int rows = statement.executeUpdate();
            System.out.println(rows == 0 ? "Service not found or status was unchanged."
                    : "Service status updated.");
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Service status update failed: " + exception.getMessage());
        }
    }

    private static void updateCharge() {
        int id = ConsoleInput.readInt("Service ID: ");
        double charge = ConsoleInput.readNonNegativeDouble("New service charge: ");
        String sql = "UPDATE vehicle_services SET service_charge = ? WHERE service_id = ?";
        try (Connection connection = JdbcConfig.connect("vehicle_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDouble(1, charge);
            statement.setInt(2, id);
            int rows = statement.executeUpdate();
            System.out.println(rows == 0 ? "Service not found or charge was unchanged."
                    : "Service charge updated.");
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Service charge update failed: " + exception.getMessage());
        }
    }

    private static void deleteCompletedService() {
        int id = ConsoleInput.readInt("Completed service ID to delete: ");
        String sql = "DELETE FROM vehicle_services "
                + "WHERE service_id = ? AND LOWER(service_status) = 'completed'";
        try (Connection connection = JdbcConfig.connect("vehicle_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            int rows = statement.executeUpdate();
            if (rows == 1) {
                System.out.println("Completed service record deleted.");
            } else if (serviceExists(connection, id)) {
                System.out.println("Service exists but is not marked completed; it was not deleted.");
            } else {
                System.out.println("Service not found.");
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Completed service deletion failed: " + exception.getMessage());
        }
    }

    private static boolean serviceExists(Connection connection, int id) throws SQLException {
        String sql = "SELECT 1 FROM vehicle_services WHERE service_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    private static boolean printServices(ResultSet results) throws SQLException {
        boolean found = false;
        System.out.printf("%-12s %-22s %-18s %-20s %-22s %12s %-16s%n",
                "ID", "Customer", "Vehicle No.", "Model", "Service", "Charge", "Status");
        while (results.next()) {
            found = true;
            System.out.printf("%-12d %-22s %-18s %-20s %-22s %12.2f %-16s%n",
                    results.getInt("service_id"),
                    results.getString("customer_name"),
                    results.getString("vehicle_number"),
                    results.getString("vehicle_model"),
                    results.getString("service_type"),
                    results.getDouble("service_charge"),
                    results.getString("service_status"));
        }
        if (!found) {
            System.out.println("No service records found.");
        }
        return found;
    }
}
