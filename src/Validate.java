/**
 * Validation helpers shared by the classes in this system. Each method either returns
 * a cleaned-up value or throws, so a caller can never finish building an invalid object.
 *
 * @author Shuo Lu (25259133)
 */
public final class Validate {

    private Validate() {
    }

    /**
     * @param value     the text to check
     * @param fieldName name of the field, used in the error message
     * @return the text, trimmed
     * @throws IllegalArgumentException if it is null or only whitespace
     */
    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty.");
        }
        return value.trim();
    }

    /**
     * Checks that an identifier is made up of digits only, as the brief requires.
     *
     * @param value     the identifier to check
     * @param fieldName name of the field, used in the error message
     * @return the identifier, trimmed
     * @throws IllegalArgumentException if it is empty or holds a non-digit
     */
    public static String requireDigits(String value, String fieldName) {
        String text = requireText(value, fieldName);
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                throw new IllegalArgumentException(
                        fieldName + " must contain numbers only, but was \"" + text + "\".");
            }
        }
        return text;
    }

    /**
     * @param value     the number to check
     * @param minimum   smallest acceptable value, inclusive
     * @param maximum   largest acceptable value, inclusive
     * @param fieldName name of the field, used in the error message
     * @return the number itself
     * @throws IllegalArgumentException if it falls outside the range
     */
    public static int requireRange(int value, int minimum, int maximum, String fieldName) {
        if (value < minimum || value > maximum) {
            throw new IllegalArgumentException(fieldName + " must be between "
                    + minimum + " and " + maximum + ", but was " + value + ".");
        }
        return value;
    }
}
