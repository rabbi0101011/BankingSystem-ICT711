/**
 * Validator.java
 * Centralised input validation for email and phone numbers.
 * Fixes A3 feedback: "validation is not done for email or phone number"
 *
 * ICT711 Programming and Algorithms - Assessment 4
 */
public class Validator {

    /**
     * Validates email format: must contain '@', a domain part, and a '.'
     * after the '@'. Examples: user@bank.com ✓  | badEmail ✗
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        String e = email.trim();
        int atIndex = e.indexOf('@');
        if (atIndex <= 0) return false;                    // '@' must not be first
        String domain = e.substring(atIndex + 1);
        return domain.contains(".") && domain.length() > 2; // must have dot in domain
    }

    /**
     * Validates phone number: digits only, between 7 and 15 characters,
     * optionally leading '+'. Examples: 0412345678 ✓ | abc ✗
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return false;
        String p = phone.trim();
        // Allow optional leading '+'
        String digits = p.startsWith("+") ? p.substring(1) : p;
        return digits.matches("\\d{7,14}");
    }

    /**
     * Validates account balance: must be a non-negative number.
     */
    public static boolean isValidBalance(String input) {
        try {
            double val = Double.parseDouble(input);
            return val >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validates that a string is a positive double.
     */
    public static boolean isPositiveDouble(String input) {
        try {
            return Double.parseDouble(input) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
