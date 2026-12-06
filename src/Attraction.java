import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;

/**
 * The shared foundation for every kind of attraction (a ride or a show).
 *
 * <p>Every attraction shares the same core machinery: an identifier, a name,
 * a waiting line, a record of visitors already served, an operator, and the
 * ability to serve a batch of visitors in a cycle. All of that state and
 * behaviour is written once, here, so that each concrete kind only has to
 * supply the one thing that differs - the rule for whether a cycle may run
 * (see {@link #canRunCycle()}).</p>
 *
 * <p>This class is <em>abstract</em> so that nobody can create a "generic
 * attraction" that is neither a ride nor a show.</p>
 *
 * @author Haizhuang Zhao
 * @version 1.0
 */
public abstract class Attraction implements Inspectable {

    /** The unique identifier of this attraction. */
    private final String id;

    /** The display name of this attraction. */
    private final String name;

    /** The maximum number of visitors served in a single cycle. */
    private final int capacity;

    /**
     * The visitors currently waiting, preserved in the exact order they
     * joined (first-in, first-out).
     */
    private final Queue<Visitor> waitingLine;

    /**
     * The visitors this attraction has served. A visitor may legitimately
     * appear more than once if they were served on several cycles.
     */
    private final List<Visitor> history;

    /** The staff member currently operating this attraction, or {@code null}. */
    private Staff operator;

    /** The number of cycles this attraction has run during the day. */
    private int cyclesRun;

    /** Whether this attraction is currently closed (for example during an inspection). */
    private boolean closed;

    /** The result of the most recent inspection, or {@code null} if never inspected. */
    private Boolean inspectionResult;

    /**
     * Constructs an attraction.
     *
     * @param id       unique identifier; must be digits only
     * @param name     display name; must be non-blank
     * @param capacity maximum visitors per cycle; must be positive
     */
    protected Attraction(String id, String name, int capacity) {
        if (id == null || !id.matches("[0-9]+")) {
            throw new IllegalArgumentException("Attraction ID must contain digits only: " + id);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name must not be blank.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive: " + capacity);
        }
        this.id = id;
        this.name = name.trim();
        this.capacity = capacity;
        this.waitingLine = new ArrayDeque<>();
        this.history = new ArrayList<>();
        this.operator = null;
        this.cyclesRun = 0;
        this.closed = false;
        this.inspectionResult = null;
    }

    /**
     * Returns this attraction's unique identifier.
     *
     * @return the identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns this attraction's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the maximum number of visitors served in a single cycle.
     *
     * @return the capacity
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Returns the number of cycles this attraction has run.
     *
     * @return the cycle count
     */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Increments the cycle counter by one. This is used when restoring state
     * from storage, so that a loaded attraction reports the same cycle count
     * it had when it was saved, without actually running a cycle.
     */
    public void rebuildCycleCount() {
        cyclesRun++;
    }

    /**
     * Assigns the given staff member as this attraction's operator.
     *
     * @param staff the operator to assign
     */
    public void assignOperator(Staff staff) {
        this.operator = staff;
        System.out.println(staff.getName() + " is now operating " + this);
    }

    /**
     * Removes this attraction's operator.
     */
    public void removeOperator() {
        if (operator != null) {
            System.out.println(operator.getName() + " is no longer operating " + this);
        }
        this.operator = null;
    }

    /**
     * Returns this attraction's operator, or {@code null} if none.
     *
     * @return the operator
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Adds a visitor to the back of the waiting line.
     *
     * @param visitor the visitor to add
     */
    public void joinLine(Visitor visitor) {
        waitingLine.add(visitor);
        System.out.println(visitor.getName() + " joined the line for " + name
                + " (" + waitingLine.size() + " waiting).");
    }

    /**
     * Removes and returns the visitor at the front of the waiting line - the
     * next to be served.
     *
     * @return the next visitor, or {@code null} if the line is empty
     */
    public Visitor serveNext() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("Cannot serve " + name + ": the line is empty.");
        } else {
            System.out.println(next.getName() + " is next to be served at " + name + ".");
        }
        return next;
    }

    /**
     * Displays all visitors currently waiting, in the order they joined.
     */
    public void displayLine() {
        System.out.println("Waiting line for " + name + " (" + waitingLine.size() + "):");
        if (waitingLine.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        for (Visitor v : waitingLine) {
            System.out.println("  " + v);
        }
    }

    /**
     * Records a visitor in this attraction's served history.
     *
     * @param visitor the visitor who was served
     */
    public void recordVisit(Visitor visitor) {
        history.add(visitor);
        System.out.println(visitor.getName() + " recorded as served at " + name + ".");
    }

    /**
     * Checks whether the given visitor already appears in the history.
     *
     * @param visitor the visitor to look for
     * @return {@code true} if an equal visitor is present
     */
    public boolean hasServed(Visitor visitor) {
        return history.contains(visitor);
    }

    /**
     * Returns the number of visitors recorded in the history.
     *
     * @return the history size
     */
    public int historySize() {
        return history.size();
    }

    /**
     * Displays the served history in the order visitors were served.
     */
    public void displayHistory() {
        System.out.println("Served history for " + name + " (" + history.size() + "):");
        if (history.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (Visitor v : history) {
            System.out.println("  " + v);
        }
    }

    /**
     * Displays the served history ordered by visitor age (ascending).
     */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        sorted.sort(Comparator.naturalOrder());
        System.out.println("Served history for " + name + " ordered by age:");
        if (sorted.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (Visitor v : sorted) {
            System.out.println("  " + v);
        }
    }

    /**
     * Displays the served history ordered by name, with age used as the
     * tie-breaker for visitors sharing the same name.
     */
    public void displayHistoryByNameThenAge() {
        Comparator<Visitor> byNameThenAge = Comparator
                .comparing(Visitor::getName)
                .thenComparingInt(Visitor::getAge)
                .thenComparing(Visitor::getId);
        List<Visitor> sorted = new ArrayList<>(history);
        sorted.sort(byNameThenAge);
        System.out.println("Served history for " + name + " ordered by name then age:");
        if (sorted.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (Visitor v : sorted) {
            System.out.println("  " + v);
        }
    }

    /**
     * Returns an iterator over the waiting line, used by the park when saving
     * state.
     *
     * @return an iterator over the waiting visitors
     */
    public Iterator<Visitor> waitingIterator() {
        return waitingLine.iterator();
    }

    /**
     * Returns an unmodifiable copy of the served history, used by the park.
     *
     * @return the history as a list
     */
    public List<Visitor> getHistory() {
        return new ArrayList<>(history);
    }

    /**
     * Returns the number of visitors currently waiting.
     *
     * @return the waiting line size
     */
    public int waitingCount() {
        return waitingLine.size();
    }

    /**
     * Decides whether a cycle may run for this specific kind of attraction.
     * This is the one piece of behaviour that differs between a ride and a
     * show.
     *
     * @return {@code true} if a cycle may run
     */
    protected abstract boolean canRunCycle();

    /**
     * Runs a single cycle if permitted. The number of visitors taken from the
     * front of the line (up to {@link #capacity}) is moved into the history,
     * and the cycle counter is incremented. If the cycle may not run, the
     * reason is printed and nothing changes.
     *
     * @return the number of visitors served in this cycle (0 for a cycle that
     *         ran to an empty house), or -1 if the cycle did not run
     */
    public int runCycle() {
        if (closed) {
            System.out.println(name + " refuses to run: it is closed for inspection.");
            return -1;
        }
        if (operator == null) {
            System.out.println(name + " refuses to run: no operator assigned.");
            return -1;
        }
        if (!canRunCycle()) {
            return -1;
        }

        int served = 0;
        while (served < capacity && !waitingLine.isEmpty()) {
            Visitor v = waitingLine.poll();
            history.add(v);
            System.out.println("  " + v.getName() + " is served by " + name + ".");
            served++;
        }

        cyclesRun++;
        if (served == 0) {
            System.out.println(name + " ran a cycle to an empty house (" + cyclesRun
                    + " cycle(s) total).");
        } else {
            System.out.println(name + " completed a cycle serving " + served
                    + " visitor(s) (" + cyclesRun + " cycle(s) total).");
        }
        return served;
    }

    /**
     * Returns a readable, single-line description of this attraction.
     *
     * @return a human-readable summary
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + " [id=" + id + ", name=" + name
                + ", capacity=" + capacity + ", cycles=" + cyclesRun + "]";
    }

    // ---- Inspectable implementation ----

    @Override
    public void close() {
        closed = true;
        System.out.println(name + " is closed for inspection.");
    }

    @Override
    public void open() {
        closed = false;
        System.out.println(name + " is open again.");
    }

    @Override
    public void setInspectionResult(boolean passed) {
        this.inspectionResult = passed;
    }

    @Override
    public boolean isClosed() {
        return closed;
    }

    @Override
    public Boolean getInspectionResult() {
        return inspectionResult;
    }
}
