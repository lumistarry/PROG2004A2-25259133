/**
 * Inspection state of one inspectable item.
 *
 * <p>A {@link Ride} and a {@link Toilet} need identical bookkeeping but sit in unrelated
 * hierarchies, so neither can inherit it. Each owns an {@code InspectionLog} and forwards
 * its {@link Inspectable} methods here, which is why the bookkeeping is written once.</p>
 *
 * @author Shuo Lu (25259133)
 */
public class InspectionLog {

    private static final String NOT_YET_INSPECTED = "never inspected";

    private boolean closed;
    private int inspectionCount;
    private String lastOutcome = NOT_YET_INSPECTED;
    private String lastInspector = "nobody";

    /**
     * Marks the item as closed.
     */
    public void close() {
        closed = true;
    }

    /**
     * Marks the item as open again.
     */
    public void reopen() {
        closed = false;
    }

    /**
     * @return {@code true} while the item is out of service
     */
    public boolean isClosed() {
        return closed;
    }

    /**
     * @param inspectorName the staff member who carried out the inspection
     * @param passed        {@code true} if the item passed
     * @param notes         optional remarks, ignored when null or empty
     * @throws IllegalArgumentException if no inspector name is supplied
     */
    public void record(String inspectorName, boolean passed, String notes) {
        lastInspector = Validate.requireText(inspectorName, "Inspector name");
        inspectionCount++;
        String outcome = passed ? "PASSED" : "FAILED";
        if (notes != null && !notes.trim().isEmpty()) {
            outcome = outcome + " (" + notes.trim() + ")";
        }
        lastOutcome = outcome;
    }

    /**
     * @return how many inspections have been recorded
     */
    public int getInspectionCount() {
        return inspectionCount;
    }

    /**
     * @return the outcome of the most recent inspection, or {@code "never inspected"}
     */
    public String getLastOutcome() {
        return lastOutcome;
    }

    /**
     * @return the name of the most recent inspector, or {@code "nobody"}
     */
    public String getLastInspector() {
        return lastInspector;
    }

    /**
     * @param itemDescription how the owning item wishes to describe itself
     * @return one readable status line
     */
    public String describeStatus(String itemDescription) {
        return itemDescription + " is " + (closed ? "CLOSED" : "OPEN")
                + " | inspections: " + inspectionCount
                + " | last outcome: " + lastOutcome
                + " | last inspected by: " + lastInspector;
    }
}
