//shared state and behaviour for staff and visitors
public abstract class Person {



    public static final int MINIMUM_AGE = 0;
    public static final int MAXIMUM_AGE = 120;

    private final String id;          //immutable identity
    private String name;            //validated through setName
    private int age;                  //validated against the configured range



    //constructors validate every field before the object can escape
    protected Person(String id, String name, int age) {
        this.id = Validate.requireDigits(id, "ID");
        this.name = Validate.requireText(name, "Name");
        this.age = Validate.requireRange(age, MINIMUM_AGE, MAXIMUM_AGE, "Age");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validate.requireText(name, "Name");
        System.out.println("  Updated " + getRole() + " " + id + " name to " + name + ".");
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = Validate.requireRange(age, MINIMUM_AGE, MAXIMUM_AGE, "Age");
        System.out.println("  Updated " + getRole() + " " + id + " age to " + age + ".");
    }

    public String getSummary() {             //compact form for log messages
        return name + " (ID " + id + ", age " + age + ")";
    }

    public abstract String getRole();

    protected abstract String describeExtraDetails();

    @Override
    public String toString() {
        return getRole() + ": " + name + " (ID: " + id + ")"
                + formatDetail("Age", String.valueOf(age))
                + describeExtraDetails();
    }





    protected static String formatDetail(String label, String value) {
        return Display.detail(label, value);
    }
}
