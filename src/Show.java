/**
 * A show, such as a live performance. Reuses all of the shared attraction machinery and
 * changes one thing: a performance goes ahead whether or not anybody turned up.
 *
 * <p>Deliberately not {@link Inspectable} - a show is only performers on a stage, which
 * is why the inspection contract is an interface on {@link Ride} rather than something
 * built into {@link Attraction}.</p>
 *
 * @author Shuo Lu (25259133)
 */
public class Show extends Attraction {

    public static final int DEFAULT_DURATION_MINUTES = 20;

    private static final int SHORTEST_DURATION_MINUTES = 1;
    private static final int LONGEST_DURATION_MINUTES = 240;

    private int durationMinutes;
    private String genre;

    /**
     * @param attractionId     unique identifier
     * @param name             display name
     * @param visitorsPerCycle how many visitors are admitted to one performance
     * @param durationMinutes  how long one performance lasts
     * @param genre            the style of performance
     * @throws IllegalArgumentException if any value is missing or out of range
     */
    public Show(String attractionId, String name, int visitorsPerCycle,
                int durationMinutes, String genre) {
        super(attractionId, name, visitorsPerCycle);
        this.durationMinutes = Validate.requireRange(durationMinutes,
                SHORTEST_DURATION_MINUTES, LONGEST_DURATION_MINUTES, "Duration");
        this.genre = Validate.requireText(genre, "Genre");
    }

    /**
     * Overload using the park's standard {@value #DEFAULT_DURATION_MINUTES} minutes.
     *
     * @param attractionId     unique identifier
     * @param name             display name
     * @param visitorsPerCycle how many visitors are admitted to one performance
     * @param genre            the style of performance
     * @throws IllegalArgumentException if any value is missing or out of range
     */
    public Show(String attractionId, String name, int visitorsPerCycle, String genre) {
        this(attractionId, name, visitorsPerCycle, DEFAULT_DURATION_MINUTES, genre);
    }

    /**
     * @return the duration in minutes
     */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * @param durationMinutes the new duration in minutes
     * @throws IllegalArgumentException if it is out of range
     */
    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = Validate.requireRange(durationMinutes,
                SHORTEST_DURATION_MINUTES, LONGEST_DURATION_MINUTES, "Duration");
    }

    /**
     * @return the genre
     */
    public String getGenre() {
        return genre;
    }

    /**
     * @param genre the new genre
     * @throws IllegalArgumentException if it is empty
     */
    public void setGenre(String genre) {
        this.genre = Validate.requireText(genre, "Genre");
    }

    /**
     * @return the label {@code "Show"}
     */
    @Override
    public String getAttractionType() {
        return "Show";
    }

    /**
     * An empty queue is not a reason to refuse, so there is never a show-specific reason.
     * The operator check already happens in {@link Attraction#runCycle()}.
     *
     * @return always {@code null}
     */
    @Override
    protected String findCycleRefusalReason() {
        return null;
    }

    /**
     * @return the genre and duration as aligned detail lines
     */
    @Override
    protected String describeExtraDetails() {
        return Display.detail("Genre", genre)
                + Display.detail("Duration", durationMinutes + " minutes")
                + Display.detail("Inspection", "not required - no machinery on stage");
    }
}
