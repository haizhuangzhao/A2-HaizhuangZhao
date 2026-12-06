/**
 * A ride - an attraction that only runs a cycle when there is someone to
 * serve. It does nothing when its line is empty.
 *
 * <p>A ride must be inspected for technical reasons, so it honours the
 * {@link Inspectable} contract (inherited through {@link Attraction}).</p>
 *
 * @author Haizhuang Zhao
 * @version 1.0
 */
public class Ride extends Attraction {

    /**
     * Constructs a ride.
     *
     * @param id       unique identifier
     * @param name     display name
     * @param capacity maximum visitors per cycle
     */
    public Ride(String id, String name, int capacity) {
        super(id, name, capacity);
    }

    /**
     * A ride may run a cycle only when at least one visitor is waiting.
     * Otherwise it reports that the line is empty and refuses to run.
     *
     * @return {@code true} if there is at least one visitor waiting
     */
    @Override
    protected boolean canRunCycle() {
        if (waitingCount() == 0) {
            System.out.println(getName() + " refuses to run: no one is waiting.");
            return false;
        }
        return true;
    }
}
