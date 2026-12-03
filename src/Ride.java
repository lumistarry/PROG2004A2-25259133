/**
 * A ride, such as a roller coaster. Adds a height restriction, and unlike a {@link Show}
 * it implements {@link Inspectable}, because it has machinery staff must check.
 *
 * @author Shuo Lu (25259133)
 */
public class Ride extends Attraction implements Inspectable {

    public static final int DEFAULT_MINIMUM_HEIGHT_CM = 120;

    private static final int LOWEST_ALLOWED_RESTRICTION_CM = 0;
    private static final int HIGHEST_ALLOWED_RESTRICTION_CM = 200;

    private int minimumHeightCm;

    // Composition, not inheritance: a Ride is already an Attraction and Java has no
    // second superclass to spare. The unrelated Toilet class reuses this the same way.
    private final InspectionLog inspectionLog = new InspectionLog();

    /**
     * @param attractionId     unique identifier
     * @param name             display name
     * @param visitorsPerCycle how many visitors board in one dispatch
     * @param minimumHeightCm  the shortest a visitor may be to board
     * @throws IllegalArgumentException if any value is missing or out of range
     */
    public Ride(String attractionId, String name, int visitorsPerCycle, int minimumHeightCm) {
        super(attractionId, name, visitorsPerCycle);
        this.minimumHeightCm = Validate.requireRange(minimumHeightCm,
                LOWEST_ALLOWED_RESTRICTION_CM, HIGHEST_ALLOWED_RESTRICTION_CM, "Minimum height");
    }

    /**
     * Overload using the park's usual restriction of {@value #DEFAULT_MINIMUM_HEIGHT_CM} cm.
     *
     * @param attractionId     unique identifier
     * @param name             display name
     * @param visitorsPerCycle how many visitors board in one dispatch
     * @throws IllegalArgumentException if any value is missing or out of range
     */
    public Ride(String attractionId, String name, int visitorsPerCycle) {
        this(attractionId, name, visitorsPerCycle, DEFAULT_MINIMUM_HEIGHT_CM);
    }

    /**
     * @return the minimum height in centimetres
     */
    public int getMinimumHeightCm() {
        return minimumHeightCm;
    }

    /**
     * @param minimumHeightCm the new minimum height in centimetres
     * @throws IllegalArgumentException if it is out of range
     */
    public void setMinimumHeightCm(int minimumHeightCm) {
        this.minimumHeightCm = Validate.requireRange(minimumHeightCm,
                LOWEST_ALLOWED_RESTRICTION_CM, HIGHEST_ALLOWED_RESTRICTION_CM, "Minimum height");
    }

    /**
     * @return the label {@code "Ride"}
     */
    @Override
    public String getAttractionType() {
        return "Ride";
    }

    /**
     * A ride only dispatches when there is somebody to dispatch, and never while it is
     * out of service.
     *
     * @return {@code null} if it may run, otherwise the reason it may not
     */
    @Override
    protected String findCycleRefusalReason() {
        if (isClosedForInspection()) {
            return "it is closed for inspection";
        }
        if (getWaitingCount() == 0) {
            return "nobody is waiting in the line, so there is no point dispatching";
        }
        return null;
    }

    /**
     * Turns away visitors who are too short. This restricts who may queue, not how many,
     * so the line itself is still unlimited.
     *
     * @param visitor the visitor who wants to join
     * @return {@code null} if they may join, otherwise the reason they may not
     */
    @Override
    protected String findJoinRefusalReason(Visitor visitor) {
        if (visitor.getHeightCm() < minimumHeightCm) {
            return "this ride requires a minimum height of " + minimumHeightCm
                    + " cm and the visitor is " + visitor.getHeightCm() + " cm";
        }
        return null;
    }

    /**
     * @return the height restriction and inspection state as aligned detail lines
     */
    @Override
    protected String describeExtraDetails() {
        return Display.detail("Minimum height", minimumHeightCm + " cm")
                + Display.detail("Open?", isClosedForInspection() ? "no - closed for inspection" : "yes")
                + Display.detail("Inspections", inspectionLog.getInspectionCount()
                        + " (last: " + inspectionLog.getLastOutcome() + ")");
    }

    // =====================================================================
    // Inspectable - the contract shared with toilets and, in future, car
    // parks and first-aid stations
    // =====================================================================

    /**
     * @return the ride's attraction identifier
     */
    @Override
    public String getInspectableId() {
        return getAttractionId();
    }

    /**
     * @return the ride's name
     */
    @Override
    public String getInspectableName() {
        return getName();
    }

    /**
     * Takes the ride out of service, so no cycle can run during the inspection.
     */
    @Override
    public void closeForInspection() {
        inspectionLog.close();
        log("has been closed for inspection and cannot dispatch anyone.");
    }

    /**
     * Puts the ride back into service.
     */
    @Override
    public void reopenAfterInspection() {
        inspectionLog.reopen();
        log("has reopened and can dispatch visitors again.");
    }

    /**
     * @return {@code true} while the ride is closed
     */
    @Override
    public boolean isClosedForInspection() {
        return inspectionLog.isClosed();
    }

    /**
     * @param inspectorName the staff member who carried out the inspection
     * @param passed        {@code true} if the ride passed
     * @param notes         optional remarks
     */
    @Override
    public void recordInspection(String inspectorName, boolean passed, String notes) {
        inspectionLog.record(inspectorName, passed, notes);
        log("recorded inspection #" + inspectionLog.getInspectionCount()
                + ": " + inspectionLog.getLastOutcome() + ".");
    }

    /**
     * @return one line describing the ride's current inspection state
     */
    @Override
    public String getInspectionStatus() {
        return inspectionLog.describeStatus(getAttractionType() + " " + describeInspectable());
    }
}
