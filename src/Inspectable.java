//contract shared by unrelated types such as rides and toilets
//attraction-specific behaviour deliberately does not belong here


public interface Inspectable {

    String getInspectableId();

    String getInspectableName();

    void closeForInspection();

    void reopenAfterInspection();

    boolean isClosedForInspection();


    void recordInspection(String inspectorName, boolean passed, String notes);

    String getInspectionStatus();

    default String describeInspectable() {
        return getInspectableName() + " (ID: " + getInspectableId() + ")";
    }
}


