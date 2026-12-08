package jdbc.crud;

import java.math.BigDecimal;
import java.util.Scanner;

final class ConsoleInput {
    private static final Scanner SCANNER = new Scanner(System.in);

    private ConsoleInput() {
    }

    static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This value cannot be empty.");
        }
    }

    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(SCANNER.nextLine().trim());
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    static int readNonNegativeInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Value cannot be negative.");
        }
    }

    static double readNonNegativeDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(SCANNER.nextLine().trim());
                if (Double.isFinite(value) && value >= 0) {
                    return value;
                }
            } catch (NumberFormatException exception) {
                // Use the same message for invalid text and negative values.
            }
            System.out.println("Enter a non-negative number.");
        }
    }

    static BigDecimal readMoney(String prompt, boolean allowZero) {
        while (true) {
            System.out.print(prompt);
            try {
                BigDecimal value = new BigDecimal(SCANNER.nextLine().trim());
                boolean validSign = allowZero ? value.signum() >= 0 : value.signum() > 0;
                if (validSign && value.scale() <= 2) {
                    BigDecimal scaled = value.setScale(2);
                    if (scaled.precision() <= 12) {
                        return scaled;
                    }
                }
            } catch (NumberFormatException exception) {
                // Use the same message for invalid text and out-of-range values.
            }
            System.out.println("Enter an amount with at most two decimal places and a valid range.");
        }
    }
}
