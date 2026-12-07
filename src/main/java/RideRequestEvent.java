public class RideRequestEvent extends Event {
    private final RideRequest request;

    public RideRequestEvent( RideRequest request) {
        super(request.getRequestTimestamp());
        this.request = request;
    }

    public RideRequest getRequest() {
        return request;
    }
}
