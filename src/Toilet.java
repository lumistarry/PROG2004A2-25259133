/**
 * A toilet block - a facility, not an attraction. It shares no superclass with
 * {@link Ride}, but staff must inspect both, so both implement {@link Inspectable}.
 * A future car park or first-aid station slots in the same way.
 *
 * @author Shuo Lu (25259133)
 */
public class Toilet implements Inspectable {

    private final String facilityId;
    private String name;
    private String location;

    private final InspectionLog inspectionLog = new InspectionLog();

    /**
     * @param facilityId unique identifier of the facility
     * @param name       display name
     * @param location   where in the park it is
     * @throws IllegalArgumentException if any value is empty
     */
    public Toilet(String facilityId, String name, String location) {
        this.facilityId = Validate.requireText(facilityId, "Facility ID");
        this.name = Validate.requireText(name, "Facility name");
        this.location = Validate.requireText(location, "Location");
    }

    /**
     * Overload for a facility whose location has not been recorded yet.
     *
     * @param facilityId unique identifier of the facility
     * @param name       display name
     * @throws IllegalArgumentException if any value is empty
     */
    public Toilet(String facilityId, String name) {
        this(facilityId, name, "location not recorded");
    }

    /**
     * @return the facility identifier
     */
    public String getFacilityId() {
        return facilityId;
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
        this.name = Validate.requireText(name, "Facility name");
    }

    /**
     * @return where in the park this facility is
     */
    public String getLocation() {
        return location;
    }

    /**
     * @param location the new location
     * @throws IllegalArgumentException if it is empty
     */
    public void setLocation(String location) {
        this.location = Validate.requireText(location, "Location");
    }

    /**
     * @return {@code true} unless the facility is closed for an inspection
     */
    public boolean isAvailableToVisitors() {
        return !inspectionLog.isClosed();
    }

    // =====================================================================
    // Inspectable
    // =====================================================================

    /**
     * @return the facility identifier
     */
    @Override
    public String getInspectableId() {
        return facilityId;
    }

    /**
     * @return the facility name
     */
    @Override
    public String getInspectableName() {
        return name;
    }

    /**
     * Closes the facility so nobody uses it during the inspection.
     */
    @Override
    public void closeForInspection() {
        inspectionLog.close();
        log("has been closed for inspection; visitors are directed elsewhere.");
    }

    /**
     * Reopens the facility.
     */
    @Override
    public void reopenAfterInspection() {
        inspectionLog.reopen();
        log("has reopened and is available to visitors again.");
    }

    /**
     * @return {@code true} while the facility is closed
     */
    @Override
    public boolean isClosedForInspection() {
        return inspectionLog.isClosed();
    }

    /**
     * @param inspectorName the staff member who carried out the inspection
     * @param passed        {@code true} if the facility passed
     * @param notes         optional remarks
     */
    @Override
    public void recordInspection(String inspectorName, boolean passed, String notes) {
        inspectionLog.record(inspectorName, passed, notes);
        log("recorded inspection #" + inspectionLog.getInspectionCount()
                + ": " + inspectionLog.getLastOutcome() + ".");
    }

    /**
     * @return one line describing the facility's current inspection state
     */
    @Override
    public String getInspectionStatus() {
        return inspectionLog.describeStatus("Facility " + describeInspectable());
    }

    private void log(String message) {
        System.out.println("    [" + name + "] " + message);
    }

    /**
     * @return every detail of the facility over several aligned lines
     */
    @Override
    public String toString() {
        return "Facility (Toilet): " + name + " (ID: " + facilityId + ")"
                + Display.detail("Location", location)
                + Display.detail("Available?", isAvailableToVisitors() ? "yes" : "no - closed for inspection")
                + Display.detail("Inspections", inspectionLog.getInspectionCount()
                        + " (last: " + inspectionLog.getLastOutcome() + ")");
    }
}
