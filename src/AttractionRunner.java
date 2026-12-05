//runnable job used by both manual threads and the thread pool



public class AttractionRunner implements Runnable {

    private static final int DEFAULT_PAUSE_MILLIS = 15;
    private final Attraction attraction;
    private final int cyclesToRun;
    private final int pauseMillis;

    public AttractionRunner(Attraction attraction, int cyclesToRun, int pauseMillis) {
        if (attraction == null) {
            throw new IllegalArgumentException("An attraction is required.");
        }
        this.attraction = attraction;
        this.cyclesToRun = Validate.requireRange(cyclesToRun, 1, 1000, "Cycles to run");
        this.pauseMillis = Validate.requireRange(pauseMillis, 0, 5000, "Pause");
    }

    public AttractionRunner(Attraction attraction, int cyclesToRun) {
        this(attraction, cyclesToRun, DEFAULT_PAUSE_MILLIS);
    }


    @Override
    public void run() {
        String thread = Thread.currentThread().getName();
        System.out.println("  >> " + thread + " starts " + attraction.getName());
        for (int cycle = 0; cycle < cyclesToRun; cycle++) {
            attraction.runCycle();
            try {
                Thread.sleep(pauseMillis);             //give other attraction threads a chance to interleave
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();                 //preserve interruption for the caller
                System.out.println("  >> " + thread + " interrupted; stopping early.");
                return;
            }
        }
        System.out.println("  >> " + thread + " finished " + attraction.getName()
                + " (" + attraction.getCyclesRun() + " total cycles).");
    }
}



