//a non-attraction facility that shares the Inspectable contract with Ride
public class Toilet implements Inspectable {




    private final String facilityId;
    private final String name;
    private final String location;
    private final InspectionLog inspectionLog = new InspectionLog();

    public Toilet(String facilityId, String name, String location) {
        this.facilityId = Validate.requireText(facilityId, "Facility ID");
        this.name = Validate.requireText(name, "Facility name");
        this.location = Validate.requireText(location, "Location");
    }

    public boolean isAvailableToVisitors() {
        return !inspectionLog.isClosed();
    }

    @Override
    public String getInspectableId() {
        return facilityId;
    }

    @Override
    public String getInspectableName() {
        return name;
    }

    @Override
    public void closeForInspection() {
        inspectionLog.close();
        log("closed; visitors are directed elsewhere.");
    }



    @Override
    public void reopenAfterInspection() {
        inspectionLog.reopen();
        log("reopened for visitors.");
    }

    @Override
    public boolean isClosedForInspection() {
        return inspectionLog.isClosed();
    }

    @Override
    public void recordInspection(String inspectorName, boolean passed, String notes) {
        inspectionLog.record(inspectorName, passed, notes);
        log("recorded inspection #" + inspectionLog.getInspectionCount()
                + ": " + inspectionLog.getLastOutcome() + ".");
    }

    @Override
    public String getInspectionStatus() {
        return inspectionLog.describeStatus("Facility " + describeInspectable());
    }

    private void log(String message) {
        System.out.println("    [" + name + "] " + message);
    }



    @Override
    public String toString() {
        return "Toilet: " + name + " (ID: " + facilityId + ")"
                + Display.detail("Location", location)
                + Display.detail("Available?", isAvailableToVisitors() ? "yes" : "no")
                + Display.detail("Inspections", inspectionLog.getInspectionCount()
                        + " (last: " + inspectionLog.getLastOutcome() + ")");
    }
}




