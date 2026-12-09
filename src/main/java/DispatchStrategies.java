import java.util.Comparator;

public final class DispatchStrategies {
    private DispatchStrategies() { }

    public static final Comparator<RideRequest> RIDE_TYPE_FIRST =
            Comparator.comparing(RideRequest::getRideType)
                    .thenComparingDouble(RideRequest::getDistance)
                    .thenComparingDouble(RideRequest::getRequestTimestamp);

    public static final Comparator<RideRequest> SHORTEST_RIDE_FIRST =
            Comparator.comparingDouble(RideRequest::getDistance)
                    .thenComparingDouble(RideRequest::getRequestTimestamp);
}
