/**
 * A contract for anything in the park that can be inspected by a member of
 * staff for safety. This includes attractions such as rides, but also
 * facilities that are not attractions at all, such as toilets - and, in
 * future, car parks and first-aid stations.
 *
 * <p>Using an interface (rather than a shared superclass) lets otherwise
 * unrelated types - a {@code Ride} and a {@code Toilet} - honour the same
 * contract, so that a single {@link Staff#performInspection(Inspectable, boolean)}
 * method can inspect any of them.</p>
 *
 * <p>The contract captures only what <em>every</em> inspectable thing must be
 * able to do: close itself while inspected, record the outcome, report its
 * current status, and reopen afterwards. Anything specific to running an
 * attraction deliberately has no place here, because a toilet must also be
 * able to honour the same contract.</p>
 *
 * @author Haizhuang Zhao
 * @version 1.0
 */
public interface Inspectable {

    /**
     * Closes this object so it cannot be used while an inspection is underway.
     */
    void close();

    /**
     * Reopens this object after an inspection has finished.
     */
    void open();

    /**
     * Records the outcome of the most recent inspection.
     *
     * @param passed {@code true} if the inspection passed, {@code false} otherwise
     */
    void setInspectionResult(boolean passed);

    /**
     * Reports whether this object is currently closed (for example during an
     * inspection).
     *
     * @return {@code true} if closed
     */
    boolean isClosed();

    /**
     * Reports the outcome of the most recent inspection, or {@code null} if it
     * has not yet been inspected.
     *
     * @return {@code Boolean.TRUE}, {@code Boolean.FALSE}, or {@code null}
     */
    Boolean getInspectionResult();
}
