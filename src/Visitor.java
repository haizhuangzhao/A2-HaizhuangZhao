/**
 * Represents a visitor who queues for and takes part in the park's
 * attractions.
 *
 * <p>Beyond the shared person details, a visitor records a loyalty tier and a
 * ticket type. Visitors implement {@link Comparable} so they can be ordered
 * by age, which is required in Part 1 and used again in Part 4.</p>
 *
 * <p>Equality is defined by the visitor's numeric ID only: two
 * {@code Visitor} objects with the same ID are treated as the same person,
 * regardless of any other differing fields. This is what lets the park count
 * a visitor who attends several attractions only once, and lets the visit
 * history check whether a particular visitor already appears in it.</p>
 *
 * @author Haizhuang Zhao
 * @version 1.0
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** The loyalty tier of this visitor, e.g. "Gold". */
    private final String loyaltyTier;

    /** The ticket type held by this visitor, e.g. "Adult". */
    private final String ticketType;

    /**
     * Constructs a visitor with all details supplied.
     *
     * @param id          numeric identifier
     * @param name        display name
     * @param age         age in years
     * @param loyaltyTier loyalty tier; must be non-blank
     * @param ticketType  ticket type; must be non-blank
     */
    public Visitor(String id, String name, int age, String loyaltyTier, String ticketType) {
        super(id, name, age);
        if (loyaltyTier == null || loyaltyTier.trim().isEmpty()) {
            throw new IllegalArgumentException("Loyalty tier must not be blank.");
        }
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("Ticket type must not be blank.");
        }
        this.loyaltyTier = loyaltyTier.trim();
        this.ticketType = ticketType.trim();
    }

    /**
     * Constructs a visitor with a sensible default ticket type. Useful when
     * the caller only knows the basic details.
     *
     * @param id   numeric identifier
     * @param name display name
     * @param age  age in years
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Standard", "Adult");
    }

    /**
     * Returns this visitor's loyalty tier.
     *
     * @return the loyalty tier
     */
    public String getLoyaltyTier() {
        return loyaltyTier;
    }

    /**
     * Returns this visitor's ticket type.
     *
     * @return the ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders visitors by age in ascending order. Visitors of equal age are
     * then ordered by ID so that the ordering is stable and total.
     *
     * @param other the visitor to compare against
     * @return a negative, zero, or positive value as this visitor is younger
     *         than, equal in age to, or older than {@code other}
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(this.getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return this.getId().compareTo(other.getId());
    }

    /**
     * Compares this visitor to another object for equality based on ID only.
     *
     * @param obj the object to compare against
     * @return {@code true} if {@code obj} is a {@code Visitor} with the same ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Visitor)) {
            return false;
        }
        Visitor other = (Visitor) obj;
        return this.getId().equals(other.getId());
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}, based on
     * the visitor's ID.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    /**
     * Returns a readable, single-line description of this visitor, including
     * their loyalty tier and ticket type.
     *
     * @return a human-readable summary
     */
    @Override
    public String toString() {
        return super.toString()
                + ", loyalty=" + loyaltyTier
                + ", ticket=" + ticketType + "]";
    }
}
