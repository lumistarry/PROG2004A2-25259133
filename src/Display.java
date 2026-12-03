/**
 * Keeps the console formatting in one place, so every part of the program prints in the
 * same layout.
 *
 * @author Shuo Lu (25259133)
 */
public final class Display {

    private static final int LINE_WIDTH = 78;
    private static final int LABEL_WIDTH = 17;

    private Display() {
    }

    /**
     * Builds one labelled detail line for a toString() method.
     *
     * @param label name of the attribute
     * @param value value to show
     * @return a line break followed by the aligned label and value
     */
    public static String detail(String label, String value) {
        return String.format("%n  %-" + LABEL_WIDTH + "s: %s", label, value);
    }

    /**
     * Prints a major heading, used to separate the eight parts of the demonstration.
     *
     * @param title the heading text
     */
    public static void heading(String title) {
        System.out.println();
        System.out.println("=".repeat(LINE_WIDTH));
        System.out.println(title);
        System.out.println("=".repeat(LINE_WIDTH));
    }

    /**
     * Prints a minor heading, used for the steps inside one part.
     *
     * @param title the heading text
     */
    public static void subheading(String title) {
        System.out.println();
        System.out.println("-- " + title + " " + "-".repeat(Math.max(3, LINE_WIDTH - title.length() - 4)));
    }
}
