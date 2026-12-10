/**
 * Represents a customer's request for a ride in the rideshare
 * dispatch simulation.
 *
 * Each request stores customer information, pickup and destination
 * locations, ride distance, request time, and ride type.
 *
 * Ride requests can be compared based on ride type, distance,
 * and request timestamp.
 */
public class RideRequest implements Comparable<RideRequest> {

    /** Assumed average driving speed in miles per hour. */
    private static final double AVERAGE_SPEED_MPH = 60;

    /** Number of minutes in one hour. */
    private static final double MINUTES_PER_HOUR = 60;

    /** Name of the customer requesting the ride. */
    private final String customerName;

    /** Starting location of the ride. */
    private final String startingLocation;

    /** Destination requested by the customer. */
    private final String desiredDestination;

    /** Total distance of the requested ride in miles. */
    private final double distance;

    /** Simulation time when the customer requested the ride. */
    private final double requestTimestamp;

    /** Type of ride requested by the customer. */
    private final RideType rideType;

    /**
     * Creates a ride request with the specified customer and ride details.
     *
     * @param customerName name of the customer
     * @param startingLocation pickup location of the customer
     * @param desiredDestination destination of the ride
     * @param distance distance of the ride in miles
     * @param requestTimestamp simulation time when the request was made
     * @param rideType type of ride requested
     */
    public RideRequest(String customerName, String startingLocation, String desiredDestination,
                       double distance, double requestTimestamp, RideType rideType) {
        this.customerName = customerName;
        this.startingLocation = startingLocation;
        this.desiredDestination = desiredDestination;
        this.distance = distance;
        this.requestTimestamp = requestTimestamp;
        this.rideType = rideType;
    }

    /**
     * Returns the name of the customer requesting the ride.
     *
     * @return customer name
     */
    public String getCustomerName() {
        return customerName;
    }

    /**
     * Returns the pickup location of the customer.
     *
     * @return starting location
     */
    public String getStartingLocation() {
        return startingLocation;
    }

    /**
     * Returns the destination requested by the customer.
     *
     * @return desired destination
     */
    public String getDesiredDestination() {
        return desiredDestination;
    }

    /**
     * Returns the total distance of the requested ride.
     *
     * @return ride distance in miles
     */
    public double getDistance() {
        return distance;
    }

    /**
     * Returns the simulation time when the ride was requested.
     *
     * @return request timestamp
     */
    public double getRequestTimestamp() {
        return requestTimestamp;
    }

    /**
     * Returns the type of ride requested by the customer.
     *
     * @return requested ride type
     */
    public RideType getRideType() {
        return rideType;
    }

    /**
     * Calculates the estimated ride duration using the assumed
     * average driving speed.
     *
     * @return estimated ride duration in minutes
     */
    public double getDurationMinutes(){
        double hours = getDistance()/AVERAGE_SPEED_MPH;
        return hours * MINUTES_PER_HOUR;
    }

    /**
     * Returns a string representation of the ride request,
     * including the customer, ride type, distance, and request time.
     *
     * @return formatted ride request information
     */
    @Override
    public String toString(){
        return customerName + " | " + rideType + " | " + distance + " mi | t=" +
                requestTimestamp;
    }

    /**
     * Compares this ride request with another ride request.
     *
     * Requests are ordered by ride type first, then by distance,
     * and finally by request timestamp.
     *
     * @param other ride request to compare against
     * @return a negative value if this request has higher priority,
     *         zero if both requests have equal comparison values,
     *         or a positive value if the other request has higher priority
     */
    @Override
    public int compareTo(RideRequest other){
        //Rule 1: Compares all rides
        int rideComparsion =
                this.rideType.compareTo(other.rideType);
        if (rideComparsion != 0){
            return rideComparsion;
        }
        //Rule 2: Compare the customers distance from the driver
        int customerDistanceComparsion =
                Double.compare(this.distance,other.distance);
        if (customerDistanceComparsion != 0){
            return customerDistanceComparsion;
        }
        //Rule 3: Compare the customers request times
        return Double.compare(this.requestTimestamp, other.requestTimestamp);
    }
}
