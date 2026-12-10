/**
 * Represents a driver in the rideshare dispatch simulation.
 * Each driver has a unique ID and keeps track of the number of
 * rides they have completed.
 */
public class Driver {
    /** Unique identifier assigned to the driver. */
    private final int driverId;

    /** Number of rides completed by this driver. */
    private int ridesCompleted;

    /**
     * Creates a driver with the specified ID.
     *
     * @param id unique identifier assigned to the driver
     */
    public Driver(int id) {
        this.driverId = id;
    }

    /**
     * Returns the driver's unique identifier.
     *
     * @return the driver's ID
     */
    public int getDriverId() {
        return driverId;
    }

    /**
     * Returns the total number of rides completed by this driver.
     *
     * @return number of completed rides
     */
    public int getRidesCompleted() {
        return ridesCompleted;
    }

    /**
     * Increments the number of completed rides by one.
     */
    public void finishRide(){
        ridesCompleted++;
    }

    /**
     * Returns a string representation of the driver,
     * including their ID and number of completed rides.
     *
     * @return formatted driver information
     */
    @Override
    public String toString(){
        return "Driver " + driverId + " | Rides completed: " + ridesCompleted;
    }
}
