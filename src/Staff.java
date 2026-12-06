/**
 * Represents a member of staff who operates the park's attractions.
 *
 * <p>In addition to the shared person details, a staff member has a job title
 * and an employment status (full-time or part-time). A staff member may be
 * assigned as the operator of at most one attraction at a time.</p>
 *
 * @author Haizhuang Zhao
 * @version 1.0
 */
public class Staff extends Person {

    /** The job title of this staff member, e.g. "Ride Operator". */
    private final String jobTitle;

    /** Whether this staff member is employed full-time ({@code true}) or part-time ({@code false}). */
    private final boolean fullTime;

    /**
     * Constructs a staff member with all details supplied.
     *
     * @param id       numeric identifier
     * @param name     display name
     * @param age      age in years
     * @param jobTitle the job title; must be non-blank
     * @param fullTime {@code true} for full-time employment
     */
    public Staff(String id, String name, int age, String jobTitle, boolean fullTime) {
        super(id, name, age);
        if (jobTitle == null || jobTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Job title must not be blank.");
        }
        this.jobTitle = jobTitle.trim();
        this.fullTime = fullTime;
    }

    /**
     * Constructs a staff member using a sensible default job title. Useful when
     * the caller does not care about the specific role.
     *
     * @param id   numeric identifier
     * @param name display name
     * @param age  age in years
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, "General Staff", true);
    }

    /**
     * Returns the job title of this staff member.
     *
     * @return the job title
     */
    public String getJobTitle() {
        return jobTitle;
    }

    /**
     * Returns whether this staff member is full-time.
     *
     * @return {@code true} if full-time
     */
    public boolean isFullTime() {
        return fullTime;
    }

    /**
     * Inspects anything that implements {@link Inspectable} (for example a
     * ride or a toilet). The object closes itself for the duration of the
     * inspection, records the outcome, and reopens afterwards.
     *
     * @param target the object to inspect
     * @param passed whether the inspection passed
     * @return a human-readable summary of the inspection result
     */
    public String performInspection(Inspectable target, boolean passed) {
        target.close();
        System.out.println(getName() + " begins inspecting " + target + "...");
        target.setInspectionResult(passed);
        target.open();
        System.out.println(getName() + " finished inspecting " + target
                + " -> " + (passed ? "PASSED" : "FAILED"));
        return target + " inspection " + (passed ? "passed" : "failed");
    }

    /**
     * Returns a readable, single-line description of this staff member,
     * including their job title and employment status.
     *
     * @return a human-readable summary
     */
    @Override
    public String toString() {
        return super.toString()
                + ", jobTitle=" + jobTitle
                + ", employment=" + (fullTime ? "full-time" : "part-time") + "]";
    }
}
