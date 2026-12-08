package jdbc.crud;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HospitalPatientApp {
    public static void main(String[] args) {
        boolean running = true;
        System.out.println("Hospital Patient Management");

        while (running) {
            System.out.println("\n1. Register patient");
            System.out.println("2. Display all patients");
            System.out.println("3. Search patient by ID");
            System.out.println("4. Update doctor and consultation fee");
            System.out.println("5. Delete patient");
            System.out.println("6. Display patients by doctor");
            System.out.println("0. Exit");
            int choice = ConsoleInput.readInt("Choose an option: ");

            switch (choice) {
                case 1 -> registerPatient();
                case 2 -> displayPatients(null);
                case 3 -> searchPatient();
                case 4 -> updatePatient();
                case 5 -> deletePatient();
                case 6 -> displayByDoctor();
                case 0 -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void registerPatient() {
        String name = ConsoleInput.readText("Patient name: ");
        int age = ConsoleInput.readNonNegativeInt("Age: ");
        String disease = ConsoleInput.readText("Disease: ");
        String doctor = ConsoleInput.readText("Doctor name: ");
        double fee = ConsoleInput.readNonNegativeDouble("Consultation fee: ");
        String sql = "INSERT INTO patients "
                + "(patient_name, age, disease, doctor_name, consultation_fee) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = JdbcConfig.connect("hospital_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setInt(2, age);
            statement.setString(3, disease);
            statement.setString(4, doctor);
            statement.setDouble(5, fee);
            System.out.println(statement.executeUpdate() == 1
                    ? "Patient registered successfully." : "Patient was not registered.");
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Patient registration failed: " + exception.getMessage());
        }
    }

    private static void displayPatients(String doctor) {
        String sql = "SELECT patient_id, patient_name, age, disease, doctor_name, "
                + "consultation_fee FROM patients"
                + (doctor == null ? "" : " WHERE doctor_name = ?")
                + " ORDER BY patient_id";
        try (Connection connection = JdbcConfig.connect("hospital_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (doctor != null) {
                statement.setString(1, doctor);
            }
            try (ResultSet results = statement.executeQuery()) {
                printPatients(results);
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Could not display patients: " + exception.getMessage());
        }
    }

    private static void searchPatient() {
        int id = ConsoleInput.readInt("Patient ID: ");
        String sql = "SELECT patient_id, patient_name, age, disease, doctor_name, "
                + "consultation_fee FROM patients WHERE patient_id = ?";
        try (Connection connection = JdbcConfig.connect("hospital_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                if (!printPatients(results)) {
                    System.out.println("No patient found with ID " + id + ".");
                }
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Patient search failed: " + exception.getMessage());
        }
    }

    private static void updatePatient() {
        int id = ConsoleInput.readInt("Patient ID to update: ");
        String doctor = ConsoleInput.readText("New doctor name: ");
        double fee = ConsoleInput.readNonNegativeDouble("New consultation fee: ");
        String sql = "UPDATE patients SET doctor_name = ?, consultation_fee = ? "
                + "WHERE patient_id = ?";
        try (Connection connection = JdbcConfig.connect("hospital_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, doctor);
            statement.setDouble(2, fee);
            statement.setInt(3, id);
            int rows = statement.executeUpdate();
            System.out.println(rows == 0 ? "Patient not found or values were unchanged."
                    : "Patient details updated successfully.");
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Patient update failed: " + exception.getMessage());
        }
    }

    private static void deletePatient() {
        int id = ConsoleInput.readInt("Patient ID to delete: ");
        String sql = "DELETE FROM patients WHERE patient_id = ?";
        try (Connection connection = JdbcConfig.connect("hospital_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            int rows = statement.executeUpdate();
            System.out.println(rows == 0 ? "Patient not found." : "Patient record deleted.");
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Patient deletion failed: " + exception.getMessage());
        }
    }

    private static void displayByDoctor() {
        String doctor = ConsoleInput.readText("Doctor name: ");
        displayPatients(doctor);
    }

    private static boolean printPatients(ResultSet results) throws SQLException {
        boolean found = false;
        System.out.printf("%-10s %-22s %5s %-24s %-22s %14s%n",
                "ID", "Patient", "Age", "Disease", "Doctor", "Consultation Fee");
        while (results.next()) {
            found = true;
            System.out.printf("%-10d %-22s %5d %-24s %-22s %14.2f%n",
                    results.getInt("patient_id"),
                    results.getString("patient_name"),
                    results.getInt("age"),
                    results.getString("disease"),
                    results.getString("doctor_name"),
                    results.getDouble("consultation_fee"));
        }
        if (!found) {
            System.out.println("No patient records found.");
        }
        return found;
    }
}
