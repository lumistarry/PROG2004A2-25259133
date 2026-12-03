/**
 * Shared base class for the people the park tracks. Abstract because every person here
 * is either a {@link Staff} member or a {@link Visitor}, never an unspecified person.
 *
 * <p>Fields are private and reachable only through validating setters, so outside code
 * can read a person's details but cannot put the object into an invalid state.</p>
 *
 * @author Shuo Lu (25259133)
 */
public abstract class Person {

    public static final int MINIMUM_AGE = 0;
    public static final int MAXIMUM_AGE = 120;

    // final because the ID is this person's identity: letting it change would mean the
    // same object could suddenly refer to a different human being.
    private final String id;

    private String name;
    private int age;

    /**
     * @param id   identifier consisting of numbers only
     * @param name full name
     * @param age  age in whole years
     * @throws IllegalArgumentException if the ID is not numeric, the name is empty, or
     *                                  the age is outside {@value #MINIMUM_AGE} to
     *                                  {@value #MAXIMUM_AGE}
     */
    protected Person(String id, String name, int age) {
        this.id = Validate.requireDigits(id, "ID");
        this.name = Validate.requireText(name, "Name");
        this.age = Validate.requireRange(age, MINIMUM_AGE, MAXIMUM_AGE, "Age");
    }

    /**
     * @return the identifier, as text so leading zeros are never lost
     */
    public String getId() {
        return id;
    }

    /**
     * @return the full name
     */
    public String getName() {
        return name;
    }

    /**
     * @param name the new name
     * @throws IllegalArgumentException if it is empty
     */
    public void setName(String name) {
        this.name = Validate.requireText(name, "Name");
    }

    /**
     * @return the age in whole years
     */
    public int getAge() {
        return age;
    }

    /**
     * @param age the new age
     * @throws IllegalArgumentException if it is outside the accepted range
     */
    public void setAge(int age) {
        this.age = Validate.requireRange(age, MINIMUM_AGE, MAXIMUM_AGE, "Age");
    }

    /**
     * Returns a one-line description for log messages, where the full multi-line
     * toString() would make the console unreadable.
     *
     * @return for example {@code "Ben Smith (ID 9001, age 22)"}
     */
    public String getSummary() {
        return name + " (ID " + id + ", age " + age + ")";
    }

    /**
     * Each subclass answers this differently, which is what lets the single toString()
     * below work for every kind of person.
     *
     * @return a short role label such as {@code "Staff"} or {@code "Visitor"}
     */
    public abstract String getRole();

    /**
     * @return the extra role-specific detail lines used by toString()
     */
    protected abstract String describeExtraDetails();

    /**
     * @return every detail of this person over several aligned lines
     */
    @Override
    public String toString() {
        return getRole() + ": " + name + " (ID: " + id + ")"
                + formatDetail("Age", String.valueOf(age))
                + describeExtraDetails();
    }

    /**
     * @param label name of the attribute
     * @param value value to show
     * @return one aligned detail line
     */
    protected static String formatDetail(String label, String value) {
        return Display.detail(label, value);
    }
}
