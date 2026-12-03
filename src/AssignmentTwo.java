import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entry point for PROG2004 Assessment 2. The system has no user interface, so this class
 * stands in for the people who would use it: it creates objects, exercises their
 * behaviour and lets the classes report what they did on the console.
 *
 * @author Shuo Lu (25259133)
 */
public class AssignmentTwo {

    private AssignmentTwo() {
    }

    /**
     * Runs the whole demonstration, one part of the assignment at a time.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        Display.heading("PROG2004 Assessment 2 - Theme Park Attraction and Visitor Management");

        // ===== PART 1 - Modelling the park's people =====
        // Staff and Visitor both extend the abstract Person class. Visitor adds
        // Comparable (ordering by age) and equals/hashCode (identity by ID).
        Display.heading("PART 1 - Modelling the park's people");

        Display.subheading("1.1 Creating staff and printing all of their details");
        Staff alice = new Staff("2001", "Alice Nguyen", 41, "Senior Ride Operator", 7);
        Staff ben = new Staff("2002", "Ben Carter", 24);           // overload: default job title
        Staff chloe = new Staff("2003", "Chloe Diaz", 33, "Safety Inspector", 4);
        Staff dan = new Staff("2004", "Dan Okafor", 29, "Ride Operator", 2);
        System.out.println(alice);
        System.out.println(ben);
        System.out.println(chloe);
        System.out.println(dan);

        Display.subheading("1.2 Creating visitors and printing all of their details");
        Visitor hannah = new Visitor("9001", "Hannah Brooks", 34, 168, "VIP");
        Visitor isaac = new Visitor("9002", "Isaac Wong", 12, 145);  // overload: Standard ticket
        Visitor graceOlder = new Visitor("9003", "Grace Hall", 27, 160, "Standard");
        Visitor daniel = new Visitor("9004", "Daniel Kim", 52, 177, "Season Pass");
        Visitor graceYounger = new Visitor("9005", "Grace Hall", 19, 158);
        Visitor mia = new Visitor("9006", "Mia Patel", 7, 105);
        System.out.println(hannah);
        System.out.println(isaac);
        System.out.println(mia);

        Display.subheading("1.3 Ordering visitors by age (Visitor implements Comparable)");
        List<Visitor> guestList = new ArrayList<>();
        guestList.add(hannah);
        guestList.add(isaac);
        guestList.add(graceOlder);
        guestList.add(daniel);
        guestList.add(graceYounger);
        guestList.add(mia);
        System.out.println("  Before sorting (the order they arrived at the gate):");
        printVisitorList(guestList);
        Collections.sort(guestList);   // uses Visitor.compareTo, whose natural order is age
        System.out.println("  After Collections.sort(...) - youngest first:");
        printVisitorList(guestList);
        System.out.println("  Direct comparison: isaac.compareTo(daniel) = " + isaac.compareTo(daniel)
                + " (negative means Isaac is younger).");

        Display.subheading("1.4 Two visitor objects that describe the same person");
        Visitor hannahAgain = new Visitor("9001", "H. Brooks", 34, 168, "VIP");
        System.out.println("  A second object carrying ID 9001 equals the original? "
                + hannahAgain.equals(hannah) + "  (equals and hashCode use the ID)");
        System.out.println("  Matching hash codes? " + (hannahAgain.hashCode() == hannah.hashCode()));

        Display.subheading("1.5 An object can never be put into an invalid state");
        tryToCreateVisitor("ABC123", "Bad ID", 30, 170);     // the ID must be numbers only
        tryToCreateVisitor("9099", "   ", 30, 170);          // the name must not be empty
        tryToCreateVisitor("9099", "Too Old", 500, 170);     // the age must be realistic
        tryToCreateVisitor("9099", "Too Short", 30, 5);      // the height must be realistic
        try {
            hannah.setAge(-4);
        } catch (IllegalArgumentException rejected) {
            System.out.println("  Rejected setAge(-4): " + rejected.getMessage());
        }
        System.out.println("  Hannah is unchanged: " + hannah.getSummary());

        Display.heading("End of demonstration - PROG2004 A2, Shuo Lu (25259133)");
    }

    // ---------------------------------------------------------------------
    // Helper methods used by the demonstration above
    // ---------------------------------------------------------------------

    private static void printVisitorList(List<Visitor> visitors) {
        for (int i = 0; i < visitors.size(); i++) {
            System.out.println("      " + (i + 1) + ". " + visitors.get(i).getSummary());
        }
    }

    private static void tryToCreateVisitor(String id, String name, int age, int heightCm) {
        try {
            Visitor impossible = new Visitor(id, name, age, heightCm);
            System.out.println("  Unexpectedly created: " + impossible.getSummary());
        } catch (IllegalArgumentException rejected) {
            System.out.println("  Rejected new Visitor(\"" + id + "\", \"" + name + "\", " + age
                    + ", " + heightCm + "): " + rejected.getMessage());
        }
    }
}
