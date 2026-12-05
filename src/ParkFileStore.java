import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;



//one-line-per-record text backup with graceful handling of missing or malformed data
public class ParkFileStore {

    private static final String DELIMITER = ",";
    private static final String RIDE = "RIDE";
    private static final String SHOW = "SHOW";
    private static final String OPERATOR = "OPERATOR";
    private static final String QUEUE = "QUEUE";
    private static final String HISTORY = "HISTORY";
    private static final String INSPECTION = "INSPECTION";
    private static final String TOTAL = "TOTAL";


    private final String fileName;
    private int skippedLineCount;
    private int loadedRecordCount;


    public ParkFileStore(String fileName) {
        this.fileName = Validate.requireText(fileName, "File name");
    }


    public int getSkippedLineCount() {
        return skippedLineCount;
    }

    public boolean save(ThemePark park) {
        if (park == null) {
            System.out.println("  Backup failed: no park supplied.");
            return false;
        }
        int records = 0;
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writeHeader(writer);
            for (Attraction attraction : park.getAttractions()) {
                writer.println(buildAttractionRecord(attraction));
                records++;
                if (attraction.getOperator() != null) {
                    writer.println(buildOperatorRecord(attraction, attraction.getOperator()));
                    records++;
                }
                if (attraction instanceof Ride) {
                    writer.println(buildInspectionRecord((Ride) attraction));
                    records++;
                }
                for (Visitor visitor : attraction.getWaitingLineSnapshot()) {
                    writer.println(buildVisitorRecord(QUEUE, attraction, visitor));
                    records++;
                }
                for (Visitor visitor : attraction.getVisitHistorySnapshot()) {
                    writer.println(buildVisitorRecord(HISTORY, attraction, visitor));
                    records++;
                }
            }
            writer.println(TOTAL + DELIMITER + park.getVisitorsServedToday());
            records++;
            //PrintWriter records write failures internally instead of always throwing.
            if (writer.checkError()) {
                throw new IOException("the writer reported an output error");
            }
        } catch (IOException | IllegalArgumentException exception) {
            System.out.println("  Backup failed for " + fileName + ": " + exception.getMessage());
            return false;
        }
        System.out.println("  Backup succeeded: " + records + " records in " + fileName + ".");
        return true;
    }


    private void writeHeader(PrintWriter writer) {
        writer.println("# RIDE,id,name,perCycle,minimumHeightCm,cycles");
        writer.println("# SHOW,id,name,perCycle,durationMinutes,cycles,genre");
        writer.println("# OPERATOR,attractionId,staffId,name,age,jobTitle,yearsOfService");
        writer.println("# INSPECTION,rideId,closed,count,lastOutcome,lastInspector");
        writer.println("# QUEUE/HISTORY,attractionId,visitorId,name,age,heightCm,ticketType");
        writer.println("# TOTAL,visitorsServedToday");
        writer.println("# Text fields containing commas or line breaks are rejected on save.");
    }



    private String buildAttractionRecord(Attraction attraction) {
        if (attraction instanceof Ride) {
            Ride ride = (Ride) attraction;
            return join(RIDE, ride.getAttractionId(), ride.getName(),
                    ride.getVisitorsPerCycle(), ride.getMinimumHeightCm(), ride.getCyclesRun());
        }
        if (attraction instanceof Show) {
            Show show = (Show) attraction;
            return join(SHOW, show.getAttractionId(), show.getName(), show.getVisitorsPerCycle(),
                    show.getDurationMinutes(), show.getCyclesRun(), show.getGenre());
        }
        throw new IllegalArgumentException("Unsupported attraction type: "
                + attraction.getAttractionType());
    }

    private String buildOperatorRecord(Attraction attraction, Staff operator) {
        return join(OPERATOR, attraction.getAttractionId(), operator.getId(), operator.getName(),
                operator.getAge(), operator.getJobTitle(), operator.getYearsOfService());
    }

    private String buildVisitorRecord(String tag, Attraction attraction, Visitor visitor) {
        return join(tag, attraction.getAttractionId(), visitor.getId(), visitor.getName(),
                visitor.getAge(), visitor.getHeightCm(), visitor.getTicketType());
    }

    private String buildInspectionRecord(Ride ride) {
        InspectionLog log = ride.getInspectionLog();
        return join(INSPECTION, ride.getAttractionId(), ride.isClosedForInspection(),
                log.getInspectionCount(), log.getLastOutcome(), log.getLastInspector());
    }



    //reuse record construction and reject data this simple format cannot preserve
    private String join(Object... values) {
        StringBuilder record = new StringBuilder();
        for (Object value : values) {
            if (record.length() > 0) {
                record.append(DELIMITER);
            }
            String valueText = String.valueOf(value);
            record.append(value instanceof String ? text(valueText) : valueText);
        }
        return record.toString();
    }


    private String text(String value) {
        if (value.contains(DELIMITER) || value.contains("\r") || value.contains("\n")) {
            throw new IllegalArgumentException("Text fields cannot contain commas or line breaks: " + value);
        }
        return value;
    }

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
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    readOneLine(park, trimmed, lineNumber);
                }
                line = reader.readLine();
            }
        } catch (FileNotFoundException missing) {
            System.out.println("  Restore failed: " + fileName + " is missing or cannot be opened.");
            return null;
        } catch (IOException exception) {
            System.out.println("  Restore failed: " + fileName + ": " + exception.getMessage());
            return null;
        }
        System.out.println("  Restore finished: " + loadedRecordCount + " records, "
                + skippedLineCount + " bad line(s), " + park.getAttractionCount()
                + " attraction(s), tally " + park.getVisitorsServedToday() + ".");
        return park;
    }

    private void readOneLine(ThemePark park, String line, int lineNumber) {
        try {
            restoreRecord(park, line);
            loadedRecordCount++;             //only fully parsed records count as loaded
        } catch (IllegalArgumentException exception) {
            skippedLineCount++;
            System.out.println("    Skipped line " + lineNumber + ": "
                    + exception.getMessage() + " -> " + line);
        }
    }




    private void restoreRecord(ThemePark park, String line) {
        String[] values = line.split(DELIMITER, -1);              //keep trailing empty fields for validation
        String tag = values[0].trim().toUpperCase();
        switch (tag) {
            case RIDE:
                requireFieldCount(values, 6, tag);
                Ride ride = new Ride(values[1], values[2], parseNumber(values[3]),
                        parseNumber(values[4]));
                ride.restoreCyclesRun(parseNumber(values[5]));
                park.restoreAttraction(ride);
                break;
            case SHOW:
                requireFieldCount(values, 7, tag);
                Show show = new Show(values[1], values[2], parseNumber(values[3]),
                        parseNumber(values[4]), values[6]);
                show.restoreCyclesRun(parseNumber(values[5]));
                park.restoreAttraction(show);
                break;
            case OPERATOR:
                requireFieldCount(values, 7, tag);
                Staff operator = new Staff(values[2], values[3], parseNumber(values[4]),
                        values[5], parseNumber(values[6]));
                findAttractionFor(park, values[1], tag).assignOperator(operator);
                break;
            case QUEUE:
                Visitor waiting = buildVisitor(values, tag);
                findAttractionFor(park, values[1], tag).restoreWaitingVisitor(waiting);
                break;
            case HISTORY:
                Visitor served = buildVisitor(values, tag);
                findAttractionFor(park, values[1], tag).restoreServedVisitor(served);
                break;
            case INSPECTION:
                requireFieldCount(values, 6, tag);
                Attraction attraction = findAttractionFor(park, values[1], tag);
                if (!(attraction instanceof Ride)) {
                    throw new IllegalArgumentException("INSPECTION record does not refer to a ride.");
                }
                ((Ride) attraction).restoreInspection(parseBoolean(values[2]), parseNumber(values[3]),
                        values[4], values[5]);
                break;
            case TOTAL:
                requireFieldCount(values, 2, tag);
                park.restoreVisitorsServedToday(parseNumber(values[1]));
                break;
            default:
                throw new IllegalArgumentException("Unknown record type '" + tag + "'.");
        }
    }

    private Visitor buildVisitor(String[] values, String tag) {
        requireFieldCount(values, 7, tag);
        return new Visitor(values[2], values[3], parseNumber(values[4]),
                parseNumber(values[5]), values[6]);
    }

    private Attraction findAttractionFor(ThemePark park, String id, String tag) {
        Attraction attraction = park.findAttractionQuietly(id.trim());
        if (attraction == null) {
            throw new IllegalArgumentException(tag + " refers to unknown attraction ID " + id);
        }
        return attraction;
    }

    private void requireFieldCount(String[] values, int expected, String tag) {
        if (values.length != expected) {
            throw new IllegalArgumentException(tag + " needs " + expected
                    + " fields, not " + values.length + ".");
        }
    }

    private int parseNumber(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Expected a whole number, got '" + value + "'.");
        }
    }

    private boolean parseBoolean(String value) {
        if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
            throw new IllegalArgumentException("Expected true or false, got '" + value + "'.");
        }
        return Boolean.parseBoolean(value);
    }
}



