//an inspectable attraction with a minimum-height rule
public class Ride extends Attraction implements Inspectable {




    public static final int DEFAULT_MINIMUM_HEIGHT_CM = 120;
    private final int minimumHeightCm;
    private final InspectionLog inspectionLog = new InspectionLog();           //reused by Toilet too

    public Ride(String attractionId, String name, int visitorsPerCycle, int minimumHeightCm) {
        super(attractionId, name, visitorsPerCycle);
        this.minimumHeightCm =
                Validate.requireRange(minimumHeightCm, 0, 200, "Minimum height");
    }



    public Ride(String attractionId, String name, int visitorsPerCycle) {
        this(attractionId, name, visitorsPerCycle, DEFAULT_MINIMUM_HEIGHT_CM);
    }

    public int getMinimumHeightCm() {
        return minimumHeightCm;
    }

    @Override
    public String getAttractionType() {
        return "Ride";
    }

    @Override
    protected String findCycleRefusalReason() {
        if (isClosedForInspection()) {
            return "it is closed for inspection";
        }
        return getWaitingCount() == 0 ? "nobody is waiting" : null;
    }



    @Override
    protected String findJoinRefusalReason(Visitor visitor) {
        return visitor.getHeightCm() < minimumHeightCm
                ? "minimum height is " + minimumHeightCm + " cm" : null;
    }

    @Override
    protected String describeExtraDetails() {
        return Display.detail("Minimum height", minimumHeightCm + " cm")
                + Display.detail("Open?", isClosedForInspection() ? "no" : "yes")
                + Display.detail("Inspections", inspectionLog.getInspectionCount()
                        + " (last: " + inspectionLog.getLastOutcome() + ")");
    }



    @Override
    public String getInspectableId() {
        return getAttractionId();
    }

    @Override
    public String getInspectableName() {
        return getName();
    }

    @Override
    public synchronized void closeForInspection() {
        inspectionLog.close();
        log("closed for inspection.");
    }

    @Override
    public synchronized void reopenAfterInspection() {
        inspectionLog.reopen();
        log("reopened after inspection.");
    }



    @Override
    public synchronized boolean isClosedForInspection() {
        return inspectionLog.isClosed();
    }

    @Override
    public synchronized void recordInspection(String inspectorName, boolean passed, String notes) {
        inspectionLog.record(inspectorName, passed, notes);
        log("recorded inspection #" + inspectionLog.getInspectionCount()
                + ": " + inspectionLog.getLastOutcome() + ".");
    }



    @Override
    public synchronized String getInspectionStatus() {
        return inspectionLog.describeStatus(getAttractionType() + " " + describeInspectable());
    }

    synchronized InspectionLog getInspectionLog() {
        return inspectionLog;
    }

    synchronized void restoreInspection(boolean closed, int count, String outcome, String inspector) {
        inspectionLog.restore(closed, count, outcome, inspector);
    }
}




