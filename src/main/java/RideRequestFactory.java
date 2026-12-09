import java.util.Random;

public final class RideRequestFactory {
    private static final double MAX_REQUEST_TIME = 60;
    private static final double MIN_DISTANCE = 1;
    private static final double MAX_DISTANCE = 20;

    private RideRequestFactory() { }

    public static RideRequest createRandom(int customerNumber, Random random) {
        double requestTime = random.nextDouble(MAX_REQUEST_TIME);
        double distance = random.nextDouble(MAX_DISTANCE - MIN_DISTANCE) + MIN_DISTANCE;
        RideType[] types = RideType.values();
        RideType type = types[random.nextInt(types.length)];
        return new RideRequest("Customer " + customerNumber, "Start", "End",
                distance, requestTime, type);
    }
}
