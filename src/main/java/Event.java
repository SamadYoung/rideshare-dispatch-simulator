/**
 * Represents an event that occurs at a specific time
 * within the rideshare dispatch simulation.
 *
 * This abstract class provides a common time value and allows
 * events to be compared based on when they occur.
 */
public abstract class Event implements Comparable<Event>{

    /** Simulation time at which this event occurs. */
    private final double time;

    /**
     * Creates an event scheduled for the specified simulation time.
     *
     * @param time simulation time when the event occurs
     */
    public Event(double time) {
        this.time = time;
    }

    /**
     * Returns the simulation time associated with this event.
     *
     * @return time when the event occurs
     */
    public double getTime() {
        return time;
    }

    /**
     * Compares this event with another event based on their
     * scheduled simulation times.
     *
     * @param other event to compare against
     * @return a negative value if this event occurs earlier,
     *         zero if both events occur at the same time,
     *         or a positive value if this event occurs later
     */
    @Override
    public int compareTo(Event other){
        return Double.compare(this.time, other.time);
    }
}
