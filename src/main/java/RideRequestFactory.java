import java.util.Random;

/**
 * Factory class responsible for creating randomly generated ride requests.
 *
 * It generates random request timestamps, ride distances,
 * and ride types for use in the rideshare dispatch simulation.
 */
public final class RideRequestFactory {

    /** Maximum simulation time for generating a ride request. */
    private static final double MAX_REQUEST_TIME = 60;

    /** Minimum possible ride distance in miles. */
    private static final double MIN_DISTANCE = 1;

    /** Maximum possible ride distance in miles. */
    private static final double MAX_DISTANCE = 20;

    /**
     * Private constructor prevents objects of this utility class
     * from being created.
     */
    private RideRequestFactory() { }

    /**
     * Creates a randomly generated ride request for the specified customer.
     *
     * The request includes a random timestamp, distance, and ride type.
     *
     * @param customerNumber number used to identify the customer
     * @param random random number generator used to generate ride details
     * @return newly created randomly generated ride request
     */
    public static RideRequest createRandom(int customerNumber, Random random) {
        double requestTime = random.nextDouble(MAX_REQUEST_TIME);
        double distance = random.nextDouble(MAX_DISTANCE - MIN_DISTANCE) + MIN_DISTANCE;
        RideType[] types = RideType.values();
        RideType type = types[random.nextInt(types.length)];
        return new RideRequest("Customer " + customerNumber, "Start", "End",
                distance, requestTime, type);
    }
}
