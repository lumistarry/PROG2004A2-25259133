import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;


//shared attraction machinery; subclasses supply type, details and cycle rule
//abstract so a generic attraction cannot be instantiated
public abstract class Attraction {

    private final String attractionId;
    private final String name;
    private final int visitorsPerCycle;
    private Staff operator;
    private int cyclesRun;

    private final Queue<Visitor> waitingLine = new LinkedList<>();       //unbounded FIFO with efficient head removal
    private final List<Visitor> visitHistory = new ArrayList<>();     //service order with duplicates allowed
    private ThemePark park;

    protected Attraction(String attractionId, String name, int visitorsPerCycle) {
        this.attractionId = Validate.requireText(attractionId, "Attraction ID");
        this.name = Validate.requireText(name, "Attraction name");
        this.visitorsPerCycle = Validate.requireRange(visitorsPerCycle, 1, 500, "Visitors per cycle");
    }


    public String getAttractionId() {
        return attractionId;
    }

    public String getName() {
        return name;
    }

    public int getVisitorsPerCycle() {
        return visitorsPerCycle;
    }

    public synchronized int getCyclesRun() {
        return cyclesRun;
    }

    public synchronized Staff getOperator() {
        return operator;
    }

    public synchronized boolean hasOperator() {
        return operator != null;
    }


    public synchronized boolean assignOperator(Staff operator) {
        if (operator == null) {
            log("cannot assign a null operator.");
            return false;
        }
        this.operator = operator;
        log("operator is now " + operator.getName() + " (" + operator.getJobTitle() + ").");
        return true;
    }



    public synchronized boolean removeOperator() {
        if (operator == null) {
            log("has no operator to remove.");
            return false;
        }
        log(operator.getName() + " removed as operator.");
        operator = null;
        return true;
    }



    public abstract String getAttractionType();

    //null means this kind may run; otherwise return a readable refusal reason
    protected abstract String findCycleRefusalReason();


    protected abstract String describeExtraDetails();

    //subclasses may restrict who joins, but never the queue size
    protected String findJoinRefusalReason(Visitor visitor) {
        return null;
    }



    public synchronized boolean addToWaitingLine(Visitor visitor) {
        if (visitor == null) {
            log("cannot add a null visitor.");
            return false;
        }
        String refusal = findJoinRefusalReason(visitor);
        if (refusal != null) {
            log("turned away " + visitor.getSummary() + ": " + refusal + ".");
            return false;
        }
        waitingLine.add(visitor);
        log(visitor.getSummary() + " joined at position " + waitingLine.size() + ".");
        return true;
    }



    //reuse the single-visitor operation so all entry points enforce identical rules
    public synchronized int addAllToWaitingLine(List<Visitor> visitors) {
        if (visitors == null) {
            return 0;
        }
        int joined = 0;
        for (Visitor visitor : visitors) {
            if (addToWaitingLine(visitor)) {
                joined++;
            }
        }
        return joined;
    }



    public synchronized Visitor removeNextFromWaitingLine() {
        Visitor next = waitingLine.poll();
        log(next == null ? "line is empty; nobody can be removed."
                : next.getSummary() + " left the front; " + waitingLine.size() + " waiting.");
        return next;
    }

    public synchronized void displayWaitingLine() {
        log("waiting line (" + waitingLine.size() + "):");
        printVisitors(waitingLine);
    }


    public synchronized int getWaitingCount() {
        return waitingLine.size();
    }

    public synchronized List<Visitor> getWaitingLineSnapshot() { //snapshot protects the live queue
        return new ArrayList<>(waitingLine);
    }

    public synchronized boolean recordVisit(Visitor visitor) {
        if (visitor == null) {
            log("cannot record a null visitor.");
            return false;
        }
        boolean returning = visitHistory.contains(visitor);
        visitHistory.add(visitor);
        log("recorded " + visitor.getSummary()
                + (returning ? " (returning)" : "") + "; history size " + visitHistory.size() + ".");
        return true;
    }



    public synchronized boolean hasServed(Visitor visitor) {
        if (visitor == null) {
            return false;
        }
        boolean found = visitHistory.contains(visitor);
        log("history contains " + visitor.getSummary() + "? " + found);
        return found;
    }


    public synchronized int getSeatsServed() {
        return visitHistory.size();
    }

    public synchronized void displayVisitHistory() {
        log("visit history in service order (" + visitHistory.size() + "):");
        printVisitors(visitHistory);
    }


    public synchronized void displayVisitHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(visitHistory);
        Collections.sort(sorted);
        printOrderedHistory("age", sorted);
    }

    public synchronized void displayVisitHistoryByNameThenHeight() {
        List<Visitor> sorted = new ArrayList<>(visitHistory);
        VisitorNameHeightComparator comparator = new VisitorNameHeightComparator();
        Collections.sort(sorted, comparator);
        printOrderedHistory(comparator.toString(), sorted);
    }


    public synchronized List<Visitor> getVisitHistorySnapshot() {
        return new ArrayList<>(visitHistory);
    }



    //shared final cycle procedure; reentrant public methods keep one synchronized batch
    public final synchronized int runCycle() {
        if (!hasOperator()) {
            log("refused: no operator.");
            return 0;
        }
        String refusal = findCycleRefusalReason();
        if (refusal != null) {
            log("refused: " + refusal + ".");
            return 0;
        }
        int served = 0;
        while (served < visitorsPerCycle && !waitingLine.isEmpty()) {
            Visitor visitor = removeNextFromWaitingLine();
            recordVisit(visitor);
            served++;
        }
        cyclesRun++;
        if (park != null) {
            park.addVisitorsServed(served);
        }
        log("cycle #" + cyclesRun + " complete: " + served + " served, "
                + waitingLine.size() + " waiting.");
        return served;
    }


    void attachTo(ThemePark park) {
        this.park = park;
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
        this.cyclesRun = Validate.requireRange(cyclesRun, 0, Integer.MAX_VALUE, "Cycles run");
    }

    protected void log(String message) {
        System.out.println("    [" + name + "] " + message);
    }


    private void printVisitors(Iterable<Visitor> visitors) {       //shared by queue and both history views
        Iterator<Visitor> iterator = visitors.iterator();
        int position = 1;
        while (iterator.hasNext()) {
            System.out.println("      " + position++ + ". " + iterator.next().getSummary());
        }
        if (position == 1) {
            System.out.println("      (none)");
        }
    }


    private void printOrderedHistory(String order, List<Visitor> visitors) {
        log("visit history ordered by " + order + ":");
        printVisitors(visitors);
    }

    @Override
    public String toString() {
        return getAttractionType() + ": " + name + " (ID: " + attractionId + ")"
                + Display.detail("Operator", hasOperator()
                        ? operator.getName() + " (ID " + operator.getId() + ")" : "none")
                + Display.detail("Per cycle", visitorsPerCycle + " visitor(s)")
                + Display.detail("Waiting", getWaitingCount() + " visitor(s)")
                + Display.detail("Seats served", getSeatsServed() + " seat(s)")
                + Display.detail("Cycles", String.valueOf(getCyclesRun()))
                + describeExtraDetails();
    }
}



