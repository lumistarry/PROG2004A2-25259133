/**
 * A member of the park's staff.
 *
 * @author Shuo Lu (25259133)
 */
public class Staff extends Person {

    public static final String DEFAULT_JOB_TITLE = "Attraction Operator";

    private static final int MINIMUM_WORKING_AGE = 16;
    private static final int MAXIMUM_YEARS_OF_SERVICE = 80;

    private String jobTitle;
    private int yearsOfService;

    /**
     * @param id             identifier consisting of numbers only
     * @param name           full name
     * @param age            age in years, at least {@value #MINIMUM_WORKING_AGE}
     * @param jobTitle       what the staff member was employed to do
     * @param yearsOfService completed years of service
     * @throws IllegalArgumentException if any value is missing or out of range
     */
    public Staff(String id, String name, int age, String jobTitle, int yearsOfService) {
        super(id, name, age);
        Validate.requireRange(age, MINIMUM_WORKING_AGE, MAXIMUM_AGE, "Staff age");
        this.jobTitle = Validate.requireText(jobTitle, "Job title");
        this.yearsOfService =
                Validate.requireRange(yearsOfService, 0, MAXIMUM_YEARS_OF_SERVICE, "Years of service");
    }

    /**
     * Overload for a staff member who has just been hired: most start as
     * {@value #DEFAULT_JOB_TITLE} with no completed years of service.
     *
     * @param id   identifier consisting of numbers only
     * @param name full name
     * @param age  age in whole years
     * @throws IllegalArgumentException if any value is missing or out of range
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, DEFAULT_JOB_TITLE, 0);
    }

    /**
     * @return the job title
     */
    public String getJobTitle() {
        return jobTitle;
    }

    /**
     * @param jobTitle the new job title
     * @throws IllegalArgumentException if it is empty
     */
    public void setJobTitle(String jobTitle) {
        this.jobTitle = Validate.requireText(jobTitle, "Job title");
    }

    /**
     * @return the completed years of service
     */
    public int getYearsOfService() {
        return yearsOfService;
    }

    /**
     * @param yearsOfService the new number of completed years
     * @throws IllegalArgumentException if it is negative or unrealistically large
     */
    public void setYearsOfService(int yearsOfService) {
        this.yearsOfService =
                Validate.requireRange(yearsOfService, 0, MAXIMUM_YEARS_OF_SERVICE, "Years of service");
    }

    /**
     * @return the label {@code "Staff"}
     */
    @Override
    public String getRole() {
        return "Staff";
    }

    /**
     * @return the job title and years of service as aligned detail lines
     */
    @Override
    protected String describeExtraDetails() {
        return formatDetail("Job title", jobTitle)
                + formatDetail("Years of service", String.valueOf(yearsOfService));
    }
}
