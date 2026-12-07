public class RideFinishedEvent extends Event {

    private final Driver driver;
    private final RideRequest rideRequest;

    public RideFinishedEvent(double time, Driver driver, RideRequest rideRequest) {
        super(time);
        this.driver = driver;
        this.rideRequest = rideRequest;
    }

    public Driver getDriver() {
        return driver;
    }

    public RideRequest getRideRequest() {
        return rideRequest;
    }
}
