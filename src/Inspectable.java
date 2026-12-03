/**
 * Contract honoured by anything staff must inspect for safety.
 *
 * <p>A ride is an {@link Attraction} and a toilet is not, so the two share no useful
 * superclass and inheritance cannot express "can be inspected". An interface can, which
 * lets {@link Staff#performInspection(Inspectable, boolean, String)} inspect either
 * without knowing which it is. Nothing about queues, operators or cycles belongs here:
 * a toilet honours the same contract as a ride.</p>
 *
 * @author Shuo Lu (25259133)
 */
public interface Inspectable {

    /**
     * @return the item's identifier
     */
    String getInspectableId();

    /**
     * @return the item's name
     */
    String getInspectableName();

    /**
     * Takes the item out of service so nobody uses it during the inspection.
     */
    void closeForInspection();

    /**
     * Puts the item back into service once the inspection is finished.
     */
    void reopenAfterInspection();

    /**
     * @return {@code true} while the item is out of service
     */
    boolean isClosedForInspection();

    /**
     * Stores the outcome of an inspection that has just been carried out.
     *
     * @param inspectorName name of the staff member who carried out the inspection
     * @param passed        {@code true} if the item passed
     * @param notes         extra remarks; may be null or empty
     */
    void recordInspection(String inspectorName, boolean passed, String notes);

    /**
     * @return one line saying whether the item is open or closed, how many inspections
     *         it has had and what the last outcome was
     */
    String getInspectionStatus();

    /**
     * Default method: every inspectable item identifies itself the same way, so the
     * interface supplies this once instead of making each class repeat it.
     *
     * @return for example {@code "Thunder Mountain (ID: 101)"}
     */
    default String describeInspectable() {
        return getInspectableName() + " (ID: " + getInspectableId() + ")";
    }
}
