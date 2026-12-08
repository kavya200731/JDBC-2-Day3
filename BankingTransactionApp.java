package jdbc.crud;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BankingTransactionApp {
    private static final BigDecimal MAX_BALANCE = new BigDecimal("9999999999.99");

    public static void main(String[] args) {
        boolean running = true;
        System.out.println("Banking Transaction Management");

        while (running) {
            System.out.println("\n1. Create account");
            System.out.println("2. Display all accounts");
            System.out.println("3. Search account number");
            System.out.println("4. Deposit money");
            System.out.println("5. Withdraw money");
            System.out.println("0. Exit");
            int choice = ConsoleInput.readInt("Choose an option: ");

            switch (choice) {
                case 1 -> createAccount();
                case 2 -> displayAccounts(null);
                case 3 -> searchAccount();
                case 4 -> changeBalance(true);
                case 5 -> changeBalance(false);
                case 0 -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void createAccount() {
        String holder = ConsoleInput.readText("Account holder: ");
        String accountNumber = ConsoleInput.readText("Account number: ");
        BigDecimal balance = ConsoleInput.readMoney("Opening balance: ", true);
        String sql = "INSERT INTO accounts (account_holder, account_number, balance) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = JdbcConfig.connect("bank_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, holder);
            statement.setString(2, accountNumber);
            statement.setBigDecimal(3, balance);
            System.out.println(statement.executeUpdate() == 1
                    ? "Account created successfully." : "Account was not created.");
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            if ("23000".equals(exception.getSQLState())) {
                System.err.println("Account creation failed: account number must be unique.");
            } else {
                System.err.println("Account creation failed: " + exception.getMessage());
            }
        }
    }

    private static void displayAccounts(String accountNumber) {
        String sql = "SELECT account_id, account_holder, account_number, balance FROM accounts"
                + (accountNumber == null ? "" : " WHERE account_number = ?")
                + " ORDER BY account_id";
        try (Connection connection = JdbcConfig.connect("bank_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (accountNumber != null) {
                statement.setString(1, accountNumber);
            }
            try (ResultSet results = statement.executeQuery()) {
                printAccounts(results);
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Could not display accounts: " + exception.getMessage());
        }
    }

    private static void searchAccount() {
        String accountNumber = ConsoleInput.readText("Account number to search: ");
        displayAccounts(accountNumber);
    }

    private static void changeBalance(boolean deposit) {
        String accountNumber = ConsoleInput.readText("Account number: ");
        BigDecimal amount = ConsoleInput.readMoney(
                deposit ? "Deposit amount: " : "Withdrawal amount: ", false);
        String selectSql = "SELECT account_id, balance FROM accounts "
                + "WHERE account_number = ? FOR UPDATE";
        String updateSql = "UPDATE accounts SET balance = ? WHERE account_id = ?";

        try (Connection connection = JdbcConfig.connect("bank_db")) {
            connection.setAutoCommit(false);
            try {
                int accountId;
                BigDecimal balance;
                try (PreparedStatement select = connection.prepareStatement(selectSql)) {
                    select.setString(1, accountNumber);
                    try (ResultSet result = select.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            System.out.println("Account not found.");
                            return;
                        }
                        accountId = result.getInt("account_id");
                        balance = result.getBigDecimal("balance");
                        if (balance == null) {
                            throw new SQLException("Account balance is NULL.");
                        }
                    }
                }

                if (!deposit && balance.compareTo(amount) < 0) {
                    connection.rollback();
                    System.out.println("Withdrawal denied: insufficient balance.");
                    return;
                }

                BigDecimal newBalance = deposit ? balance.add(amount) : balance.subtract(amount);
                if (newBalance.compareTo(MAX_BALANCE) > 0) {
                    connection.rollback();
                    System.out.println("Transaction denied: balance exceeds the account limit.");
                    return;
                }

                try (PreparedStatement update = connection.prepareStatement(updateSql)) {
                    update.setBigDecimal(1, newBalance);
                    update.setInt(2, accountId);
                    if (update.executeUpdate() != 1) {
                        throw new SQLException("The account balance was not updated.");
                    }
                }

                connection.commit();
                System.out.println((deposit ? "Deposit" : "Withdrawal")
                        + " successful. New balance: " + newBalance);
            } catch (SQLException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Bank transaction failed: " + exception.getMessage());
        }
    }

    private static void printAccounts(ResultSet results) throws SQLException {
        boolean found = false;
        System.out.printf("%-12s %-26s %-30s %16s%n",
                "ID", "Account holder", "Account number", "Balance");
        while (results.next()) {
            found = true;
            System.out.printf("%-12d %-26s %-30s %16s%n",
                    results.getInt("account_id"),
                    results.getString("account_holder"),
                    results.getString("account_number"),
                    results.getBigDecimal("balance"));
        }
        if (!found) {
            System.out.println("No accounts found.");
        }
    }
}
