import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Reads and validates console input. Every read method keeps asking until a
 * valid value is given. Typing "cancel" at any prompt abandons the operation.
 */
public class InputValidator {

    /** Thrown when the user types "cancel" to leave the current operation. */
    public static class CancelledException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public CancelledException() {
            super("Cancelled");
        }
    }

    private final Scanner scanner;

    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    // Raw line; EOF (Ctrl+D / end of piped input) is reported as end of session.
    public String readLine(String prompt) {

        System.out.print(prompt);

        try {
            String line = scanner.nextLine().trim();

            if (line.equalsIgnoreCase("cancel")) {
                throw new CancelledException();
            }

            return line;

        } catch (NoSuchElementException e) {
            throw new IllegalStateException("Input closed.");
        }
    }

    public String readNonEmpty(String prompt, String fieldName) {

        while (true) {

            String value = readLine(prompt);

            if (value.isEmpty()) {
                System.out.println("  Error: " + fieldName + " cannot be empty.");
                continue;
            }

            return value;
        }
    }

    // Student ID: letters, numbers, _ and - (same rule as the original form)
    public static boolean isValidId(String id) {
        return id.matches("[A-Za-z0-9_-]+");
    }

    // Name: letters, spaces, . ' - (same rule as the original form)
    public static boolean isValidName(String name) {
        return name.matches("[\\p{L} .'-]+");
    }

    // Roll number: letters, numbers, _ and -
    public static boolean isValidRoll(String roll) {
        return roll.matches("[A-Za-z0-9_-]+");
    }

    public int readMenuChoice(String prompt, int min, int max) {

        while (true) {

            String text = readLine(prompt);

            try {
                int choice = Integer.parseInt(text);

                if (choice >= min && choice <= max) {
                    return choice;
                }

            } catch (NumberFormatException ignored) {
                // fall through to the error message
            }

            System.out.println("  Invalid choice. Please enter a number from "
                    + min + " to " + max + ".");
        }
    }

    public double readPositiveNumber(String prompt, String fieldName) {

        while (true) {

            double value = readNumber(prompt, fieldName);

            if (value <= 0) {
                System.out.println("  Error: " + fieldName
                        + " must be greater than 0.");
                continue;
            }

            return value;
        }
    }

    public double readObtainedMarks(String prompt, double maximum) {

        while (true) {

            double value = readNumber(prompt, "Obtained marks");

            if (value < 0) {
                System.out.println("  Error: Marks cannot be negative.");
            } else if (value > maximum) {
                System.out.println("  Error: Obtained marks cannot exceed "
                        + "maximum marks (" + formatMarks(maximum) + ").");
            } else {
                return value;
            }
        }
    }

    private double readNumber(String prompt, String fieldName) {

        while (true) {

            String text = readLine(prompt);

            try {
                double value = Double.parseDouble(text);

                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    throw new NumberFormatException();
                }

                return value;

            } catch (NumberFormatException e) {
                System.out.println("  Error: " + fieldName
                        + " must be a valid number.");
            }
        }
    }

    public boolean readYesNo(String prompt) {

        while (true) {

            String text = readLine(prompt).toLowerCase();

            if (text.equals("y") || text.equals("yes")) {
                return true;
            }

            if (text.equals("n") || text.equals("no")) {
                return false;
            }

            System.out.println("  Please answer y or n.");
        }
    }

    private static String formatMarks(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v)
                : String.format("%.2f", v);
    }
}
