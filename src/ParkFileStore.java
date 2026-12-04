import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Writes a whole park to a text file and reads it back.
 *
 * <p>One file rather than one per attraction, because a backup is only useful if it is
 * consistent: one save then produces one complete snapshot. One record per line, values
 * comma separated, the first value naming the record type; lines starting with {@code #}
 * are comments. The same layout is written into the file's own header, so the file
 * documents itself.</p>
 *
 * <p>Storage is not reliable, so a missing or unreadable file is reported and the restore
 * returns nothing, while a single malformed line is reported with its line number and
 * skipped: one bad line must not cost the rest of the park's data.</p>
 *
 * @author Shuo Lu (25259133)
 */
public class ParkFileStore {

    private static final String DELIMITER = ",";
    private static final String COMMENT_MARKER = "#";

    private static final String RIDE_TAG = "RIDE";
    private static final String SHOW_TAG = "SHOW";
    private static final String OPERATOR_TAG = "OPERATOR";
    private static final String QUEUE_TAG = "QUEUE";
    private static final String HISTORY_TAG = "HISTORY";

    private final String fileName;
    private int skippedLineCount;
    private int loadedRecordCount;

    /**
     * @param fileName path of the backup file
     * @throws IllegalArgumentException if it is empty
     */
    public ParkFileStore(String fileName) {
        this.fileName = Validate.requireText(fileName, "File name");
    }

    /**
     * @return the backup file name
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * @return how many unusable lines the most recent restore skipped
     */
    public int getSkippedLineCount() {
        return skippedLineCount;
    }

    /**
     * @return how many records the most recent restore read successfully
     */
    public int getLoadedRecordCount() {
        return loadedRecordCount;
    }

    // =====================================================================
    // Saving
    // =====================================================================

    /**
     * Writes the whole park to the backup file.
     *
     * @param park the park to save
     * @return {@code true} if the backup was written successfully
     */
    public boolean save(ThemePark park) {
        if (park == null) {
            System.out.println("  Backup failed: there is no park to save.");
            return false;
        }
        int records = 0;
        // try-with-resources, so the writer is closed whether the write succeeds or
        // throws part of the way through.
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writeHeader(writer, park);
            for (Attraction attraction : park.getAttractions()) {
                writer.println(buildAttractionRecord(attraction));
                records++;
                Staff operator = attraction.getOperator();
                if (operator != null) {
                    writer.println(buildOperatorRecord(attraction, operator));
                    records++;
                }
                for (Visitor waiting : attraction.getWaitingLineSnapshot()) {
                    writer.println(buildVisitorRecord(QUEUE_TAG, attraction, waiting));
                    records++;
                }
                for (Visitor served : attraction.getVisitHistorySnapshot()) {
                    writer.println(buildVisitorRecord(HISTORY_TAG, attraction, served));
                    records++;
                }
            }
            System.out.println("  Backup succeeded: " + records + " record(s) describing "
                    + park.getAttractionCount() + " attraction(s) were written to \"" + fileName + "\".");
            return true;
        } catch (IOException exception) {
            System.out.println("  Backup failed: \"" + fileName + "\" could not be written ("
                    + exception.getMessage() + "). The park in memory is unchanged.");
            return false;
        }
    }

    // Documents the record format inside the file itself.
    private void writeHeader(PrintWriter writer, ThemePark park) {
        writer.println(COMMENT_MARKER + " PROG2004 A2 park backup - one record per line, values separated by '"
                + DELIMITER + "'");
        writer.println(COMMENT_MARKER + " RIDE,id,name,visitorsPerCycle,minimumHeightCm,cyclesRun");
        writer.println(COMMENT_MARKER + " SHOW,id,name,visitorsPerCycle,durationMinutes,cyclesRun,genre");
        writer.println(COMMENT_MARKER + " OPERATOR,attractionId,staffId,name,age,jobTitle,yearsOfService");
        writer.println(COMMENT_MARKER + " QUEUE,attractionId,visitorId,name,age,heightCm,ticketType");
        writer.println(COMMENT_MARKER + " HISTORY,attractionId,visitorId,name,age,heightCm,ticketType");
        writer.println(COMMENT_MARKER + " Park: " + park.getParkName());
    }

    private String buildAttractionRecord(Attraction attraction) {
        if (attraction instanceof Ride) {
            Ride ride = (Ride) attraction;
            return RIDE_TAG + DELIMITER + clean(ride.getAttractionId())
                    + DELIMITER + clean(ride.getName())
                    + DELIMITER + ride.getVisitorsPerCycle()
                    + DELIMITER + ride.getMinimumHeightCm()
                    + DELIMITER + ride.getCyclesRun();
        }
        Show show = (Show) attraction;
        return SHOW_TAG + DELIMITER + clean(show.getAttractionId())
                + DELIMITER + clean(show.getName())
                + DELIMITER + show.getVisitorsPerCycle()
                + DELIMITER + show.getDurationMinutes()
                + DELIMITER + show.getCyclesRun()
                + DELIMITER + clean(show.getGenre());
    }

    private String buildOperatorRecord(Attraction attraction, Staff operator) {
        return OPERATOR_TAG + DELIMITER + clean(attraction.getAttractionId())
                + DELIMITER + clean(operator.getId())
                + DELIMITER + clean(operator.getName())
                + DELIMITER + operator.getAge()
                + DELIMITER + clean(operator.getJobTitle())
                + DELIMITER + operator.getYearsOfService();
    }

    private String buildVisitorRecord(String tag, Attraction attraction, Visitor visitor) {
        return tag + DELIMITER + clean(attraction.getAttractionId())
                + DELIMITER + clean(visitor.getId())
                + DELIMITER + clean(visitor.getName())
                + DELIMITER + visitor.getAge()
                + DELIMITER + visitor.getHeightCm()
                + DELIMITER + clean(visitor.getTicketType());
    }

    // Strips anything that would break the one-record-per-line format.
    private String clean(String value) {
        return value.replace(DELIMITER, " ").replace("\r", " ").replace("\n", " ").trim();
    }

    // =====================================================================
    // Restoring
    // =====================================================================

    /**
     * Reads the backup file back into a brand new park.
     *
     * @param parkName the name to give the restored park
     * @return the restored park, or {@code null} if the file could not be opened at all
     */
    public ThemePark load(String parkName) {
        skippedLineCount = 0;
        loadedRecordCount = 0;
        ThemePark park = new ThemePark(parkName);
        int lineNumber = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line = reader.readLine();
            while (line != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith(COMMENT_MARKER)) {
                    readOneLine(park, trimmed, lineNumber);
                }
                line = reader.readLine();
            }
        } catch (FileNotFoundException missing) {
            System.out.println("  Restore failed: \"" + fileName
                    + "\" does not exist or cannot be opened. The park could not be restored,"
                    + " but the program carries on normally.");
            return null;
        } catch (IOException exception) {
            System.out.println("  Restore failed: \"" + fileName + "\" could not be read ("
                    + exception.getMessage() + "). The park could not be restored,"
                    + " but the program carries on normally.");
            return null;
        }

        System.out.println("  Restore finished: " + loadedRecordCount + " record(s) read from \""
                + fileName + "\", " + skippedLineCount + " line(s) skipped, "
                + park.getAttractionCount() + " attraction(s) rebuilt.");
        return park;
    }

    // IllegalArgumentException carries the descriptive messages this class raises itself;
    // the wider RuntimeException is a backstop, so even a defect in the parsing code
    // costs one skipped line rather than the whole restore.
    private void readOneLine(ThemePark park, String line, int lineNumber) {
        try {
            restoreRecord(park, line);
            loadedRecordCount++;
        } catch (IllegalArgumentException badRecord) {
            skippedLineCount++;
            System.out.println("    Skipped line " + lineNumber + ": " + badRecord.getMessage()
                    + "  -> \"" + line + "\"");
        } catch (RuntimeException unexpected) {
            skippedLineCount++;
            System.out.println("    Skipped line " + lineNumber + ": unexpected problem ("
                    + unexpected.getClass().getSimpleName() + ")  -> \"" + line + "\"");
        }
    }

    // Turns one line back into part of the park, throwing IllegalArgumentException with a
    // readable reason if the line is not in the expected format.
    private void restoreRecord(ThemePark park, String line) {
        String[] values = line.split(DELIMITER);

        // A line of only delimiters, such as ",,,", splits into an array of length 0
        // because split drops trailing empty values. Reading values[0] would then throw
        // ArrayIndexOutOfBoundsException, which is not an IllegalArgumentException and
        // would escape the caller's handler, so it is reported as a bad record here.
        if (values.length == 0) {
            throw new IllegalArgumentException("the line contains no values");
        }

        String tag = values[0].trim().toUpperCase();

        switch (tag) {
            case RIDE_TAG:
                requireFieldCount(values, 6, tag);
                Ride ride = new Ride(values[1].trim(), values[2].trim(),
                        parseNumber(values[3], "visitors per cycle"),
                        parseNumber(values[4], "minimum height"));
                ride.restoreCyclesRun(parseNumber(values[5], "cycles run"));
                park.restoreAttraction(ride);
                break;
            case SHOW_TAG:
                requireFieldCount(values, 7, tag);
                Show show = new Show(values[1].trim(), values[2].trim(),
                        parseNumber(values[3], "visitors per cycle"),
                        parseNumber(values[4], "duration"),
                        values[6].trim());
                show.restoreCyclesRun(parseNumber(values[5], "cycles run"));
                park.restoreAttraction(show);
                break;
            case OPERATOR_TAG:
                requireFieldCount(values, 7, tag);
                Staff operator = new Staff(values[2].trim(), values[3].trim(),
                        parseNumber(values[4], "age"), values[5].trim(),
                        parseNumber(values[6], "years of service"));
                findAttractionFor(park, values[1].trim(), tag).assignOperator(operator);
                break;
            case QUEUE_TAG:
                // Built first, because that also checks the line holds every value.
                Visitor waiting = buildVisitor(values, tag);
                findAttractionFor(park, values[1].trim(), tag).restoreWaitingVisitor(waiting);
                break;
            case HISTORY_TAG:
                Visitor served = buildVisitor(values, tag);
                findAttractionFor(park, values[1].trim(), tag).restoreServedVisitor(served);
                break;
            default:
                throw new IllegalArgumentException("unknown record type \"" + values[0].trim() + "\"");
        }
    }

    private Visitor buildVisitor(String[] values, String tag) {
        requireFieldCount(values, 7, tag);
        return new Visitor(values[2].trim(), values[3].trim(),
                parseNumber(values[4], "age"),
                parseNumber(values[5], "height"),
                values[6].trim());
    }

    private Attraction findAttractionFor(ThemePark park, String id, String tag) {
        Attraction attraction = park.findAttractionQuietly(id);
        if (attraction == null) {
            throw new IllegalArgumentException(tag + " record refers to unknown attraction ID \"" + id + "\"");
        }
        return attraction;
    }

    private void requireFieldCount(String[] values, int expected, String tag) {
        if (values.length != expected) {
            throw new IllegalArgumentException("a " + tag + " record needs " + expected
                    + " values but this line has " + values.length);
        }
    }

    // Converts NumberFormatException into the same kind of readable, skippable report
    // as every other malformed value.
    private int parseNumber(String value, String fieldName) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException notANumber) {
            throw new IllegalArgumentException(fieldName + " should be a whole number but was \""
                    + value.trim() + "\"");
        }
    }
}
