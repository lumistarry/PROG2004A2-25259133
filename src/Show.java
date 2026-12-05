//shows perform even when nobody is waiting



public class Show extends Attraction {

    public static final int DEFAULT_DURATION_MINUTES = 20;
    private final int durationMinutes;
    private final String genre;

    public Show(String attractionId, String name, int visitorsPerCycle,
                int durationMinutes, String genre) {
        super(attractionId, name, visitorsPerCycle);
        this.durationMinutes = Validate.requireRange(durationMinutes, 1, 240, "Duration");
        this.genre = Validate.requireText(genre, "Genre");
    }



    public Show(String attractionId, String name, int visitorsPerCycle, String genre) {
        this(attractionId, name, visitorsPerCycle, DEFAULT_DURATION_MINUTES, genre);
    }



    public int getDurationMinutes() {
        return durationMinutes;
    }

    public String getGenre() {
        return genre;
    }

    @Override
    public String getAttractionType() {
        return "Show";
    }

    @Override
    protected String findCycleRefusalReason() {
        return null;            //an empty house is still a valid performance
    }

    @Override
    protected String describeExtraDetails() {
        return Display.detail("Genre", genre)
                + Display.detail("Duration", durationMinutes + " minutes")
                + Display.detail("Inspection", "not required");
    }
}




