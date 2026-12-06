import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

/**
 * Saves the park's state to a text file and restores it from that file.
 *
 * <p>The file format is one record per line, with values separated by a comma
 * delimiter. Lines are grouped into four sections so that a single file can
 * hold every attraction together with its operator, waiting line and served
 * history:</p>
 *
 * <pre>
 * ATTR,id,type,name,capacity,cycles
 * OP,id,opId
 * WAIT,id,vid,name,age,loyalty,ticket
 * HIST,id,vid,name,age,loyalty,ticket
 * </pre>
 *
 * <p>All file handling uses try-with-resources so that the file is always
 * closed, whether an operation succeeds or fails. A missing or unreadable
 * file, or a single malformed line, is reported and skipped rather than
 * crashing the program or losing the rest of the park's data.</p>
 *
 * @author Haizhuang Zhao
 * @version 1.0
 */
public final class ParkIO {

    /** Delimiter separating values within a line. */
    private static final String DELIMITER = ",";

    /** Private constructor to prevent instantiation of this utility class. */
    private ParkIO() {
    }

    /**
     * Writes the park's state to the given file.
     *
     * @param park     the park to save
     * @param fileName the destination file path
     * @return {@code true} if the save succeeded, {@code false} otherwise
     */
    public static boolean save(Park park, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Attraction a : park.getAttractions()) {
                String type = (a instanceof Ride) ? "RIDE" : "SHOW";
                writer.write("ATTR" + DELIMITER + a.getId() + DELIMITER + type
                        + DELIMITER + a.getName() + DELIMITER + a.getCapacity()
                        + DELIMITER + a.getCyclesRun());
                writer.newLine();

                if (a.getOperator() != null) {
                    writer.write("OP" + DELIMITER + a.getId() + DELIMITER
                            + a.getOperator().getId());
                    writer.newLine();
                }

                Iterator<Visitor> waiting = a.waitingIterator();
                while (waiting.hasNext()) {
                    writer.write("WAIT" + DELIMITER + a.getId() + DELIMITER
                            + encode(waiting.next()));
                    writer.newLine();
                }

                for (Visitor v : a.getHistory()) {
                    writer.write("HIST" + DELIMITER + a.getId() + DELIMITER
                            + encode(v));
                    writer.newLine();
                }
            }
            System.out.println("Park saved to " + fileName + ".");
            return true;
        } catch (IOException e) {
            System.out.println("Failed to save park: " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads the park's state from the given file into a fresh park.
     *
     * @param fileName the source file path
     * @return the restored park, or {@code null} if the file could not be read
     */
    public static Park load(String fileName) {
        Park park = new Park();
        int badLines = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!processLine(park, line)) {
                    badLines++;
                    System.out.println("Skipped malformed line " + lineNumber + ": " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Failed to load park: " + e.getMessage());
            return null;
        }

        System.out.println("Park restored from " + fileName + " ("
                + badLines + " malformed line(s) skipped).");
        return park;
    }

    /**
     * Processes a single record line, dispatching on its type.
     *
     * @param park the park being built
     * @param line the raw line to process
     * @return {@code true} if the line was valid, {@code false} otherwise
     */
    private static boolean processLine(Park park, String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length == 0) {
            return false;
        }
        switch (parts[0]) {
            case "ATTR":
                return processAttr(park, parts);
            case "OP":
                return processOp(park, parts);
            case "WAIT":
                return processWait(park, parts);
            case "HIST":
                return processHist(park, parts);
            default:
                return false;
        }
    }

    private static boolean processAttr(Park park, String[] parts) {
        if (parts.length < 6) {
            return false;
        }
        try {
            String id = parts[1];
            String type = parts[2];
            String name = parts[3];
            int capacity = Integer.parseInt(parts[4]);
            int cycles = Integer.parseInt(parts[5]);

            Attraction attraction;
            if ("RIDE".equals(type)) {
                attraction = new Ride(id, name, capacity);
            } else if ("SHOW".equals(type)) {
                attraction = new Show(id, name, capacity);
            } else {
                return false;
            }

            // Rebuild the stored cycle count so reporting matches the saved state.
            for (int i = 0; i < cycles; i++) {
                attraction.rebuildCycleCount();
            }
            park.register(attraction);
            return true;
        } catch (IllegalArgumentException e) {
            // A malformed value (bad number, invalid ID, negative capacity,
            // etc.) marks this line as corrupt; the caller skips it and keeps
            // the rest of the park's data.
            return false;
        }
    }

    private static boolean processOp(Park park, String[] parts) {
        if (parts.length < 3) {
            return false;
        }
        Attraction a = park.findByIdQuietly(parts[1]);
        if (a == null) {
            return false;
        }
        // The operator is re-created with placeholder details; the park only
        // needs its identity for the demonstration of restoration.
        a.assignOperator(new Staff(parts[2], "Operator-" + parts[2], 30));
        return true;
    }

    private static boolean processWait(Park park, String[] parts) {
        if (parts.length < 7) {
            return false;
        }
        Attraction a = park.findByIdQuietly(parts[1]);
        if (a == null) {
            return false;
        }
        Visitor v = decode(parts);
        if (v == null) {
            return false;
        }
        a.joinLine(v);
        return true;
    }

    private static boolean processHist(Park park, String[] parts) {
        if (parts.length < 7) {
            return false;
        }
        Attraction a = park.findByIdQuietly(parts[1]);
        if (a == null) {
            return false;
        }
        Visitor v = decode(parts);
        if (v == null) {
            return false;
        }
        a.recordVisit(v);
        return true;
    }

    /**
     * Encodes a visitor as a comma-separated sequence of fields.
     */
    private static String encode(Visitor v) {
        return v.getId() + DELIMITER + v.getName() + DELIMITER + v.getAge()
                + DELIMITER + v.getLoyaltyTier() + DELIMITER + v.getTicketType();
    }

    /**
     * Decodes the visitor fields beginning at index 2 of a record.
     */
    private static Visitor decode(String[] parts) {
        try {
            String vid = parts[2];
            String name = parts[3];
            int age = Integer.parseInt(parts[4]);
            String loyalty = parts[5];
            String ticket = parts[6];
            return new Visitor(vid, name, age, loyalty, ticket);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
