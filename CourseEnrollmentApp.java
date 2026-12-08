package jdbc.crud;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CourseEnrollmentApp {
    public static void main(String[] args) {
        boolean running = true;
        System.out.println("Online Course Enrollment");

        while (running) {
            System.out.println("\n1. Add enrollment");
            System.out.println("2. Display all enrollments");
            System.out.println("3. Search enrollments by email");
            System.out.println("4. Update amount paid");
            System.out.println("5. Delete enrollment");
            System.out.println("6. Display students with pending fees");
            System.out.println("0. Exit");
            int choice = ConsoleInput.readInt("Choose an option: ");

            switch (choice) {
                case 1 -> addEnrollment();
                case 2 -> displayEnrollments(false);
                case 3 -> searchByEmail();
                case 4 -> updateAmountPaid();
                case 5 -> deleteEnrollment();
                case 6 -> displayEnrollments(true);
                case 0 -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void addEnrollment() {
        String student = ConsoleInput.readText("Student name: ");
        String email = ConsoleInput.readText("Email: ");
        String course = ConsoleInput.readText("Course name: ");
        double fee = ConsoleInput.readNonNegativeDouble("Course fee: ");
        double paid = readAmountPaid(fee);
        String status = paid >= fee ? "PAID" : "PENDING";
        String sql = "INSERT INTO enrollments "
                + "(student_name, email, course_name, course_fee, amount_paid, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = JdbcConfig.connect("course_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student);
            statement.setString(2, email);
            statement.setString(3, course);
            statement.setDouble(4, fee);
            statement.setDouble(5, paid);
            statement.setString(6, status);
            System.out.println(statement.executeUpdate() == 1
                    ? "Enrollment added successfully." : "Enrollment was not added.");
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Enrollment insert failed: " + exception.getMessage());
        }
    }

    private static void displayEnrollments(boolean pendingOnly) {
        String sql = "SELECT enrollment_id, student_name, email, course_name, course_fee, "
                + "amount_paid, status FROM enrollments"
                + (pendingOnly ? " WHERE amount_paid < course_fee" : "")
                + " ORDER BY enrollment_id";
        try (Connection connection = JdbcConfig.connect("course_db");
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            printEnrollments(results);
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Could not display enrollments: " + exception.getMessage());
        }
    }

    private static void searchByEmail() {
        String email = ConsoleInput.readText("Email to search: ");
        String sql = "SELECT enrollment_id, student_name, email, course_name, course_fee, "
                + "amount_paid, status FROM enrollments WHERE email = ? ORDER BY enrollment_id";
        try (Connection connection = JdbcConfig.connect("course_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet results = statement.executeQuery()) {
                if (!printEnrollments(results)) {
                    System.out.println("No enrollment found for that email.");
                }
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Enrollment search failed: " + exception.getMessage());
        }
    }

    private static void updateAmountPaid() {
        int id = ConsoleInput.readInt("Enrollment ID: ");
        double paid = ConsoleInput.readNonNegativeDouble("New amount paid: ");
        String sql = "UPDATE enrollments SET amount_paid = ?, "
                + "status = CASE WHEN ? >= course_fee THEN 'PAID' ELSE 'PENDING' END "
                + "WHERE enrollment_id = ? AND ? <= course_fee";
        try (Connection connection = JdbcConfig.connect("course_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDouble(1, paid);
            statement.setDouble(2, paid);
            statement.setInt(3, id);
            statement.setDouble(4, paid);
            int rows = statement.executeUpdate();
            if (rows == 1) {
                System.out.println("Amount paid updated successfully.");
            } else {
                Double courseFee = findCourseFee(connection, id);
                if (courseFee == null) {
                    System.out.println("Enrollment not found.");
                } else if (paid > courseFee) {
                    System.out.println("Amount paid cannot exceed the course fee.");
                } else {
                    System.out.println("Amount paid is unchanged.");
                }
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Payment update failed: " + exception.getMessage());
        }
    }

    private static Double findCourseFee(Connection connection, int id) throws SQLException {
        String sql = "SELECT course_fee FROM enrollments WHERE enrollment_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return null;
                }
                double fee = results.getDouble("course_fee");
                if (results.wasNull()) {
                    throw new SQLException("Course fee is NULL for enrollment " + id + ".");
                }
                return fee;
            }
        }
    }

    private static void deleteEnrollment() {
        int id = ConsoleInput.readInt("Enrollment ID to delete: ");
        String sql = "DELETE FROM enrollments WHERE enrollment_id = ?";
        try (Connection connection = JdbcConfig.connect("course_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            int rows = statement.executeUpdate();
            System.out.println(rows == 0 ? "Enrollment not found." : "Enrollment deleted.");
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Enrollment deletion failed: " + exception.getMessage());
        }
    }

    private static double readAmountPaid(double courseFee) {
        while (true) {
            double paid = ConsoleInput.readNonNegativeDouble("Amount paid: ");
            if (paid <= courseFee) {
                return paid;
            }
            System.out.println("Amount paid cannot exceed the course fee.");
        }
    }

    private static boolean printEnrollments(ResultSet results) throws SQLException {
        boolean found = false;
        System.out.printf("%-12s %-22s %-28s %-22s %12s %12s %-12s%n",
                "ID", "Student", "Email", "Course", "Fee", "Paid", "Status");
        while (results.next()) {
            found = true;
            System.out.printf("%-12d %-22s %-28s %-22s %12.2f %12.2f %-12s%n",
                    results.getInt("enrollment_id"),
                    results.getString("student_name"),
                    results.getString("email"),
                    results.getString("course_name"),
                    results.getDouble("course_fee"),
                    results.getDouble("amount_paid"),
                    results.getString("status"));
        }
        if (!found) {
            System.out.println("No enrollments found.");
        }
        return found;
    }
}
