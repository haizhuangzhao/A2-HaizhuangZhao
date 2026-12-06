import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages the whole collection of attractions in the theme park.
 *
 * <p>Attractions are stored in a {@link HashMap} keyed by identifier, which
 * gives constant-time lookup by ID - the park never has to scan through every
 * attraction to find one. A {@link HashSet} of visitors is used to count
 * distinct visitors across the whole day: because {@link Visitor} defines
 * equality by ID, the same person admitted to several attractions is only
 * ever counted once.</p>
 *
 * @author Haizhuang Zhao
 * @version 1.0
 */
public class Park {

    /** The attractions in the park, keyed by their unique identifier. */
    private final Map<String, Attraction> attractions;

    /** A park-wide tally of visitors served, updated concurrently. */
    private final AtomicInteger totalServed;

    /**
     * Constructs an empty park.
     */
    public Park() {
        this.attractions = new HashMap<>();
        this.totalServed = new AtomicInteger(0);
    }

    /**
     * Registers an attraction with the park.
     *
     * @param attraction the attraction to register
     */
    public void register(Attraction attraction) {
        attractions.put(attraction.getId(), attraction);
        System.out.println("Registered " + attraction + " in the park.");
    }

    /**
     * Retrieves an attraction directly by its identifier.
     *
     * @param id the identifier to look up
     * @return the matching attraction, or {@code null} if none exists
     */
    public Attraction findById(String id) {
        Attraction found = attractions.get(id);
        if (found == null) {
            System.out.println("No attraction found with id " + id + ".");
        } else {
            System.out.println("Found attraction by id " + id + ": " + found);
        }
        return found;
    }

    /**
     * Retrieves an attraction by its identifier without printing anything.
     * Used internally when restoring state, where a message per lookup would
     * flood the console.
     *
     * @param id the identifier to look up
     * @return the matching attraction, or {@code null} if none exists
     */
    public Attraction findByIdQuietly(String id) {
        return attractions.get(id);
    }

    /**
     * Reports, for each attraction, how many "seats" it has served so far.
     * A visitor attending the same attraction multiple times counts as
     * multiple seats.
     */
    public void reportSeatCounts() {
        System.out.println("Seats served per attraction:");
        for (Attraction a : attractions.values()) {
            System.out.println("  " + a.getName() + ": " + a.historySize() + " seat(s).");
        }
    }

    /**
     * Reports the number of distinct visitors admitted across the whole park.
     * The same visitor attending more than once is only ever counted once.
     *
     * @return the count of distinct visitors
     */
    public int countDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction a : attractions.values()) {
            distinct.addAll(a.getHistory());
        }
        System.out.println("Distinct visitors across the park: " + distinct.size() + ".");
        return distinct.size();
    }

    /**
     * Returns the park-wide tally of visitors served.
     *
     * @return the total number of visitors served
     */
    public int getTotalServed() {
        return totalServed.get();
    }

    /**
     * Atomically adds {@code n} visitors to the park-wide tally. Attractions
     * call this as they complete a cycle, and because the underlying counter
     * is atomic, the final count stays correct even when many attractions
     * update it at the same time.
     *
     * @param n the number of visitors to add (must be non-negative)
     */
    public void recordServed(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Cannot record a negative count: " + n);
        }
        totalServed.addAndGet(n);
    }

    /**
     * Returns all attractions in the park.
     *
     * @return a collection of attractions
     */
    public Collection<Attraction> getAttractions() {
        return attractions.values();
    }
}
