import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Manages the whole collection of attractions, and holds the single park-wide tally of
 * visitors served that the concurrent run in Part 8 updates.
 *
 * @author Shuo Lu (25259133)
 */
public class ThemePark {

    private final String parkName;

    // Keyed by identifier so an attraction is found in one step, not by searching every
    // one. LinkedHashMap rather than HashMap because it also returns them in registration
    // order, which keeps the reports and the backup file stable.
    private final Map<String, Attraction> attractions = new LinkedHashMap<>();

    // Only ever read or changed through synchronized methods, so simultaneous updates
    // from several attraction threads cannot lose a count.
    private int visitorsServedToday;

    /**
     * @param parkName the display name of the park
     * @throws IllegalArgumentException if it is empty
     */
    public ThemePark(String parkName) {
        this.parkName = Validate.requireText(parkName, "Park name");
    }

    /**
     * @return the park name
     */
    public String getParkName() {
        return parkName;
    }

    /**
     * Registers an attraction under its own identifier. A duplicate identifier is
     * rejected, so a lookup can never be ambiguous.
     *
     * @param attraction the attraction to register
     * @return {@code true} if registered, {@code false} if null or the ID is taken
     */
    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("  " + parkName + " cannot register an attraction that does not exist.");
            return false;
        }
        String id = attraction.getAttractionId();
        if (attractions.containsKey(id)) {
            System.out.println("  " + parkName + " already has an attraction with ID " + id
                    + " (" + attractions.get(id).getName() + "); registration refused.");
            return false;
        }
        attractions.put(id, attraction);
        attraction.attachTo(this);
        System.out.println("  Registered " + attraction.getAttractionType() + " \""
                + attraction.getName() + "\" under ID " + id + " ("
                + attractions.size() + " attraction(s) in " + parkName + ").");
        return true;
    }

    /**
     * Finds an attraction from its identifier in a single map lookup.
     *
     * @param attractionId the identifier to look up
     * @return the attraction, or {@code null} if there is none
     */
    public Attraction findAttraction(String attractionId) {
        if (attractionId == null || attractionId.trim().isEmpty()) {
            System.out.println("  Lookup failed: no attraction ID was supplied.");
            return null;
        }
        String id = attractionId.trim();
        Attraction found = attractions.get(id);
        if (found == null) {
            System.out.println("  Lookup of ID " + id + " -> no attraction with that ID is registered.");
        } else {
            System.out.println("  Lookup of ID " + id + " -> found "
                    + found.getAttractionType() + " \"" + found.getName() + "\".");
        }
        return found;
    }

    /**
     * @return the number of registered attractions
     */
    public int getAttractionCount() {
        return attractions.size();
    }

    /**
     * Returns a new list rather than the map's own values, so callers cannot add or
     * remove attractions behind the park's back.
     *
     * @return the attractions, in registration order
     */
    public List<Attraction> getAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /**
     * Prints how many seats each attraction has served, counting a repeat visit twice
     * because it took up a second seat.
     */
    public void displaySeatsServedPerAttraction() {
        System.out.println("  Seats served per attraction in " + parkName + ":");
        if (attractions.isEmpty()) {
            System.out.println("      (no attractions are registered)");
            return;
        }
        int total = 0;
        for (Map.Entry<String, Attraction> entry : attractions.entrySet()) {
            Attraction attraction = entry.getValue();
            System.out.println("      ID " + entry.getKey() + " - " + attraction.getName()
                    + " (" + attraction.getAttractionType() + "): "
                    + attraction.getSeatsServed() + " seat(s) served over "
                    + attraction.getCyclesRun() + " cycle(s), "
                    + attraction.getWaitingCount() + " still waiting.");
            total += attraction.getSeatsServed();
        }
        System.out.println("      Total seats served across the park: " + total + ".");
    }

    /**
     * Pours every attraction's history into one {@link HashSet}, which drops anybody
     * already in it, so each person is held once however many attractions they visited.
     * This works only because {@link Visitor} overrides equals and hashCode.
     *
     * @return the distinct visitors served across the whole park
     */
    public Set<Visitor> collectDistinctVisitors() {
        Set<Visitor> distinctVisitors = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinctVisitors.addAll(attraction.getVisitHistorySnapshot());
        }
        return distinctVisitors;
    }

    /**
     * @return how many different people the park has admitted today
     */
    public int countDistinctVisitors() {
        return collectDistinctVisitors().size();
    }

    /**
     * Prints the number of distinct visitors and lists them ordered by age.
     */
    public void displayDistinctVisitors() {
        Set<Visitor> distinctVisitors = collectDistinctVisitors();
        int seats = 0;
        for (Attraction attraction : attractions.values()) {
            seats += attraction.getSeatsServed();
        }
        System.out.println("  " + parkName + " has served " + seats
                + " seat(s) in total, which were taken by " + distinctVisitors.size()
                + " distinct visitor(s):");
        if (distinctVisitors.isEmpty()) {
            System.out.println("      (nobody has been served yet)");
            return;
        }
        // A set has no order of its own, so copy into a list and sort by age.
        List<Visitor> ordered = new ArrayList<>(distinctVisitors);
        Collections.sort(ordered);
        for (int i = 0; i < ordered.size(); i++) {
            System.out.println("      " + (i + 1) + ". " + ordered.get(i).getSummary());
        }
    }

    // =====================================================================
    // PART 8 - the single park-wide tally, shared by every attraction thread
    // =====================================================================

    /**
     * Adds one cycle's visitors to the park-wide total. Synchronized because {@code +=}
     * is really a read, an add and a write: without it two threads could read the same
     * old value and one update would be lost.
     *
     * @param count how many visitors were served; zero or negative is ignored
     */
    public synchronized void addVisitorsServed(int count) {
        if (count > 0) {
            visitorsServedToday += count;
        }
    }

    /**
     * Also synchronized, so the caller never sees a half-updated value.
     *
     * @return the park-wide total
     */
    public synchronized int getVisitorsServedToday() {
        return visitorsServedToday;
    }

    /**
     * Resets the park-wide total, for example at the start of a new trading day.
     */
    public synchronized void resetVisitorsServedToday() {
        visitorsServedToday = 0;
    }

    // =====================================================================
    // Restoring a saved park
    // =====================================================================

    // Both methods below are package-private: restoring is internal to this class and
    // ParkFileStore. They do the same work as their public counterparts but stay silent,
    // so a restore does not reprint a message for every attraction it rebuilds.

    void restoreAttraction(Attraction attraction) {
        String id = attraction.getAttractionId();
        if (attractions.containsKey(id)) {
            throw new IllegalArgumentException("attraction ID " + id + " appears more than once");
        }
        attractions.put(id, attraction);
        attraction.attachTo(this);
    }

    Attraction findAttractionQuietly(String attractionId) {
        return attractions.get(attractionId);
    }

    /**
     * @return the park name followed by its headline figures
     */
    @Override
    public String toString() {
        return parkName + ": " + attractions.size() + " attraction(s), "
                + countDistinctVisitors() + " distinct visitor(s) served, "
                + getVisitorsServedToday() + " visitor(s) counted in the park-wide tally";
    }
}
