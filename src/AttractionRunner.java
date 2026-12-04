/**
 * Runs one attraction for a number of cycles, packaged as a {@link Runnable} so it can
 * be handed to a thread or to a pool of worker threads.
 *
 * <p>Each job touches only its own attraction, and {@link Attraction#runCycle()} is
 * synchronized, so overlapping calls cannot corrupt a queue or history. The one genuinely
 * shared value is the park-wide tally, protected inside
 * {@link ThemePark#addVisitorsServed(int)}.</p>
 *
 * @author Shuo Lu (25259133)
 */
public class AttractionRunner implements Runnable {

    private static final int DEFAULT_PAUSE_MILLIS = 15;
    private static final int MAX_CYCLES = 1000;
    private static final int MAX_PAUSE_MILLIS = 5000;

    private final Attraction attraction;
    private final int cyclesToRun;
    private final int pauseMillis;

    /**
     * @param attraction  the attraction to operate
     * @param cyclesToRun how many cycles to run
     * @param pauseMillis how long to wait between cycles, in milliseconds
     * @throws IllegalArgumentException if no attraction is supplied or a number is out
     *                                  of range
     */
    public AttractionRunner(Attraction attraction, int cyclesToRun, int pauseMillis) {
        if (attraction == null) {
            throw new IllegalArgumentException("An attraction runner needs an attraction to run.");
        }
        this.attraction = attraction;
        this.cyclesToRun = Validate.requireRange(cyclesToRun, 1, MAX_CYCLES, "Cycles to run");
        this.pauseMillis = Validate.requireRange(pauseMillis, 0, MAX_PAUSE_MILLIS, "Pause between cycles");
    }

    /**
     * Overload using the park's standard short pause between cycles.
     *
     * @param attraction  the attraction to operate
     * @param cyclesToRun how many cycles to run
     * @throws IllegalArgumentException if no attraction is supplied or the number of
     *                                  cycles is out of range
     */
    public AttractionRunner(Attraction attraction, int cyclesToRun) {
        this(attraction, cyclesToRun, DEFAULT_PAUSE_MILLIS);
    }

    /**
     * @return the attraction this job operates
     */
    public Attraction getAttraction() {
        return attraction;
    }

    /**
     * Runs the attraction for the requested number of cycles. The thread's name is
     * printed with the start and finish messages, so the console shows several
     * attractions operating at the same time.
     */
    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        System.out.println("  >> " + threadName + " starts operating " + attraction.getName()
                + " for " + cyclesToRun + " cycle(s).");
        for (int cycle = 1; cycle <= cyclesToRun; cycle++) {
            attraction.runCycle();
            try {
                Thread.sleep(pauseMillis);
            } catch (InterruptedException interrupted) {
                // Restore the flag and stop early: swallowing the interruption would
                // leave the thread unable to be shut down cleanly.
                Thread.currentThread().interrupt();
                System.out.println("  >> " + threadName + " was interrupted while operating "
                        + attraction.getName() + ".");
                return;
            }
        }
        System.out.println("  >> " + threadName + " has finished operating " + attraction.getName()
                + " (" + attraction.getCyclesRun() + " cycle(s) run in total today).");
    }
}
