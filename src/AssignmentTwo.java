import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Entry point that demonstrates the theme park attraction and visitor
 * management system. The {@code main} method is segmented into eight logical
 * parts, one per assessment requirement, so that each part can be followed
 * independently in the console output.
 *
 * <p>There is no user interface: every method that changes state prints a
 * clear message, so the entire simulation can be read from the console.</p>
 *
 * @author Haizhuang Zhao
 * @version 1.0
 */
public class AssignmentTwo {

    /**
     * Runs the full demonstration.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("  THEME PARK ATTRACTION & VISITOR SYSTEM");
        System.out.println("==========================================\n");

        part1People();
        part2Attractions();
        part3WaitingLine();
        part4History();
        part5Operate();
        part6Park();
        part7BackupRestore();
        part8Concurrent();
    }

    /**
     * Part 1 - modelling the park's people (Staff and Visitor).
     */
    private static void part1People() {
        System.out.println("--- Part 1: Modelling the park's people ---");

        Staff s1 = new Staff("1001", "Alice", 34, "Ride Operator", true);
        Staff s2 = new Staff("1002", "Bob", 28);
        Visitor v1 = new Visitor("2001", "Carol", 12, "Silver", "Child");
        Visitor v2 = new Visitor("2002", "Dave", 45, "Gold", "Adult");
        Visitor v3 = new Visitor("2003", "Eve", 30, "Standard", "Adult");

        System.out.println("Staff and visitors created:");
        System.out.println("  " + s1);
        System.out.println("  " + s2);
        System.out.println("  " + v1);
        System.out.println("  " + v2);
        System.out.println("  " + v3);

        List<Visitor> visitors = new ArrayList<>(Arrays.asList(v2, v1, v3));
        Collections.sort(visitors);
        System.out.println("Visitors ordered by age (ascending):");
        for (Visitor v : visitors) {
            System.out.println("  " + v.getName() + " (age " + v.getAge() + ")");
        }

        // Demonstrate equality by ID: two objects with the same ID are the same person.
        Visitor samePerson = new Visitor("2001", "Carol Smith", 13, "Gold", "Adult");
        System.out.println("Visitor 2001 equals a different object with the same ID? "
                + v1.equals(samePerson));
        System.out.println();
    }

    /**
     * Part 2 - modelling the park's attractions and inspection.
     */
    private static void part2Attractions() {
        System.out.println("--- Part 2: Modelling the park's attractions ---");

        Ride rollerCoaster = new Ride("3001", "Thunder Coaster", 4);
        Show liveShow = new Show("4001", "Magic Show", 20);
        Toilet toilet = new Toilet("5001", "Toilet (North Gate)");

        System.out.println("Created:");
        System.out.println("  " + rollerCoaster);
        System.out.println("  " + liveShow);
        System.out.println("  " + toilet);

        Staff inspector = new Staff("1001", "Alice", 34, "Safety Inspector", true);
        rollerCoaster.assignOperator(inspector);
        rollerCoaster.removeOperator();

        inspector.performInspection(rollerCoaster, true);
        System.out.println("Ride closed during inspection? " + rollerCoaster.isClosed()
                + " (inspection already reopened it)");
        System.out.println("Ride inspection result: " + rollerCoaster.getInspectionResult());

        inspector.performInspection(toilet, false);
        System.out.println("Toilet inspection result: " + toilet.getInspectionResult());
        System.out.println();
    }

    /**
     * Part 3 - the waiting line (FIFO queue).
     */
    private static void part3WaitingLine() {
        System.out.println("--- Part 3: The waiting line ---");

        Ride ride = new Ride("3001", "Thunder Coaster", 4);
        ride.joinLine(new Visitor("2001", "Carol", 12, "Silver", "Child"));
        ride.joinLine(new Visitor("2002", "Dave", 45, "Gold", "Adult"));
        ride.joinLine(new Visitor("2003", "Eve", 30, "Standard", "Adult"));

        ride.displayLine();
        ride.serveNext();
        ride.displayLine();
        System.out.println();
    }

    /**
     * Part 4 - the visit history (list with two orderings).
     */
    private static void part4History() {
        System.out.println("--- Part 4: The visit history ---");

        Ride ride = new Ride("3001", "Thunder Coaster", 4);
        Visitor carol = new Visitor("2001", "Carol", 12, "Silver", "Child");
        Visitor dave = new Visitor("2002", "Dave", 45, "Gold", "Adult");
        Visitor eve = new Visitor("2003", "Eve", 30, "Standard", "Adult");
        Visitor adam = new Visitor("2004", "Adam", 30, "Standard", "Adult");

        ride.recordVisit(carol);
        ride.recordVisit(dave);
        ride.recordVisit(eve);
        ride.recordVisit(adam);

        System.out.println("Has Dave been served? " + ride.hasServed(dave));
        System.out.println("History size: " + ride.historySize());

        ride.displayHistory();
        ride.displayHistoryByAge();
        ride.displayHistoryByNameThenAge();
        System.out.println();
    }

    /**
     * Part 5 - operating an attraction (running cycles).
     */
    private static void part5Operate() {
        System.out.println("--- Part 5: Operating an attraction ---");

        Staff op = new Staff("1001", "Alice", 34, "Ride Operator", true);

        Ride ride = new Ride("3001", "Thunder Coaster", 3);
        ride.joinLine(new Visitor("2001", "Carol", 12));
        ride.joinLine(new Visitor("2002", "Dave", 45));
        ride.joinLine(new Visitor("2003", "Eve", 30));
        ride.joinLine(new Visitor("2004", "Adam", 30));
        ride.joinLine(new Visitor("2005", "Fay", 22));

        // Refuse: no operator.
        ride.runCycle();

        ride.assignOperator(op);
        System.out.println("Before first cycle: waiting=" + ride.waitingCount()
                + ", history=" + ride.historySize() + ", cycles=" + ride.getCyclesRun());
        ride.runCycle();
        System.out.println("After first cycle: waiting=" + ride.waitingCount()
                + ", history=" + ride.historySize() + ", cycles=" + ride.getCyclesRun());

        // Refuse: closed for inspection.
        ride.close();
        ride.runCycle();
        ride.open();

        // Ride correctly refuses when empty.
        Ride emptyRide = new Ride("3002", "Merry-Go-Round", 2);
        emptyRide.assignOperator(op);
        emptyRide.runCycle();

        // Show goes ahead to an empty house.
        Show show = new Show("4001", "Magic Show", 20);
        show.assignOperator(op);
        show.runCycle();
        System.out.println("Show ran " + show.getCyclesRun() + " cycle(s) to an empty house.");
        System.out.println();
    }

    /**
     * Part 6 - managing the park (lookup, seat counts, distinct visitors).
     */
    private static void part6Park() {
        System.out.println("--- Part 6: Managing the park ---");

        Park park = new Park();
        park.register(new Ride("3001", "Thunder Coaster", 3));
        park.register(new Show("4001", "Magic Show", 20));

        Staff op = new Staff("1001", "Alice", 34, "Ride Operator", true);
        Attraction ride = park.findById("3001");
        Attraction show = park.findById("4001");
        ride.assignOperator(op);
        show.assignOperator(op);

        Visitor carol = new Visitor("2001", "Carol", 12);
        Visitor dave = new Visitor("2002", "Dave", 45);
        ride.joinLine(carol);
        ride.joinLine(dave);
        ride.joinLine(carol); // same person waits twice (attends twice)
        ride.runCycle();
        ride.runCycle();
        show.joinLine(dave);
        show.runCycle();

        park.reportSeatCounts();
        park.countDistinctVisitors();
        System.out.println();
    }

    /**
     * Part 7 - backing up and restoring the park.
     */
    private static void part7BackupRestore() {
        System.out.println("--- Part 7: Backing up and restoring the park ---");

        Park original = new Park();
        original.register(new Ride("3001", "Thunder Coaster", 3));
        original.register(new Show("4001", "Magic Show", 20));

        Staff op = new Staff("1001", "Alice", 34, "Ride Operator", true);
        Attraction ride = original.findById("3001");
        ride.assignOperator(op);
        ride.joinLine(new Visitor("2001", "Carol", 12));
        ride.joinLine(new Visitor("2002", "Dave", 45));
        ride.runCycle();

        String file = "park-backup.txt";
        boolean saved = ParkIO.save(original, file);

        if (saved) {
            Park restored = ParkIO.load(file);
            if (restored != null) {
                Attraction restoredRide = restored.findById("3001");
                System.out.println("Restored ride details: " + restoredRide);
                System.out.println("Restored ride waiting: " + restoredRide.waitingCount());
                System.out.println("Restored ride history: " + restoredRide.historySize());
                System.out.println("Restored ride cycles: " + restoredRide.getCyclesRun());
            }
        }

        // Missing file.
        System.out.println("Attempting to load a missing file:");
        ParkIO.load("does-not-exist.txt");

        // Corrupted file: two valid attraction records mixed with malformed
        // lines. The reader must skip the bad lines and keep the valid data.
        writeCorruptedFile("park-backup-corrupted.txt");
        System.out.println("Attempting to load a file with malformed lines:");
        Park corrupted = ParkIO.load("park-backup-corrupted.txt");
        if (corrupted != null) {
            corrupted.reportSeatCounts();
            System.out.println("Attractions surviving a corrupted file: "
                    + corrupted.getAttractions().size());
        }
        System.out.println();
    }

    /**
     * Writes a small text file containing valid records mixed with malformed
     * lines, to demonstrate graceful recovery during restoration.
     *
     * @param fileName the file to write
     */
    private static void writeCorruptedFile(String fileName) {
        String[] lines = {
            "ATTR,3001,RIDE,Thunder Coaster,3,1",
            "ATTR,not-a-number,RIDE,Broken Coaster,3,0",   // malformed: bad capacity type
            "ATTR,4001,SHOW,Magic Show,20,0",
            "this line is complete garbage",                // malformed: unknown record
            "HIST,3001,2001,Carol,12,Silver,Child",
            "HIST,3001,2002,Dave,45,Gold,Adult"
        };
        try (java.io.BufferedWriter w = new java.io.BufferedWriter(
                new java.io.FileWriter(fileName))) {
            for (String line : lines) {
                w.write(line);
                w.newLine();
            }
        } catch (java.io.IOException e) {
            System.out.println("Failed to write corrupted file: " + e.getMessage());
        }
    }

    /**
     * Part 8 - running the park concurrently.
     */
    private static void part8Concurrent() {
        System.out.println("--- Part 8: Running the park concurrently ---");

        Park park = new Park();
        Ride ride = new Ride("3001", "Thunder Coaster", 2);
        Show show = new Show("4001", "Magic Show", 3);
        park.register(ride);
        park.register(show);

        Staff op = new Staff("1001", "Alice", 34, "Ride Operator", true);
        ride.assignOperator(op);
        show.assignOperator(op);

        for (int i = 0; i < 5; i++) {
            ride.joinLine(new Visitor("20" + (i + 1), "Visitor" + (i + 1), 20 + i));
        }
        for (int i = 0; i < 5; i++) {
            show.joinLine(new Visitor("21" + (i + 1), "Showgoer" + (i + 1), 30 + i));
        }

        // A shared tally maintained atomically as attractions run.
        java.util.concurrent.atomic.AtomicInteger total = park.getTotalServedCounter();

        Runnable rideTask = () -> {
            for (int i = 0; i < 3; i++) {
                int before = ride.historySize();
                ride.runCycle();
                int after = ride.historySize();
                total.addAndGet(after - before);
            }
        };
        Runnable showTask = () -> {
            for (int i = 0; i < 3; i++) {
                int before = show.historySize();
                show.runCycle();
                int after = show.historySize();
                total.addAndGet(after - before);
            }
        };

        ExecutorService pool = Executors.newFixedThreadPool(2);
        pool.submit(rideTask);
        pool.submit(showTask);
        pool.shutdown();
        try {
            pool.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            System.out.println("Interrupted while waiting for attractions to finish.");
            Thread.currentThread().interrupt();
        }

        System.out.println("Final park-wide total visitors served: " + total.get());
        System.out.println();
        System.out.println("=== Simulation complete ===");
    }
}
