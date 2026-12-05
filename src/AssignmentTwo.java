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


//scripted eight-part demonstration followed by an interactive console
public class AssignmentTwo {

    private static final String BACKUP_FILE = "park-backup.txt";
    private static final String CORRUPT_FILE = "park-backup-corrupt.txt";
    private static final String MISSING_FILE = "park-backup-missing.txt";

    private AssignmentTwo() {
    }



    public static void main(String[] args) {
        Display.heading("PROG2004 A2 - Theme Park Management");
        DemoContext ctx = new DemoContext();

        //run the required demonstrations in order
        part1People(ctx);
        part2Attractions(ctx);
        part3WaitingLine(ctx);
        part4VisitHistory(ctx);
        part5OperatingAttractions(ctx);
        part6ManagingPark(ctx);
        part7BackupAndRestore(ctx);
        if (!part8Concurrency(ctx)) {
            return; //an interrupted concurrent run ends the demonstration
        }

        //only offer input after the required eight parts have finished
        runInteractiveDemo(ctx.park);
        Display.heading("End of demonstration");
    }


    //shared objects keep the eight demonstrations connected without global state
    private static final class DemoContext {

        private final Staff alice = new Staff("2001", "Alice Nguyen", 41, "Senior Ride Operator", 7);
        private final Staff ben = new Staff("2002", "Ben Carter", 24);
        private final Staff chloe = new Staff("2003", "Chloe Diaz", 33, "Safety Inspector", 4);
        private final Staff dan = new Staff("2004", "Dan Okafor", 29, "Ride Operator", 2);

        private final Visitor hannah = new Visitor("9001", "Hannah Brooks", 34, 168, "VIP");
        private final Visitor isaac = new Visitor("9002", "Isaac Wong", 12, 145);
        private final Visitor graceOlder = new Visitor("9003", "Grace Hall", 27, 150);
        private final Visitor daniel = new Visitor("9004", "Daniel Kim", 52, 177, "Season Pass");
        private final Visitor graceYounger = new Visitor("9005", "Grace Hall", 19, 158);
        private final Visitor mia = new Visitor("9006", "Mia Patel", 7, 105);

        private final Ride thunder = new Ride("101", "Thunder Mountain", 4, 120);
        private final Ride carousel = new Ride("102", "Merry-go-Round", 6, 90);
        private final Show dolphin = new Show("201", "Dolphin Splash", 8, 25, "Marine performance");
        private final Show magic = new Show("202", "The Grand Illusion", 2, "Magic");
        private final Toilet toilets = new Toilet("301", "North Toilets", "Main gate");
        private final ThemePark park = new ThemePark("Sunshine Bay Theme Park");
    }

    //part 1: people, identity, validation and age ordering
    private static void part1People(DemoContext ctx) {
        Display.heading("PART 1 - People");
        printDetails(ctx.alice, ctx.ben, ctx.chloe, ctx.dan);

        printDetails(ctx.hannah, ctx.isaac, ctx.graceOlder,
                ctx.daniel, ctx.graceYounger, ctx.mia);
        List<Visitor> visitors = new ArrayList<>();
        Collections.addAll(visitors, ctx.hannah, ctx.isaac, ctx.graceOlder,
                ctx.daniel, ctx.graceYounger, ctx.mia);
        Collections.sort(visitors);
        System.out.println("Visitors ordered by age:");
        printVisitorList(visitors);
        System.out.println("Same ID denotes the same visitor? "
                + ctx.hannah.equals(new Visitor("9001", "H. Brooks", 34, 168)));
        try {
            new Visitor("ABC123", "Invalid", 30, 170);
        } catch (IllegalArgumentException exception) {
            System.out.println("Rejected non-numeric ID: " + exception.getMessage());
        }
        try {
            ctx.alice.setAge(10);
        } catch (IllegalArgumentException exception) {
            System.out.println("Rejected invalid staff age: " + exception.getMessage());
        }
    }

    //part 2: attraction hierarchy, operators and shared inspection contract
    private static void part2Attractions(DemoContext ctx) {
        Display.heading("PART 2 - Attractions and inspection");
        printDetails(ctx.thunder, ctx.carousel, ctx.dolphin, ctx.toilets);
        //Attraction generic = new Attraction("999", "Generic", 2); //abstract: illegal

        ctx.thunder.assignOperator(ctx.alice);
        ctx.thunder.removeOperator();
        ctx.thunder.assignOperator(ctx.alice);
        ctx.dolphin.assignOperator(ctx.ben);
        ctx.chloe.performInspection(ctx.thunder, true, "brakes and restraints checked");
        ctx.chloe.performInspection(ctx.toilets, true, "cleaned and restocked");
    }


    //part 3: unbounded FIFO waiting line
    private static void part3WaitingLine(DemoContext ctx) {
        Display.heading("PART 3 - Waiting line");
        ctx.thunder.addToWaitingLine(ctx.hannah);
        ctx.thunder.addToWaitingLine(ctx.isaac);
        ctx.thunder.addToWaitingLine(ctx.graceOlder);
        ctx.thunder.addToWaitingLine(ctx.mia); //refused: below Thunder's height limit
        ctx.thunder.addToWaitingLine(ctx.daniel);
        ctx.thunder.displayWaitingLine();
        Visitor next = ctx.thunder.removeNextFromWaitingLine();
        System.out.println("Removed next visitor: " + next.getSummary());
        ctx.thunder.displayWaitingLine();
    }


    //part 4: repeatable visit history and two independent orderings
    private static void part4VisitHistory(DemoContext ctx) {
        Display.heading("PART 4 - Visit history");
        ctx.carousel.recordVisit(ctx.graceOlder);
        ctx.carousel.recordVisit(ctx.hannah);
        ctx.carousel.recordVisit(ctx.graceYounger);
        ctx.carousel.recordVisit(ctx.daniel);
        ctx.carousel.recordVisit(ctx.isaac);
        ctx.carousel.recordVisit(ctx.graceOlder); //duplicates are valid seat records
        ctx.carousel.hasServed(ctx.daniel);
        ctx.carousel.hasServed(ctx.mia);
        ctx.carousel.hasServed(new Visitor("9001", "Different name", 34, 168));
        System.out.println("History size: " + ctx.carousel.getSeatsServed());
        ctx.carousel.displayVisitHistory();
        ctx.carousel.displayVisitHistoryByAge();
        ctx.carousel.displayVisitHistoryByNameThenHeight();
    }

    //part 5: shared cycle procedure with subclass-specific refusal rules
    private static void part5OperatingAttractions(DemoContext ctx) {
        Display.heading("PART 5 - Operating attractions");
        showCycle(ctx.thunder);
        ctx.thunder.displayWaitingLine();
        ctx.thunder.displayVisitHistory();
        ctx.thunder.runCycle(); //ride refuses an empty queue

        ctx.chloe.performInspection(ctx.thunder, false, "unusual lift-hill noise");
        ctx.thunder.addToWaitingLine(ctx.hannah);
        ctx.thunder.runCycle(); //refused while closed
        ctx.chloe.performInspection(ctx.thunder, true, "bearing replaced");
        ctx.thunder.runCycle();

        ctx.carousel.runCycle(); //no operator
        ctx.carousel.assignOperator(ctx.dan);
        showCycle(ctx.dolphin); //empty show still completes a cycle
        ctx.dolphin.addToWaitingLine(ctx.daniel);
        ctx.dolphin.addToWaitingLine(ctx.graceYounger);
        ctx.dolphin.addToWaitingLine(ctx.mia);
        ctx.dolphin.runCycle();
        ctx.dolphin.removeOperator();
        ctx.dolphin.runCycle(); //show also needs an operator
        ctx.dolphin.assignOperator(ctx.ben);
    }

    //part 6: direct map lookup, seat totals and distinct visitors
    private static void part6ManagingPark(DemoContext ctx) {
        Display.heading("PART 6 - Managing the park");
        ctx.park.registerAttraction(ctx.thunder);
        ctx.park.registerAttraction(ctx.carousel);
        ctx.park.registerAttraction(ctx.dolphin);
        ctx.park.registerAttraction(ctx.magic);
        ctx.park.registerAttraction(new Ride("101", "Duplicate ID", 4));
        System.out.println(ctx.park.findAttraction("201"));
        ctx.park.findAttraction("999");
        ctx.park.displaySeatsServedPerAttraction();
        ctx.park.displayDistinctVisitors();
    }

    //part 7: complete backup, fresh restore and malformed-file recovery
    private static void part7BackupAndRestore(DemoContext ctx) {
        Display.heading("PART 7 - Backup and restore");
        ctx.thunder.addToWaitingLine(ctx.daniel);
        ctx.thunder.addToWaitingLine(ctx.graceOlder);
        ctx.carousel.addToWaitingLine(ctx.mia);
        ctx.carousel.addToWaitingLine(ctx.isaac);
        ctx.dolphin.addToWaitingLine(ctx.hannah);
        ctx.magic.assignOperator(ctx.chloe);
        ctx.magic.addToWaitingLine(ctx.hannah);
        ctx.magic.addToWaitingLine(ctx.daniel);
        ctx.magic.addToWaitingLine(ctx.graceYounger);
        ctx.magic.runCycle(); //every attraction now has history and a waiting visitor

        ParkFileStore store = new ParkFileStore(BACKUP_FILE);
        boolean saved = store.save(ctx.park);
        if (saved) {
            ThemePark restored = store.load(ctx.park.getParkName());
            compareParks(ctx.park, restored);
        }

        ThemePark missing = new ParkFileStore(MISSING_FILE).load("Missing-file park");
        System.out.println("Missing-file restore returned null? " + (missing == null));
        if (saved) {
            createCorruptBackup(BACKUP_FILE, CORRUPT_FILE);
            ParkFileStore corruptStore = new ParkFileStore(CORRUPT_FILE);
            ThemePark recovered = corruptStore.load("Corrupt-file park");
            if (recovered != null) {
                System.out.println("Recovered " + recovered.getAttractionCount()
                        + " attractions; skipped " + corruptStore.getSkippedLineCount() + " bad lines.");
            }
        }
    }

    //part 8: concurrent cycles updating one synchronized park tally
    private static boolean part8Concurrency(DemoContext ctx) {
        Display.heading("PART 8 - Running the park concurrently");
        ctx.park.resetVisitorsServedToday();
        addToLines(createCrowd(7001, 24), ctx.thunder, ctx.carousel, ctx.dolphin);
        System.out.println("Waiting: Thunder=" + ctx.thunder.getWaitingCount()
                + ", Carousel=" + ctx.carousel.getWaitingCount()
                + ", Dolphin=" + ctx.dolphin.getWaitingCount()
                + ", Magic=" + ctx.magic.getWaitingCount());
        int seatsBefore = ctx.park.getTotalSeatsServed();

        Thread rideThread = new Thread(new AttractionRunner(ctx.thunder, 2), "ride-thread");
        Thread showThread = new Thread(new AttractionRunner(ctx.dolphin, 2), "show-thread");
        rideThread.start();
        showThread.start();
        try {
            rideThread.join();
            showThread.join();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("Interrupted before all manual threads finished; demonstration stopped.");
            return false;
        }
        System.out.println("Both joined threads finished; tally=" + ctx.park.getVisitorsServedToday());

        List<AttractionRunner> jobs = new ArrayList<>();
        jobs.add(new AttractionRunner(ctx.thunder, 2));
        jobs.add(new AttractionRunner(ctx.carousel, 2));
        jobs.add(new AttractionRunner(ctx.dolphin, 2));
        jobs.add(new AttractionRunner(ctx.magic, 2));
        ExecutorService pool = Executors.newFixedThreadPool(jobs.size());
        for (AttractionRunner job : jobs) {
            pool.execute(job);
        }
        pool.shutdown();
        try {
            if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
                pool.shutdownNow();
                System.out.println("Pool did not finish; demonstration stopped.");
                return false;
            }
        } catch (InterruptedException exception) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
            System.out.println("Interrupted before the pool finished; demonstration stopped.");
            return false;
        }
        System.out.println("All pooled jobs finished.");

        int sessionSeats = ctx.park.getTotalSeatsServed() - seatsBefore; //isolate concurrent session
        System.out.println("Shared tally=" + ctx.park.getVisitorsServedToday()
                + ", actual session seats=" + sessionSeats
                + ", equal? " + (ctx.park.getVisitorsServedToday() == sessionSeats));
        ctx.park.displaySeatsServedPerAttraction();
        return true;
    }


    //starts only after the required eight-part simulation has finished
    private static void runInteractiveDemo(ThemePark park) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        System.out.println("Interactive console. No GUI is required.");
        while (true) {
            System.out.println("\n1. List attractions");
            System.out.println("2. Create a visitor and join a queue");
            System.out.println("3. Run one attraction cycle");
            System.out.println("0. Exit interactive mode");
            String choice = readInput(scanner, "Choose an option: ");
            if (choice == null || choice.equals("0")) {
                return;
            }
            switch (choice) {
                case "1":
                    park.displaySeatsServedPerAttraction();
                    break;
                case "2":
                    addInteractiveVisitor(park, scanner);
                    break;
                case "3":
                    Attraction attraction = chooseAttraction(park, scanner);
                    if (attraction != null) {
                        showCycle(attraction);
                    }
                    break;
                default:
                    System.out.println("Unknown option; choose 0, 1, 2 or 3.");
            }
        }
    }

    //list the available IDs, then resolve the user's input through the map
    private static Attraction chooseAttraction(ThemePark park, java.util.Scanner scanner) {
        park.displaySeatsServedPerAttraction();
        String id = readInput(scanner, "Attraction ID (blank to cancel): ");
        return id == null || id.isEmpty() ? null : park.findAttraction(id);
    }

    //reuse Visitor validation and the normal queue rules for interactive input
    private static void addInteractiveVisitor(ThemePark park, java.util.Scanner scanner) {
        Attraction attraction = chooseAttraction(park, scanner);
        if (attraction == null) {
            return;
        }
        String id = readInput(scanner, "Visitor ID (digits only): ");
        String name = readInput(scanner, "Visitor name: ");
        String ageText = readInput(scanner, "Visitor age: ");
        String heightText = readInput(scanner, "Visitor height in cm: ");
        if (id == null || name == null || ageText == null || heightText == null) {
            return;
        }
        try {
            Visitor visitor = new Visitor(id, name, Integer.parseInt(ageText),
                    Integer.parseInt(heightText));
            attraction.addToWaitingLine(visitor);
        } catch (NumberFormatException exception) {
            System.out.println("Age and height must be whole numbers.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Visitor rejected: " + exception.getMessage());
        }
    }

    //return null at end-of-input so the menu can close cleanly
    private static String readInput(java.util.Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().replace("\uFEFF", "").trim() : null;
    }

    private static void printDetails(Object... objects) {
        for (Object object : objects) {
            System.out.println(object);
        }
    }

    private static void printVisitorList(List<Visitor> visitors) {
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor.getSummary());
        }
    }

    private static void showCycle(Attraction attraction) {
        System.out.println("Before: waiting=" + attraction.getWaitingCount()
                + ", history=" + attraction.getSeatsServed()
                + ", cycles=" + attraction.getCyclesRun());
        attraction.runCycle();
        System.out.println("After:  waiting=" + attraction.getWaitingCount()
                + ", history=" + attraction.getSeatsServed()
                + ", cycles=" + attraction.getCyclesRun());
    }

    private static List<Visitor> createCrowd(int firstId, int count) {
        List<Visitor> crowd = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            crowd.add(new Visitor(String.valueOf(firstId + i), "Guest" + (i + 1),
                    18 + i % 40, 150 + i % 35));
        }
        return crowd;
    }

    //distribute arrivals cyclically while preserving relative arrival order
    private static void addToLines(List<Visitor> crowd, Attraction... attractions) {
        for (int i = 0; i < attractions.length; i++) {
            List<Visitor> group = new ArrayList<>();
            for (int j = i; j < crowd.size(); j += attractions.length) {
                group.add(crowd.get(j));
            }
            attractions[i].addAllToWaitingLine(group);
        }
    }

    //copy a valid backup and inject seven malformed records
    private static void createCorruptBackup(String source, String target) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(source))) {
            String line = reader.readLine();
            while (line != null) {
                lines.add(line);
                line = reader.readLine();
            }
        } catch (IOException exception) {
            System.out.println("Could not read source backup: " + exception.getMessage());
            return;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(target))) {
            int insertAfter = Math.min(10, lines.size());
            for (int i = 0; i < lines.size(); i++) {
                writer.println(lines.get(i));
                if (i == insertAfter - 1) {
                    writer.println("RIDE,901,Broken Ride,four,120,0");
                    writer.println("WATERSLIDE,902,Unknown,2,100,0");
                    writer.println("SHOW,903,Too Short,10");
                    writer.println("QUEUE,999,9999,Unknown Attraction,30,170,VIP");
                    writer.println("HISTORY,101,,Empty ID,30,170,VIP");
                    writer.println(",,,");
                    writer.println("INSPECTION,101,perhaps,1,FAILED,Chloe");
                }
            }
            if (writer.checkError()) {
                throw new IOException("the writer reported an output error");
            }
        } catch (IOException exception) {
            System.out.println("Could not create corrupt backup: " + exception.getMessage());
            return;
        }
        System.out.println("Created corrupt copy with seven bad lines.");
    }

    private static void compareParks(ThemePark original, ThemePark restored) {
        if (restored == null) {
            System.out.println("Restore returned no park.");
            return;
        }
        boolean matches = original.getParkName().equals(restored.getParkName())
                && original.getAttractionCount() == restored.getAttractionCount()
                && original.getVisitorsServedToday() == restored.getVisitorsServedToday();
        for (Attraction before : original.getAttractions()) {
            Attraction after = restored.findAttractionQuietly(before.getAttractionId());
            boolean attractionMatches = after != null && sameAttraction(before, after);
            matches = matches && attractionMatches;
            System.out.println("  " + before.getAttractionId() + " "
                    + (attractionMatches ? "MATCHES" : "DIFFERS") + ": " + summary(before));
        }
        System.out.println("All saved park state matches? " + matches
                + "; restored tally=" + restored.getVisitorsServedToday());
    }


    //compare rendered state plus snapshots so every saved field is checked
    private static boolean sameAttraction(Attraction before, Attraction after) {
        if (!before.toString().equals(after.toString())
                || !sameVisitors(before.getWaitingLineSnapshot(), after.getWaitingLineSnapshot())
                || !sameVisitors(before.getVisitHistorySnapshot(), after.getVisitHistorySnapshot())) {
            return false;
        }
        if (before instanceof Ride && !((Ride) before).getInspectionStatus()
                .equals(((Ride) after).getInspectionStatus())) {
            return false;
        }
        Staff first = before.getOperator();
        Staff second = after.getOperator();
        if (first == null || second == null) {
            return first == second;
        }
        return first.toString().equals(second.toString());
    }

    private static boolean sameVisitors(List<Visitor> first, List<Visitor> second) {
        if (first.size() != second.size()) {
            return false;
        }
        for (int i = 0; i < first.size(); i++) {
            if (!first.get(i).toString().equals(second.get(i).toString())) {
                return false;
            }
        }
        return true;
    }

    private static String summary(Attraction attraction) {
        Staff operator = attraction.getOperator();
        return attraction.getName() + ", operator="
                + (operator == null ? "none" : operator.getName())
                + ", waiting=" + attraction.getWaitingCount()
                + ", history=" + attraction.getSeatsServed()
                + ", cycles=" + attraction.getCyclesRun();
    }
}





