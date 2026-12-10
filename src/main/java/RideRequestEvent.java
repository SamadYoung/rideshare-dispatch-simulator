/**
 * Represents an event indicating that a customer has requested a ride.
 *
 * This event stores the ride request and uses its request timestamp
 * as the event's scheduled simulation time.
 */
public class RideRequestEvent extends Event {

    /** Ride request associated with this event. */
    private final RideRequest request;

    /**
     * Creates a ride request event using the timestamp
     * associated with the specified ride request.
     *
     * @param request ride request associated with this event
     */
    public RideRequestEvent( RideRequest request) {
        super(request.getRequestTimestamp());
        this.request = request;
    }

    /**
     * Returns the ride request associated with this event.
     *
     * @return ride request
     */
    public RideRequest getRequest() {
        return request;
    }
}
