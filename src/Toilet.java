/**
 * A toilet - a park facility that must be inspected for safety, but is
 * <em>not</em> an attraction. It shares no common ancestor with a
 * {@link Ride}; the only thing it has in common is that it can be inspected,
 * which is why it implements {@link Inspectable} directly.
 *
 * <p>This class demonstrates the value of an interface: a single
 * {@link Staff#performInspection(Inspectable, boolean)} method can inspect a
 * ride, a toilet, or any future inspectable facility such as a car park or a
 * first-aid station, without those types sharing a superclass.</p>
 *
 * @author Haizhuang Zhao
 * @version 1.0
 */
public class Toilet implements Inspectable {

    /** The unique identifier of this toilet. */
    private final String id;

    /** The display label of this toilet, e.g. "Toilet (North)". */
    private final String name;

    /** Whether this toilet is currently closed. */
    private boolean closed;

    /** The result of the most recent inspection, or {@code null}. */
    private Boolean inspectionResult;

    /**
     * Constructs a toilet.
     *
     * @param id   unique identifier; must be digits only
     * @param name display label; must be non-blank
     */
    public Toilet(String id, String name) {
        if (id == null || !id.matches("[0-9]+")) {
            throw new IllegalArgumentException("Toilet ID must contain digits only: " + id);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Toilet name must not be blank.");
        }
        this.id = id;
        this.name = name.trim();
        this.closed = false;
        this.inspectionResult = null;
    }

    /**
     * Returns this toilet's identifier.
     *
     * @return the identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns this toilet's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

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

    /**
     * Returns a readable, single-line description of this toilet.
     *
     * @return a human-readable summary
     */
    @Override
    public String toString() {
        return "Toilet [id=" + id + ", name=" + name + ", closed=" + closed + "]";
    }
}
