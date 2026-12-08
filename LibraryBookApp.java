package jdbc.crud;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LibraryBookApp {
    public static void main(String[] args) {
        boolean running = true;
        System.out.println("Library Book Management");

        while (running) {
            System.out.println("\n1. Insert book");
            System.out.println("2. Display all books");
            System.out.println("3. Search book by ID");
            System.out.println("4. Update price and available copies");
            System.out.println("5. Delete book");
            System.out.println("6. Display books currently available");
            System.out.println("0. Exit");
            int choice = ConsoleInput.readInt("Choose an option: ");

            switch (choice) {
                case 1 -> insertBook();
                case 2 -> displayBooks(false);
                case 3 -> searchBook();
                case 4 -> updateBook();
                case 5 -> deleteBook();
                case 6 -> displayBooks(true);
                case 0 -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void insertBook() {
        String name = ConsoleInput.readText("Book name: ");
        String author = ConsoleInput.readText("Author: ");
        double price = ConsoleInput.readNonNegativeDouble("Price: ");
        int copies = ConsoleInput.readNonNegativeInt("Available copies: ");
        String sql = "INSERT INTO books (book_name, author, price, available_copies) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = JdbcConfig.connect("library_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, author);
            statement.setDouble(3, price);
            statement.setInt(4, copies);
            System.out.println(statement.executeUpdate() == 1
                    ? "Book inserted successfully." : "Book was not inserted.");
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Book insertion failed: " + exception.getMessage());
        }
    }

    private static void displayBooks(boolean availableOnly) {
        String sql = "SELECT book_id, book_name, author, price, available_copies FROM books"
                + (availableOnly ? " WHERE available_copies > 0" : "")
                + " ORDER BY book_id";
        try (Connection connection = JdbcConfig.connect("library_db");
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            printBooks(results);
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Could not display books: " + exception.getMessage());
        }
    }

    private static void searchBook() {
        int id = ConsoleInput.readInt("Book ID: ");
        String sql = "SELECT book_id, book_name, author, price, available_copies "
                + "FROM books WHERE book_id = ?";
        try (Connection connection = JdbcConfig.connect("library_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                if (!printBooks(results)) {
                    System.out.println("No book found with ID " + id + ".");
                }
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Book search failed: " + exception.getMessage());
        }
    }

    private static void updateBook() {
        int id = ConsoleInput.readInt("Book ID to update: ");
        double price = ConsoleInput.readNonNegativeDouble("New price: ");
        int copies = ConsoleInput.readNonNegativeInt("New available copies: ");
        String sql = "UPDATE books SET price = ?, available_copies = ? WHERE book_id = ?";
        try (Connection connection = JdbcConfig.connect("library_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDouble(1, price);
            statement.setInt(2, copies);
            statement.setInt(3, id);
            int rows = statement.executeUpdate();
            System.out.println(rows == 0 ? "Book not found or values were unchanged."
                    : "Book updated successfully.");
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Book update failed: " + exception.getMessage());
        }
    }

    private static void deleteBook() {
        int id = ConsoleInput.readInt("Book ID to delete: ");
        String sql = "DELETE FROM books WHERE book_id = ?";
        try (Connection connection = JdbcConfig.connect("library_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            int rows = statement.executeUpdate();
            System.out.println(rows == 0 ? "Book not found." : "Book deleted successfully.");
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Book deletion failed: " + exception.getMessage());
        }
    }

    private static boolean printBooks(ResultSet results) throws SQLException {
        boolean found = false;
        System.out.printf("%-10s %-28s %-24s %12s %12s%n",
                "ID", "Book", "Author", "Price", "Copies");
        while (results.next()) {
            found = true;
            System.out.printf("%-10d %-28s %-24s %12.2f %12d%n",
                    results.getInt("book_id"),
                    results.getString("book_name"),
                    results.getString("author"),
                    results.getDouble("price"),
                    results.getInt("available_copies"));
        }
        if (!found) {
            System.out.println("No books found.");
        }
        return found;
    }
}
