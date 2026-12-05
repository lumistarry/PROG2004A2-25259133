//reusable inspection state shared by Ride and Toilet through composition

public class InspectionLog {

    private boolean closed;
    private int inspectionCount;
    private String lastOutcome = "never inspected";
    private String lastInspector = "nobody";

    public synchronized void close() {
        closed = true;
    }

    public synchronized void reopen() {
        closed = false;
    }


    public synchronized boolean isClosed() {
        return closed;
    }

    public synchronized void record(String inspectorName, boolean passed, String notes) {
        lastInspector = Validate.requireText(inspectorName, "Inspector name");
        inspectionCount++;
        lastOutcome = passed ? "PASSED" : "FAILED";
        if (notes != null && !notes.trim().isEmpty()) {
            lastOutcome += " (" + notes.trim() + ")";
        }
    }

    public synchronized int getInspectionCount() {
        return inspectionCount;
    }

    public synchronized String getLastOutcome() {
        return lastOutcome;
    }

    synchronized String getLastInspector() {
        return lastInspector;
    }

    public synchronized String describeStatus(String itemDescription) {
        return itemDescription + " is " + (closed ? "CLOSED" : "OPEN")
                + " | inspections: " + inspectionCount
                + " | last outcome: " + lastOutcome
                + " | last inspected by: " + lastInspector;
    }



    synchronized void restore(boolean closed, int count, String outcome, String inspector) {


        //validate all values first so a malformed record cannot leave partial state
        int validCount = Validate.requireRange(count, 0, Integer.MAX_VALUE, "Inspection count");
        String validOutcome = Validate.requireText(outcome, "Last inspection outcome");
        String validInspector = Validate.requireText(inspector, "Last inspector");
        this.closed = closed;
        inspectionCount = validCount;
        lastOutcome = validOutcome;
        lastInspector = validInspector;
    }
}


