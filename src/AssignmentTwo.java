import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Entry point for PROG2004 Assessment 2. The system has no user interface, so this class
 * stands in for the people who would use it: it creates objects, exercises their
 * behaviour and lets the classes report what they did on the console.
 *
 * @author Shuo Lu (25259133)
 */
public class AssignmentTwo {

    private static final String BACKUP_FILE = "park-backup.txt";
    private static final String CORRUPT_FILE = "park-backup-corrupt.txt";
    private static final String MISSING_FILE = "park-backup-missing.txt";
    private static final int INJECTED_BAD_LINES = 7;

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

        // ===== PART 2 - Modelling the park's attractions =====
        // Attraction is abstract, so no "generic attraction" can exist. Ride also
        // implements Inspectable, a contract it shares with Toilet.
        Display.heading("PART 2 - Modelling the park's attractions");

        Display.subheading("2.1 Creating a ride, a show and a toilet");
        Ride thunder = new Ride("101", "Thunder Mountain", 4, 120);
        Ride carousel = new Ride("102", "Merry-go-Round", 6, 90);
        Show dolphin = new Show("201", "Dolphin Splash", 8, 25, "Marine performance");
        Toilet northToilets = new Toilet("301", "North Toilets", "Beside the main gate");
        System.out.println(thunder);
        System.out.println(carousel);
        System.out.println(dolphin);
        System.out.println(northToilets);
        // This would not compile, which is the point of making Attraction abstract:
        //     Attraction generic = new Attraction("999", "Generic", 2);

        Display.subheading("2.2 One loop, three kinds of behaviour (polymorphism)");
        List<Attraction> allAttractions = new ArrayList<>();
        allAttractions.add(thunder);
        allAttractions.add(carousel);
        allAttractions.add(dolphin);
        for (Attraction attraction : allAttractions) {
            System.out.println("  ID " + attraction.getAttractionId() + " is a "
                    + attraction.getAttractionType() + " called \"" + attraction.getName()
                    + "\" taking " + attraction.getVisitorsPerCycle() + " visitor(s) per cycle."
                    + "  Can staff inspect it? " + (attraction instanceof Inspectable ? "yes" : "no"));
        }

        Display.subheading("2.3 Assigning and removing an operator");
        thunder.assignOperator(alice);
        thunder.removeOperator();
        thunder.removeOperator();          // there is nobody left to remove
        thunder.assignOperator(alice);
        dolphin.assignOperator(ben);

        Display.subheading("2.4 A staff member inspects a ride (Inspectable)");
        chloe.performInspection(thunder, true, "brakes and restraints checked");

        Display.subheading("2.5 The same method inspects a toilet, which is not an attraction");
        chloe.performInspection(northToilets, true, "cleaned and restocked");
        System.out.println("  The toilet is available to visitors again? " + northToilets.isAvailableToVisitors());

        // ===== PART 3 - The waiting line =====
        // A Queue (LinkedList): strictly first in, first out, with no cap.
        Display.heading("PART 3 - The waiting line");

        Display.subheading("3.1 Visitors join the line for Thunder Mountain");
        thunder.addToWaitingLine(hannah);
        thunder.addToWaitingLine(isaac);
        thunder.addToWaitingLine(graceOlder);
        thunder.addToWaitingLine(mia);       // 105 cm, and this ride requires 120 cm
        thunder.addToWaitingLine(daniel);

        Display.subheading("3.2 Displaying the line in the order the visitors joined");
        thunder.displayWaitingLine();

        Display.subheading("3.3 Serving the visitor at the front of the line");
        Visitor firstServed = thunder.removeNextFromWaitingLine();
        System.out.println("  The method returned: " + firstServed.getSummary());
        thunder.displayWaitingLine();

        Display.subheading("3.4 Mia is tall enough for the gentler ride, and an empty line reports itself");
        carousel.addToWaitingLine(mia);
        carousel.displayWaitingLine();
        carousel.removeNextFromWaitingLine();
        carousel.removeNextFromWaitingLine();   // the line is now empty
        carousel.displayWaitingLine();

        // ===== PART 4 - The visit history =====
        // An ArrayList: it grows, keeps service order, and may hold the same
        // visitor twice.
        Display.heading("PART 4 - The visit history");

        Display.subheading("4.1 Recording visitors in the Merry-go-Round's history");
        carousel.recordVisit(graceOlder);
        carousel.recordVisit(hannah);
        carousel.recordVisit(graceYounger);
        carousel.recordVisit(daniel);
        carousel.recordVisit(isaac);
        carousel.recordVisit(graceOlder);    // Grace came back for a second ride

        Display.subheading("4.2 Is a particular visitor in the history?");
        carousel.hasServed(daniel);
        carousel.hasServed(mia);
        Visitor hannahFromTheGate = new Visitor("9001", "Hannah Brooks", 34, 168, "VIP");
        System.out.println("  A brand new object carrying ID 9001 is still recognised:");
        carousel.hasServed(hannahFromTheGate);

        Display.subheading("4.3 How many seats has the attraction served?");
        System.out.println("  Merry-go-Round has served " + carousel.getSeatsServed()
                + " seat(s) (Grace Hall is counted twice because she rode twice).");

        Display.subheading("4.4 The history in the order visitors were served");
        carousel.displayVisitHistory();

        Display.subheading("4.5 The same history ordered by age (Comparable)");
        carousel.displayVisitHistoryByAge();

        Display.subheading("4.6 The same history ordered by name, then age (Comparator)");
        carousel.displayVisitHistoryByNameThenAge();

        // ===== PART 5 - Operating an attraction =====
        // runCycle() is final and shared; each kind supplies only its own rule
        // through findCycleRefusalReason().
        Display.heading("PART 5 - Operating an attraction");

        Display.subheading("5.1 A ride runs a cycle (before and after)");
        System.out.println("  Before: " + describeState(thunder));
        thunder.displayWaitingLine();
        thunder.runCycle();
        System.out.println("  After:  " + describeState(thunder));
        thunder.displayWaitingLine();
        thunder.displayVisitHistory();

        Display.subheading("5.2 A ride refuses to run when nobody is waiting");
        thunder.runCycle();

        Display.subheading("5.3 A ride refuses to run while it is closed for inspection");
        chloe.performInspection(thunder, false, "unusual noise from the lift hill");
        thunder.addToWaitingLine(hannah);
        thunder.runCycle();                                   // refused: closed
        chloe.performInspection(thunder, true, "faulty bearing replaced");
        thunder.runCycle();                                   // now it runs

        Display.subheading("5.4 An attraction refuses to run without an operator");
        carousel.runCycle();                                  // nobody on duty yet
        carousel.assignOperator(dan);

        Display.subheading("5.5 A show goes ahead even to an empty house");
        System.out.println("  Before: " + describeState(dolphin));
        dolphin.runCycle();                                   // nobody waiting, but it still runs
        System.out.println("  After:  " + describeState(dolphin));

        Display.subheading("5.6 The same show with an audience, and without an operator");
        dolphin.addToWaitingLine(daniel);
        dolphin.addToWaitingLine(graceYounger);
        dolphin.addToWaitingLine(mia);
        dolphin.runCycle();
        dolphin.removeOperator();
        dolphin.runCycle();                                   // refused: no operator
        dolphin.assignOperator(ben);

        // ===== PART 6 - Managing the park =====
        // A LinkedHashMap keyed by ID gives one-step lookup; a HashSet counts
        // distinct visitors.
        Display.heading("PART 6 - Managing the park");

        Display.subheading("6.1 Registering attractions of different kinds");
        ThemePark park = new ThemePark("Sunshine Bay Theme Park");
        Show magic = new Show("202", "The Grand Illusion", 30, "Magic");
        park.registerAttraction(thunder);
        park.registerAttraction(carousel);
        park.registerAttraction(dolphin);
        park.registerAttraction(magic);
        park.registerAttraction(new Ride("101", "Copy of Thunder Mountain", 4));  // duplicate ID
        park.registerAttraction(null);

        Display.subheading("6.2 Looking an attraction up directly by its identifier");
        Attraction found = park.findAttraction("201");
        System.out.println("  The object that came back:");
        System.out.println(found);
        park.findAttraction("999");

        Display.subheading("6.3 How busy has each attraction been?");
        park.displaySeatsServedPerAttraction();

        Display.subheading("6.4 How many different people has the park admitted?");
        park.displayDistinctVisitors();
        System.out.println("  countDistinctVisitors() = " + park.countDistinctVisitors()
                + ", while the attractions between them have served " + countSeats(park)
                + " seat(s): visitors who went on several attractions are counted once.");

        // ===== PART 7 - Backing up and restoring the park =====
        // One comma-separated text file, written and read with try-with-resources.
        // A single bad line is reported and skipped rather than losing the rest.
        Display.heading("PART 7 - Backing up and restoring the park");

        Display.subheading("7.1 A park where every attraction has visitors waiting and visitors served");
        thunder.addToWaitingLine(daniel);
        thunder.addToWaitingLine(graceOlder);
        carousel.addToWaitingLine(mia);
        carousel.addToWaitingLine(isaac);
        dolphin.addToWaitingLine(hannah);
        park.displaySeatsServedPerAttraction();

        Display.subheading("7.2 Saving the park to storage");
        ParkFileStore store = new ParkFileStore(BACKUP_FILE);
        store.save(park);
        showFirstLinesOfFile(BACKUP_FILE, 12);

        Display.subheading("7.3 Restoring the backup into a fresh, empty park");
        ThemePark restoredPark = store.load("Sunshine Bay Theme Park (restored)");
        compareParks(park, restoredPark);

        Display.subheading("7.4 What happens when the file is missing?");
        ParkFileStore missingStore = new ParkFileStore(MISSING_FILE);
        ThemePark fromMissing = missingStore.load("Park from a missing file");
        System.out.println("  The restore returned: " + (fromMissing == null ? "nothing" : fromMissing.toString())
                + " - and the program is still running.");

        Display.subheading("7.5 What happens when the file is corrupted?");
        createCorruptBackup(BACKUP_FILE, CORRUPT_FILE);
        ParkFileStore corruptStore = new ParkFileStore(CORRUPT_FILE);
        ThemePark fromCorrupt = corruptStore.load("Park from a corrupted file");
        if (fromCorrupt != null) {
            System.out.println("  Despite " + corruptStore.getSkippedLineCount()
                    + " unusable line(s), the park was rebuilt with " + fromCorrupt.getAttractionCount()
                    + " attraction(s) and " + fromCorrupt.countDistinctVisitors() + " distinct visitor(s).");
        }

        // ===== PART 8 - Running the park concurrently =====
        // Attractions operate at the same time, each adding to one park-wide total
        // that is protected with synchronized.
        Display.heading("PART 8 - Running the park concurrently");

        Display.subheading("8.1 Filling the queues for the evening session");
        park.resetVisitorsServedToday();
        List<Visitor> eveningCrowd = createCrowd(7001, 24);
        addToLines(eveningCrowd, thunder, carousel, dolphin);
        System.out.println("  Thunder Mountain: " + thunder.getWaitingCount() + " waiting | Merry-go-Round: "
                + carousel.getWaitingCount() + " waiting | Dolphin Splash: " + dolphin.getWaitingCount() + " waiting.");
        System.out.println("  Park-wide tally has been reset to " + park.getVisitorsServedToday() + ".");

        int seatsBeforeConcurrentRun = countSeats(park);

        Display.subheading("8.2 Two attractions running at the same time on their own threads");
        Thread thunderThread = new Thread(new AttractionRunner(thunder, 2), "Thunder-Mountain-Thread");
        Thread dolphinThread = new Thread(new AttractionRunner(dolphin, 2), "Dolphin-Splash-Thread");
        thunderThread.start();
        dolphinThread.start();
        try {
            // join() makes the main program wait until both have finished.
            thunderThread.join();
            dolphinThread.join();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            System.out.println("  The main program was interrupted while waiting for the attractions.");
        }
        System.out.println("  Both threads have finished. Park-wide tally so far: "
                + park.getVisitorsServedToday() + " visitor(s).");

        Display.subheading("8.3 The better way: hand every attraction to a pool of worker threads");
        magic.assignOperator(chloe);
        List<AttractionRunner> jobs = new ArrayList<>();
        jobs.add(new AttractionRunner(thunder, 2));
        jobs.add(new AttractionRunner(carousel, 2));
        jobs.add(new AttractionRunner(dolphin, 2));
        jobs.add(new AttractionRunner(magic, 2));

        ExecutorService pool = Executors.newFixedThreadPool(jobs.size());
        for (AttractionRunner job : jobs) {
            pool.execute(job);
        }
        pool.shutdown();
        try {
            // awaitTermination is how the main program waits for the whole pool.
            if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
                System.out.println("  The attractions did not finish in time; shutting the pool down.");
                pool.shutdownNow();
            }
        } catch (InterruptedException interrupted) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
            System.out.println("  The main program was interrupted while waiting for the pool.");
        }
        System.out.println("  Every attraction in the pool has finished.");

        Display.subheading("8.4 The final park-wide total");
        int seatsAfterConcurrentRun = countSeats(park);
        int seatsThisSession = seatsAfterConcurrentRun - seatsBeforeConcurrentRun;
        System.out.println("  Park-wide total reported by the shared variable : "
                + park.getVisitorsServedToday() + " visitor(s)");
        System.out.println("  Seats actually added to the attractions' histories: "
                + seatsThisSession + " visitor(s)");
        System.out.println("  The two agree? " + (park.getVisitorsServedToday() == seatsThisSession)
                + "  - the synchronized tally did not lose a single count.");
        park.displaySeatsServedPerAttraction();
        System.out.println();
        System.out.println("  " + park);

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

    // Tries to build a visitor from values that should be rejected, and reports why.
    private static void tryToCreateVisitor(String id, String name, int age, int heightCm) {
        try {
            Visitor impossible = new Visitor(id, name, age, heightCm);
            System.out.println("  Unexpectedly created: " + impossible.getSummary());
        } catch (IllegalArgumentException rejected) {
            System.out.println("  Rejected new Visitor(\"" + id + "\", \"" + name + "\", " + age
                    + ", " + heightCm + "): " + rejected.getMessage());
        }
    }

    private static String describeState(Attraction attraction) {
        return attraction.getName() + " - waiting: " + attraction.getWaitingCount()
                + ", seats served: " + attraction.getSeatsServed()
                + ", cycles run: " + attraction.getCyclesRun();
    }

    private static int countSeats(ThemePark park) {
        int seats = 0;
        for (Attraction attraction : park.getAttractions()) {
            seats += attraction.getSeatsServed();
        }
        return seats;
    }

    private static List<Visitor> createCrowd(int startId, int count) {
        String[] firstNames = {"Ava", "Noah", "Lily", "Ethan", "Zoe", "Liam", "Ruby", "Max"};
        List<Visitor> crowd = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String id = String.valueOf(startId + i);
            String name = firstNames[i % firstNames.length] + " Guest" + (i + 1);
            int age = 18 + (i % 40);
            int height = 150 + (i % 35);
            crowd.add(new Visitor(id, name, age, height));
        }
        return crowd;
    }

    // Uses the batch method, so the console gets one summary line per attraction
    // instead of 24 individual ones.
    private static void addToLines(List<Visitor> crowd, Attraction... attractions) {
        for (int i = 0; i < attractions.length; i++) {
            List<Visitor> share = new ArrayList<>();
            for (int j = i; j < crowd.size(); j += attractions.length) {
                share.add(crowd.get(j));
            }
            attractions[i].addAllToWaitingLine(share);
        }
    }

    private static void showFirstLinesOfFile(String fileName, int maxLines) {
        System.out.println("  The first " + maxLines + " line(s) of \"" + fileName + "\":");
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line = reader.readLine();
            int printed = 0;
            while (line != null && printed < maxLines) {
                System.out.println("      " + line);
                printed++;
                line = reader.readLine();
            }
            if (line != null) {
                System.out.println("      ... (the rest of the file follows the same format)");
            }
        } catch (IOException exception) {
            System.out.println("  Could not show the file: " + exception.getMessage());
        }
    }

    // Injects every way a record can be broken: a non-numeric value, an unknown type,
    // too few values, an unknown attraction, an empty ID, and two delimiter-only lines
    // (those last two are the case where String.split returns an empty array).
    private static void createCorruptBackup(String sourceFile, String targetFile) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(sourceFile))) {
            String line = reader.readLine();
            while (line != null) {
                lines.add(line);
                line = reader.readLine();
            }
        } catch (IOException exception) {
            System.out.println("  Could not read \"" + sourceFile + "\": " + exception.getMessage());
            return;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(targetFile))) {
            int injectAfter = Math.min(10, lines.size());
            for (int i = 0; i < lines.size(); i++) {
                writer.println(lines.get(i));
                if (i == injectAfter - 1) {
                    writer.println("RIDE,901,Broken Ride,four,120,0");
                    writer.println("WATERSLIDE,902,Mystery Slide,2,100,0");
                    writer.println("SHOW,903,Half A Record,10");
                    writer.println("QUEUE,999,9999,Ghost Visitor,30,170,VIP");
                    writer.println("HISTORY,101,,No Name,30,170,VIP");
                    writer.println(",,,");
                    writer.println(",");
                }
            }
            System.out.println("  Created a damaged copy \"" + targetFile + "\" containing "
                    + INJECTED_BAD_LINES + " deliberately unusable lines.");
        } catch (IOException exception) {
            System.out.println("  Could not write \"" + targetFile + "\": " + exception.getMessage());
        }
    }

    // Checks a restored park against the original, attraction by attraction.
    private static void compareParks(ThemePark original, ThemePark restored) {
        if (restored == null) {
            System.out.println("  Nothing was restored, so there is nothing to compare.");
            return;
        }
        boolean everythingMatches = original.getAttractionCount() == restored.getAttractionCount();
        System.out.println("  Attraction count: original " + original.getAttractionCount()
                + " / restored " + restored.getAttractionCount());

        for (Attraction before : original.getAttractions()) {
            Attraction after = restored.findAttractionQuietly(before.getAttractionId());
            if (after == null) {
                System.out.println("    ID " + before.getAttractionId() + " -> MISSING from the restored park.");
                everythingMatches = false;
                continue;
            }
            boolean matches = before.getAttractionType().equals(after.getAttractionType())
                    && before.getName().equals(after.getName())
                    && before.getVisitorsPerCycle() == after.getVisitorsPerCycle()
                    && before.getCyclesRun() == after.getCyclesRun()
                    && describeOperator(before).equals(describeOperator(after))
                    && sameVisitors(before.getWaitingLineSnapshot(), after.getWaitingLineSnapshot())
                    && sameVisitors(before.getVisitHistorySnapshot(), after.getVisitHistorySnapshot());
            everythingMatches = everythingMatches && matches;

            System.out.println("    ID " + before.getAttractionId() + " "
                    + (matches ? "MATCHES" : "DIFFERS") + ":");
            System.out.println("        original: " + summariseForComparison(before));
            System.out.println("        restored: " + summariseForComparison(after));
        }
        System.out.println("  Overall: the restored park is "
                + (everythingMatches ? "identical to" : "NOT identical to") + " the saved park.");
    }

    private static String describeOperator(Attraction attraction) {
        Staff operator = attraction.getOperator();
        return operator == null ? "none" : operator.getName() + "/" + operator.getId();
    }

    private static String summariseForComparison(Attraction attraction) {
        return attraction.getAttractionType() + " \"" + attraction.getName()
                + "\", operator " + describeOperator(attraction)
                + ", queue " + attraction.getWaitingCount()
                + ", history " + attraction.getSeatsServed()
                + ", cycles " + attraction.getCyclesRun();
    }

    // Compares position by position, including every attribute rather than just the ID.
    private static boolean sameVisitors(List<Visitor> before, List<Visitor> after) {
        if (before.size() != after.size()) {
            return false;
        }
        for (int i = 0; i < before.size(); i++) {
            Visitor one = before.get(i);
            Visitor two = after.get(i);
            if (!one.getId().equals(two.getId())
                    || !one.getName().equals(two.getName())
                    || one.getAge() != two.getAge()
                    || one.getHeightCm() != two.getHeightCm()
                    || !one.getTicketType().equals(two.getTicketType())) {
                return false;
            }
        }
        return true;
    }
}
