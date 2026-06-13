package library.util;

import java.util.Scanner;

/**
 * Utility class providing input validation, formatting helpers, and console tools.
 * Demonstrates: Static methods, String manipulation, Data validation, Loops.
 *
 * JVM Note: Static methods belong to the Class object in the Method Area,
 * not to any individual instance on the Heap.
 */
public class InputValidator {

    // Static Scanner shared across the application (one instance = one System.in stream)
    private static final Scanner scanner = new Scanner(System.in);

    // Private constructor — this is a utility class, never instantiated
    private InputValidator() {}

    // ──────────────────────────────────────────────────────────────────────────
    // Console Input Helpers
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Reads a non-empty string from the console.
     * Loops (while) until valid input is given — demonstrates loop + validation.
     */
    public static String readNonEmptyString(String prompt) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("  ⚠ Input cannot be empty. Please try again.");
        }
    }

    /**
     * Reads an integer within a given range.
     * Demonstrates: Exception handling for NumberFormatException, loop control.
     */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) return value;
                System.out.printf("  ⚠ Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                // NumberFormatException is caught here — demonstrates checked exception handling
                System.out.println("  ⚠ Invalid number format. Please enter digits only.");
            }
        }
    }

    /**
     * Reads a 4-digit publication year between 1800 and the current year.
     */
    public static int readYear(String prompt) {
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        return readInt(prompt, 1800, currentYear);
    }

    /**
     * Reads a yes/no confirmation from the user.
     * @return true if user confirms with 'y' or 'yes'.
     */
    public static boolean readConfirmation(String prompt) {
        System.out.print(prompt + " (y/n): ");
        String input = scanner.nextLine().trim().toLowerCase();
        return input.equals("y") || input.equals("yes");
    }

    /**
     * Reads raw input (allows empty string — used for optional fields).
     */
    public static String readOptionalString(String prompt, String defaultValue) {
        System.out.print(prompt + " [default: " + defaultValue + "]: ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Validation Methods
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Validates that an ID follows the format: prefix + digits (e.g., "B001", "M012").
     */
    public static boolean isValidId(String id) {
        return id != null && id.matches("[A-Z]{1,3}\\d{3,6}");
    }

    /**
     * Basic email format check.
     */
    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    /**
     * Validates ISBN-10 or ISBN-13 format (digits and optional hyphens).
     */
    public static boolean isValidIsbn(String isbn) {
        if (isbn == null) return false;
        String digits = isbn.replaceAll("-", "");
        return digits.matches("\\d{10}|\\d{13}");
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Console Display Helpers
    // ──────────────────────────────────────────────────────────────────────────

    /** Prints a horizontal separator line. */
    public static void printSeparator() {
        System.out.println("──────────────────────────────────────────────────────");
    }

    /** Prints a double-line header separator. */
    public static void printHeader(String title) {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.printf("   %s%n", title.toUpperCase());
        System.out.println("══════════════════════════════════════════════════════");
    }

    /** Prints a success message. */
    public static void printSuccess(String message) {
        System.out.println("\n  ✔ SUCCESS: " + message);
    }

    /** Prints an error message. */
    public static void printError(String message) {
        System.out.println("\n  ✘ ERROR: " + message);
    }

    /** Prints an informational message. */
    public static void printInfo(String message) {
        System.out.println("  ℹ " + message);
    }

    /** Pauses execution and waits for the user to press Enter. */
    public static void pressEnterToContinue() {
        System.out.print("\n  Press ENTER to continue...");
        scanner.nextLine();
    }

    /** Returns the shared Scanner instance. */
    public static Scanner getScanner() {
        return scanner;
    }
}
