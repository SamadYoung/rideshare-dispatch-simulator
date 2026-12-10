/**
 * Represents an event indicating that a driver's ride has finished.
 *
 * This event stores the driver who completed the ride and
 * the ride request associated with that completed ride.
 */
public class RideFinishedEvent extends Event {

    /** Driver who completed the ride. */
    private final Driver driver;

    /** Ride request associated with the completed ride. */
    private final RideRequest rideRequest;

    /**
     * Creates a ride-finished event at the specified time.
     *
     * @param time simulation time when the ride finishes
     * @param driver driver who completed the ride
     * @param rideRequest ride request associated with the completed ride
     */
    public RideFinishedEvent(double time, Driver driver, RideRequest rideRequest) {
        super(time);
        this.driver = driver;
        this.rideRequest = rideRequest;
    }

    /**
     * Returns the driver associated with this completed ride.
     *
     * @return driver who finished the ride
     */
    public Driver getDriver() {
        return driver;
    }

    /**
     * Returns the ride request associated with this event.
     *
     * @return completed ride request
     */
    public RideRequest getRideRequest() {
        return rideRequest;
    }
}
