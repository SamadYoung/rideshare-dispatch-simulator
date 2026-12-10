import java.util.Comparator;

/**
 * Provides predefined sorting strategies for ride requests.
 * These strategies determine the order in which waiting ride requests
 * are selected by the dispatch simulator.
 */
public final class DispatchStrategies {
    private DispatchStrategies() { }

    /**
     * Private constructor prevents objects of this utility class
     * from being created.
     */
    public static final Comparator<RideRequest> RIDE_TYPE_FIRST =
            Comparator.comparing(RideRequest::getRideType)
                    .thenComparingDouble(RideRequest::getDistance)
                    .thenComparingDouble(RideRequest::getRequestTimestamp);

    /**
     * Comparator that prioritizes ride requests by ride type first,
     * then by shortest distance, and finally by earliest request time.
     */
    public static final Comparator<RideRequest> SHORTEST_RIDE_FIRST =
            Comparator.comparingDouble(RideRequest::getDistance)
                    .thenComparingDouble(RideRequest::getRequestTimestamp);
}
