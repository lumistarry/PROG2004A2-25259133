//staff can run attractions and inspect any Inspectable item
public class Staff extends Person {



    public static final String DEFAULT_JOB_TITLE = "Attraction Operator";
    private static final int MINIMUM_WORKING_AGE = 16;
    private static final int MAXIMUM_YEARS_OF_SERVICE = 80;

    private final String jobTitle;
    private final int yearsOfService;

    public Staff(String id, String name, int age, String jobTitle, int yearsOfService) {
        super(id, name, age);
        Validate.requireRange(age, MINIMUM_WORKING_AGE, MAXIMUM_AGE, "Staff age");
        this.jobTitle = Validate.requireText(jobTitle, "Job title");
        this.yearsOfService =
                Validate.requireRange(yearsOfService, 0, MAXIMUM_YEARS_OF_SERVICE, "Years of service");
    }



    //default values for a newly hired operator
    public Staff(String id, String name, int age) {
        this(id, name, age, DEFAULT_JOB_TITLE, 0);
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public int getYearsOfService() {
        return yearsOfService;
    }

    public void setAge(int age) {                       //reapply the staff-specific lower bound
        super.setAge(Validate.requireRange(age, MINIMUM_WORKING_AGE, MAXIMUM_AGE, "Staff age"));
    }

    public void performInspection(Inspectable item, boolean passed, String notes) {
        if (item == null) {
            System.out.println("  " + getName() + " cannot inspect a null item.");
            return;
        }
        System.out.println("  " + getName() + " begins inspecting " + item.describeInspectable() + ".");
        item.closeForInspection();
        System.out.println("    During inspection -> " + item.getInspectionStatus());
        item.recordInspection(getName(), passed, notes);
        if (passed) {                        //failed items remain closed
            item.reopenAfterInspection();
        }
        System.out.println("    Outcome: " + (passed ? "PASSED -> reopened." : "FAILED -> stays closed."));
        System.out.println("    After inspection  -> " + item.getInspectionStatus());
    }



    @Override
    public String getRole() {
        return "Staff";
    }

    @Override
    protected String describeExtraDetails() {
        return formatDetail("Job title", jobTitle)
                + formatDetail("Years of service", String.valueOf(yearsOfService));
    }
}



