//keeps all console formatting consistent


public final class Display {

    private static final int LABEL_WIDTH = 17;

    private Display() {
    }


    public static String detail(String label, String value) {
        return String.format("%n  %-" + LABEL_WIDTH + "s: %s", label, value);
    }

    public static void heading(String title) {
        System.out.println("\n=== " + title + " ===");
    }

    public static void subheading(String title) {
        System.out.println("\n-- " + title);
    }
}



