import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

//manages attractions, park-wide reports and the shared concurrent tally
public class ThemePark {

    private final String parkName;

    private final Map<String, Attraction> attractions = new LinkedHashMap<>();          //direct ID lookup plus stable order
    private int visitorsServedToday;

    public ThemePark(String parkName) {
        this.parkName = Validate.requireText(parkName, "Park name");
    }

    public String getParkName() {
        return parkName;
    }

    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("  Cannot register a null attraction.");
            return false;
        }
        String id = attraction.getAttractionId();
        if (attractions.containsKey(id)) {
            System.out.println("  Duplicate attraction ID " + id + " refused.");
            return false;
        }
        attractions.put(id, attraction);
        attraction.attachTo(this);
        System.out.println("  Registered " + attraction.getAttractionType() + " "
                + attraction.getName() + " under ID " + id + ".");
        return true;
    }

    public Attraction findAttraction(String attractionId) {                    //direct map lookup
        if (attractionId == null || attractionId.trim().isEmpty()) {
            System.out.println("  Lookup failed: no ID supplied.");
            return null;
        }
        Attraction found = attractions.get(attractionId.trim());
        System.out.println("  Lookup " + attractionId + " -> "
                + (found == null ? "not found" : found.getName()));
        return found;
    }

    public int getAttractionCount() {
        return attractions.size();
    }

    public List<Attraction> getAttractions() {
        return new ArrayList<>(attractions.values());
    }

    public int getTotalSeatsServed() {               //repeat visits count as additional seats
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            total += attraction.getSeatsServed();
        }
        return total;
    }

    public void displaySeatsServedPerAttraction() {
        System.out.println("  Seats served per attraction:");
        for (Map.Entry<String, Attraction> entry : attractions.entrySet()) {
            Attraction attraction = entry.getValue();
            System.out.println("      " + entry.getKey() + " " + attraction.getName()
                    + ": " + attraction.getSeatsServed() + " seat(s), "
                    + attraction.getCyclesRun() + " cycle(s), "
                    + attraction.getWaitingCount() + " waiting.");
        }
        System.out.println("      Total seats: " + getTotalSeatsServed());
    }



    //HashSet relies on Visitor.equals/hashCode to keep each person once
    private Set<Visitor> collectDistinctVisitors() {
        Set<Visitor> distinctVisitors = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinctVisitors.addAll(attraction.getVisitHistorySnapshot());
        }
        return distinctVisitors;
    }

    public int countDistinctVisitors() {
        return collectDistinctVisitors().size();
    }



    public void displayDistinctVisitors() {
        List<Visitor> ordered = new ArrayList<>(collectDistinctVisitors());
        Collections.sort(ordered);
        System.out.println("  Distinct visitors: " + ordered.size()
                + " across " + getTotalSeatsServed() + " seat(s).");
        for (Visitor visitor : ordered) {
            System.out.println("      " + visitor.getSummary());
        }
    }

    public synchronized void addVisitorsServed(int count) {          //protect the shared read-modify-write
        if (count > 0) {
            visitorsServedToday += count;
        }
    }

    public synchronized int getVisitorsServedToday() {
        return visitorsServedToday;
    }




    public synchronized void resetVisitorsServedToday() {
        visitorsServedToday = 0;
        System.out.println("  Park-wide tally reset to zero.");
    }

    void restoreAttraction(Attraction attraction) {
        String id = attraction.getAttractionId();
        if (attractions.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate attraction ID " + id + " in backup.");
        }
        attractions.put(id, attraction);
        attraction.attachTo(this);
    }

    void restoreVisitorsServedToday(int count) {
        visitorsServedToday = Validate.requireRange(count, 0, Integer.MAX_VALUE, "Park total");
    }

    Attraction findAttractionQuietly(String attractionId) {
        return attractions.get(attractionId);
    }



    @Override
    public String toString() {
        return parkName + ": " + attractions.size() + " attraction(s), "
                + countDistinctVisitors() + " distinct visitor(s), park tally "
                + getVisitorsServedToday();
    }
}



