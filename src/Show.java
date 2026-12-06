/**
 * A show - an attraction that runs a cycle whether or not anyone is waiting.
 * A performance goes ahead even to an empty house, and an empty performance
 * still counts as a cycle.
 *
 * <p>A show consists of performers on a stage and does not need to be
 * inspected for technical reasons, so - unlike a {@link Ride} - it does not
 * need a technical inspection. It still inherits the basic inspectable
 * behaviour from {@link Attraction}, but the park does not call it.</p>
 *
 * @author Haizhuang Zhao
 * @version 1.0
 */
public class Show extends Attraction {

    /**
     * Constructs a show.
     *
     * @param id       unique identifier
     * @param name     display name
     * @param capacity maximum visitors per performance
     */
    public Show(String id, String name, int capacity) {
        super(id, name, capacity);
    }

    /**
     * A show may run a cycle regardless of whether anyone is waiting, as long
     * as an operator is assigned (checked in {@link Attraction#runCycle()}).
     *
     * @return always {@code true}
     */
    @Override
    protected boolean canRunCycle() {
        return true;
    }
}
