import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Shared base class for everything visitors queue for and take part in.
 *
 * <p>Every attraction has an identifier, a name, a waiting line, a record of who it has
 * served, an operator, a batch size and a cycle count. All of that state and machinery is
 * written once here and inherited by every kind of attraction.</p>
 *
 * <p>The one thing rides and shows do differently is the rule for whether a cycle may
 * run. That difference is isolated in {@link #findCycleRefusalReason()}, while
 * {@link #runCycle()} is {@code final} and implements the shared procedure: each subclass
 * supplies only its own rule and cannot break the machinery.</p>
 *
 * <p>Abstract so that nobody can create a "generic attraction": a thing in the park is
 * always a ride or a show.</p>
 *
 * @author Shuo Lu (25259133)
 */
public abstract class Attraction {

    private static final int MAX_VISITORS_PER_CYCLE = 500;

    // final because the park registers and looks attractions up by this ID; changing it
    // would break the map key the park stores the attraction under.
    private final String attractionId;

    private String name;
    private int visitorsPerCycle;
    private Staff operator;
    private int cyclesRun;

    // Visitors are served strictly in arrival order with no cap on numbers, so a FIFO
    // Queue fits best. LinkedList grows as needed and tail-add/head-remove always cost
    // the same; a Stack would serve the newest arrival first, and an ArrayList would have
    // to shuffle every remaining element each time the front visitor is served.
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    // A List here because the history simply grows, keeps service order, and may hold the
    // same visitor more than once - somebody who rides twice takes two seats. Counting
    // DISTINCT visitors is the opposite job, which is why the park uses a Set for that.
    private final List<Visitor> visitHistory = new ArrayList<>();

    // The park this attraction belongs to, or null while standalone. Used to keep the
    // single park-wide tally of served visitors up to date as cycles run.
    private ThemePark park;

    /**
     * @param attractionId     unique identifier for this attraction
     * @param name             display name
     * @param visitorsPerCycle how many visitors are taken from the line in one cycle
     * @throws IllegalArgumentException if the identifier or name is empty, or the batch
     *                                  size is not sensible
     */
    protected Attraction(String attractionId, String name, int visitorsPerCycle) {
        this.attractionId = Validate.requireText(attractionId, "Attraction ID");
        this.name = Validate.requireText(name, "Attraction name");
        this.visitorsPerCycle =
                Validate.requireRange(visitorsPerCycle, 1, MAX_VISITORS_PER_CYCLE, "Visitors per cycle");
    }

    // =====================================================================
    // PART 2 - identity, the operator, and the rules each kind supplies
    // =====================================================================

    /**
     * @return the unique identifier the park looks this attraction up by
     */
    public String getAttractionId() {
        return attractionId;
    }

    /**
     * @return the display name
     */
    public String getName() {
        return name;
    }

    /**
     * @param name the new name
     * @throws IllegalArgumentException if it is empty
     */
    public void setName(String name) {
        this.name = Validate.requireText(name, "Attraction name");
    }

    /**
     * The batch size belongs to the individual attraction, not the kind: two roller
     * coasters in one park routinely have different train sizes.
     *
     * @return how many visitors are served per cycle
     */
    public int getVisitorsPerCycle() {
        return visitorsPerCycle;
    }

    /**
     * @param visitorsPerCycle the new batch size
     * @throws IllegalArgumentException if it is not sensible
     */
    public void setVisitorsPerCycle(int visitorsPerCycle) {
        this.visitorsPerCycle =
                Validate.requireRange(visitorsPerCycle, 1, MAX_VISITORS_PER_CYCLE, "Visitors per cycle");
    }

    /**
     * @return the number of completed cycles
     */
    public synchronized int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * @return the operator, or {@code null} if nobody is assigned
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * @return {@code true} if an operator is assigned
     */
    public boolean hasOperator() {
        return operator != null;
    }

    /**
     * The link is a single reference that can be set and cleared, because an attraction
     * has at most one operator and cannot serve a cycle without one.
     *
     * @param operator the staff member to assign
     * @return {@code true} if assigned, {@code false} if null was supplied
     */
    public boolean assignOperator(Staff operator) {
        if (operator == null) {
            log("cannot be given an operator that does not exist.");
            return false;
        }
        this.operator = operator;
        log("is now operated by " + operator.getName() + " (" + operator.getJobTitle() + ").");
        return true;
    }

    /**
     * @return {@code true} if an operator was removed, {@code false} if there was none
     */
    public boolean removeOperator() {
        if (operator == null) {
            log("has no operator to remove.");
            return false;
        }
        log(operator.getName() + " has finished their shift and is no longer the operator.");
        operator = null;
        return true;
    }

    /**
     * @return for example {@code "Ride"} or {@code "Show"}
     */
    public abstract String getAttractionType();

    /**
     * The one place rides and shows behave differently, so the one thing each subclass
     * must supply. runCycle() calls it after the shared operator check has passed.
     *
     * @return {@code null} if the cycle may go ahead, otherwise the reason it may not
     */
    protected abstract String findCycleRefusalReason();

    /**
     * @return the kind-specific detail lines used by toString()
     */
    protected abstract String describeExtraDetails();

    /**
     * Anybody may join by default; a subclass can override this to add its own rule.
     *
     * @param visitor the visitor who wants to join; never null
     * @return {@code null} if they may join, otherwise the reason they may not
     */
    protected String findJoinRefusalReason(Visitor visitor) {
        return null;
    }

    // =====================================================================
    // PART 3 - the waiting line
    // =====================================================================

    /**
     * @param visitor the visitor joining the line
     * @return {@code true} if they joined, {@code false} if null or turned away
     */
    public synchronized boolean addToWaitingLine(Visitor visitor) {
        if (visitor == null) {
            log("cannot add a visitor that does not exist to the line.");
            return false;
        }
        String refusal = findJoinRefusalReason(visitor);
        if (refusal != null) {
            log("turned " + visitor.getSummary() + " away: " + refusal + ".");
            return false;
        }
        waitingLine.add(visitor);
        log(visitor.getSummary() + " joined the line at position " + waitingLine.size() + ".");
        return true;
    }

    /**
     * Adds a whole group at once: one summary line instead of one line per person, which
     * keeps the console readable when a coach party arrives.
     *
     * @param visitors the visitors joining, in arrival order
     * @return how many of them actually joined
     */
    public synchronized int addAllToWaitingLine(List<Visitor> visitors) {
        if (visitors == null || visitors.isEmpty()) {
            log("had no new visitors to add to the line.");
            return 0;
        }
        int joined = 0;
        for (Visitor visitor : visitors) {
            if (visitor == null) {
                // Logged without dereferencing, as the single-visitor method does.
                log("skipped an arriving visitor that does not exist.");
                continue;
            }
            String refusal = findJoinRefusalReason(visitor);
            if (refusal == null) {
                waitingLine.add(visitor);
                joined++;
            } else {
                log("turned " + visitor.getSummary() + " away: " + refusal + ".");
            }
        }
        log(joined + " of " + visitors.size() + " arriving visitor(s) joined the line; "
                + waitingLine.size() + " visitor(s) now waiting.");
        return joined;
    }

    /**
     * @return the visitor at the front of the line, or {@code null} if it was empty
     */
    public synchronized Visitor removeNextFromWaitingLine() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            log("cannot serve the next visitor: the line is empty.");
            return null;
        }
        log(next.getSummary() + " left the front of the line; " + waitingLine.size()
                + " visitor(s) still waiting.");
        return next;
    }

    /**
     * Prints every waiting visitor in the order they joined.
     */
    public synchronized void displayWaitingLine() {
        log("waiting line (" + waitingLine.size() + " visitor(s), first to be served first):");
        if (waitingLine.isEmpty()) {
            System.out.println("      (the line is empty)");
            return;
        }
        int position = 1;
        // An Iterator is the idiomatic way to walk a collection one element at a time.
        Iterator<Visitor> iterator = waitingLine.iterator();
        while (iterator.hasNext()) {
            System.out.println("      " + position + ". " + iterator.next().getSummary());
            position++;
        }
    }

    /**
     * @return the length of the waiting line
     */
    public synchronized int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * Returns a copy rather than the live queue, so callers can read the line without
     * being able to tamper with it.
     *
     * @return a new list holding the waiting visitors
     */
    public synchronized List<Visitor> getWaitingLineSnapshot() {
        return new ArrayList<>(waitingLine);
    }

    // =====================================================================
    // PART 4 - the visit history
    // =====================================================================

    /**
     * @param visitor the visitor who was served
     * @return {@code true} if the visit was recorded, {@code false} if null was supplied
     */
    public synchronized boolean recordVisit(Visitor visitor) {
        if (visitor == null) {
            log("cannot record a visit for a visitor that does not exist.");
            return false;
        }
        boolean returning = visitHistory.contains(visitor);
        visitHistory.add(visitor);
        log("recorded " + visitor.getSummary() + " in its visit history"
                + (returning ? " (a returning visitor)" : " (a first visit)")
                + "; " + visitHistory.size() + " seat(s) served in total.");
        return true;
    }

    /**
     * @param visitor the visitor to look for
     * @return {@code true} if they appear in the history
     */
    public synchronized boolean hasServed(Visitor visitor) {
        if (visitor == null) {
            return false;
        }
        boolean found = visitHistory.contains(visitor);
        log("checked its history for " + visitor.getSummary() + " -> "
                + (found ? "found" : "not found") + ".");
        return found;
    }

    /**
     * A visitor who came back counts twice, because they took up a second seat.
     *
     * @return the number of recorded visits
     */
    public synchronized int getSeatsServed() {
        return visitHistory.size();
    }

    /**
     * Prints the history in the order visitors were served.
     */
    public synchronized void displayVisitHistory() {
        log("visit history in the order visitors were served (" + visitHistory.size() + " seat(s)):");
        if (visitHistory.isEmpty()) {
            System.out.println("      (nobody has been served yet)");
            return;
        }
        int position = 1;
        Iterator<Visitor> iterator = visitHistory.iterator();
        while (iterator.hasNext()) {
            System.out.println("      " + position + ". " + iterator.next().getSummary());
            position++;
        }
    }

    /**
     * Prints the history ordered by age, youngest first.
     */
    public synchronized void displayVisitHistoryByAge() {
        // Sort a copy so the record of the service order stays intact. No comparator is
        // needed: age is Visitor's natural order.
        List<Visitor> sorted = new ArrayList<>(visitHistory);
        Collections.sort(sorted);
        printOrderedHistory("age (youngest first)", sorted);
    }

    /**
     * Prints the history ordered by name and then by age. This ordering is independent of
     * age, so it comes from a Comparator rather than Comparable.
     */
    public synchronized void displayVisitHistoryByNameThenAge() {
        List<Visitor> sorted = new ArrayList<>(visitHistory);
        VisitorNameAgeComparator comparator = new VisitorNameAgeComparator();
        Collections.sort(sorted, comparator);
        printOrderedHistory(comparator.toString(), sorted);
    }

    /**
     * @return a new list holding the served visitors, in service order
     */
    public synchronized List<Visitor> getVisitHistorySnapshot() {
        return new ArrayList<>(visitHistory);
    }

    // =====================================================================
    // PART 5 - operating the attraction
    // =====================================================================

    /**
     * Runs a single cycle: refuse if there is no operator, refuse with the reason the
     * subclass gives, otherwise move up to {@link #getVisitorsPerCycle()} visitors from
     * the front of the line into the history and count the cycle.
     *
     * <p>Identical for every kind, so it is written once here and declared {@code final}.</p>
     *
     * @return how many visitors were served; zero if it refused to run or a show ran to
     *         an empty house
     */
    public final synchronized int runCycle() {
        if (!hasOperator()) {
            log("refuses to run a cycle: no operator is assigned.");
            return 0;
        }
        String refusal = findCycleRefusalReason();
        if (refusal != null) {
            log("refuses to run a cycle: " + refusal + ".");
            return 0;
        }

        int served = 0;
        while (served < visitorsPerCycle && !waitingLine.isEmpty()) {
            Visitor visitor = waitingLine.poll();
            visitHistory.add(visitor);
            served++;
            log("took " + visitor.getSummary() + " from the line.");
        }

        cyclesRun++;
        if (park != null) {
            park.addVisitorsServed(served);
        }
        log("cycle #" + cyclesRun + " complete (" + getAttractionType().toLowerCase()
                + " run by " + operator.getName() + "): " + served + " visitor(s) served, "
                + waitingLine.size() + " still waiting.");
        return served;
    }

    // =====================================================================
    // Wiring and restoring
    // =====================================================================

    // The methods below are package-private on purpose: creating the link to a park and
    // refilling a queue or history belong to ThemePark and ParkFileStore, not to outside
    // code. Restoring also skips the join rules and the per-visitor logging, because
    // these visitors were already in the line when the park was saved.

    void attachTo(ThemePark park) {
        this.park = park;
    }

    ThemePark getPark() {
        return park;
    }

    void restoreWaitingVisitor(Visitor visitor) {
        if (visitor != null) {
            waitingLine.add(visitor);
        }
    }

    void restoreServedVisitor(Visitor visitor) {
        if (visitor != null) {
            visitHistory.add(visitor);
        }
    }

    void restoreCyclesRun(int cyclesRun) {
        if (cyclesRun < 0) {
            throw new IllegalArgumentException("Cycles run must not be negative.");
        }
        this.cyclesRun = cyclesRun;
    }

    // =====================================================================
    // Shared helpers
    // =====================================================================

    /**
     * Prints one prefixed line. The console is the only window into this system, so every
     * method that changes something reports what it did. The name is included so the
     * output can still be followed when several attractions run at once.
     *
     * @param message what happened
     */
    protected void log(String message) {
        System.out.println("    [" + name + "] " + message);
    }

    private void printOrderedHistory(String orderDescription, List<Visitor> ordered) {
        log("visit history ordered by " + orderDescription + " (" + ordered.size() + " seat(s)):");
        if (ordered.isEmpty()) {
            System.out.println("      (nobody has been served yet)");
            return;
        }
        for (int i = 0; i < ordered.size(); i++) {
            Visitor visitor = ordered.get(i);
            System.out.println("      " + (i + 1) + ". " + visitor.getSummary()
                    + ", ticket: " + visitor.getTicketType());
        }
    }

    /**
     * @return every shared detail, followed by the kind-specific details
     */
    @Override
    public String toString() {
        return getAttractionType() + ": " + name + " (ID: " + attractionId + ")"
                + Display.detail("Operator", hasOperator()
                        ? operator.getName() + " (ID " + operator.getId() + ")" : "none assigned")
                + Display.detail("Per cycle", visitorsPerCycle + " visitor(s)")
                + Display.detail("Waiting now", getWaitingCount() + " visitor(s)")
                + Display.detail("Seats served", getSeatsServed() + " seat(s)")
                + Display.detail("Cycles run", String.valueOf(getCyclesRun()))
                + describeExtraDetails();
    }
}
