import java.util.Objects;

//visitors have a natural age order and identity based on ID
public class Visitor extends Person implements Comparable<Visitor> {



    public static final String DEFAULT_TICKET_TYPE = "Standard";
    private static final int MINIMUM_HEIGHT_CM = 40;
    private static final int MAXIMUM_HEIGHT_CM = 250;

    private final String ticketType;
    private final int heightCm;                          //fixed after joining a queue

    public Visitor(String id, String name, int age, int heightCm, String ticketType) {
        super(id, name, age);
        this.heightCm = Validate.requireRange(heightCm, MINIMUM_HEIGHT_CM, MAXIMUM_HEIGHT_CM, "Height");
        this.ticketType = Validate.requireText(ticketType, "Ticket type");
    }



    //common case: a Standard ticket
    public Visitor(String id, String name, int age, int heightCm) {
        this(id, name, age, heightCm, DEFAULT_TICKET_TYPE);
    }

    public String getTicketType() {
        return ticketType;
    }

    public int getHeightCm() {
        return heightCm;
    }



    //ID breaks age ties so sorting is deterministic
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(getAge(), other.getAge());
        return byAge != 0 ? byAge : getId().compareTo(other.getId());
    }


    //ID alone determines whether two records describe the same person
    @Override
    public boolean equals(Object object) {
        return this == object
                || object instanceof Visitor && getId().equals(((Visitor) object).getId());
    }




    //must use the same field as equals for HashSet to work correctly
    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }

    @Override
    public String getRole() {
        return "Visitor";
    }

    @Override
    protected String describeExtraDetails() {
        return formatDetail("Ticket type", ticketType)
                + formatDetail("Height", heightCm + " cm");
    }
}







