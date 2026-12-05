//shared validation for constructors and controlled mutators
public final class Validate {



    private Validate() {
    }

    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty.");
        }
        return value.trim();
    }



    //ASCII digits are used so an ID never loses leading zeroes
    public static String requireDigits(String value, String fieldName) {
        String text = requireText(value, fieldName);
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character < '0' || character > '9') {
                throw new IllegalArgumentException(fieldName + " must contain digits only: " + text);
            }
        }
        return text;
    }


    public static int requireRange(int value, int minimum, int maximum, String fieldName) {
        if (value < minimum || value > maximum) {
            throw new IllegalArgumentException(fieldName + " must be between "
                    + minimum + " and " + maximum + ", but was " + value + ".");
        }
        return value;
    }
}




