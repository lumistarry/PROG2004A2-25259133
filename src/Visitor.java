/**
 * A visitor who queues for attractions and takes part in them.
 *
 * <p>Implements {@link Comparable} so visitors have a natural order by age, and
 * overrides equals/hashCode so two objects carrying the same ID count as one person.
 * Without the latter a {@code HashSet} could not tell that a visitor who rode three
 * attractions is still one person, and the park's distinct count would be wrong.</p>
 *
 * @author Shuo Lu (25259133)
 */
public class Visitor extends Person implements Comparable<Visitor> {

    public static final String DEFAULT_TICKET_TYPE = "Standard";

    private static final int MINIMUM_HEIGHT_CM = 40;
    private static final int MAXIMUM_HEIGHT_CM = 250;

    private String ticketType;
    private int heightCm;

    /**
     * @param id         identifier consisting of numbers only
     * @param name       full name
     * @param age        age in whole years
     * @param heightCm   height in centimetres, used for ride restrictions
     * @param ticketType the kind of ticket bought
     * @throws IllegalArgumentException if any value is missing or out of range
     */
    public Visitor(String id, String name, int age, int heightCm, String ticketType) {
        super(id, name, age);
        this.heightCm = Validate.requireRange(heightCm, MINIMUM_HEIGHT_CM, MAXIMUM_HEIGHT_CM, "Height");
        this.ticketType = Validate.requireText(ticketType, "Ticket type");
    }

    /**
     * Overload for the common case of a {@value #DEFAULT_TICKET_TYPE} ticket.
     *
     * @param id       identifier consisting of numbers only
     * @param name     full name
     * @param age      age in whole years
     * @param heightCm height in centimetres
     * @throws IllegalArgumentException if any value is missing or out of range
     */
    public Visitor(String id, String name, int age, int heightCm) {
        this(id, name, age, heightCm, DEFAULT_TICKET_TYPE);
    }

    /**
     * @return the ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * @param ticketType the new ticket type
     * @throws IllegalArgumentException if it is empty
     */
    public void setTicketType(String ticketType) {
        this.ticketType = Validate.requireText(ticketType, "Ticket type");
    }

    /**
     * @return the height in centimetres
     */
    public int getHeightCm() {
        return heightCm;
    }

    /**
     * @param heightCm the new height in centimetres
     * @throws IllegalArgumentException if it is outside the accepted range
     */
    public void setHeightCm(int heightCm) {
        this.heightCm = Validate.requireRange(heightCm, MINIMUM_HEIGHT_CM, MAXIMUM_HEIGHT_CM, "Height");
    }

    /**
     * Orders visitors by age, youngest first. Age is the park's natural ordering, so it
     * belongs in the class itself; the ID breaks ties so the order is never arbitrary.
     *
     * @param other the visitor to compare with
     * @return negative if this visitor is younger, positive if older, zero only for two
     *         records of the same person
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return getId().compareTo(other.getId());
    }

    /**
     * Two visitors are the same person when they carry the same ID; the name and age are
     * only descriptive. {@code HashSet} and {@code List.contains} rely on this.
     *
     * @param object the object to compare with
     * @return {@code true} if it is a visitor with the same ID
     */
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Visitor)) {
            return false;
        }
        Visitor other = (Visitor) object;
        return getId().equals(other.getId());
    }

    /**
     * Derived from the same field equals() uses, which is the rule hash-based
     * collections depend on.
     *
     * @return the hash code of this visitor's identifier
     */
    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    /**
     * @return the label {@code "Visitor"}
     */
    @Override
    public String getRole() {
        return "Visitor";
    }

    /**
     * @return the ticket type and height as aligned detail lines
     */
    @Override
    protected String describeExtraDetails() {
        return formatDetail("Ticket type", ticketType)
                + formatDetail("Height", heightCm + " cm");
    }
}
