public class RideRequest implements Comparable<RideRequest> {

    private static final double AVERAGE_SPEED_MPH = 60;
    private static final double MINUTES_PER_HOUR = 60;

    private final String customerName;
    private final String startingLocation;
    private final String desiredDestination;
    private final double distance;
    private final double requestTimestamp;
    private final RideType rideType;

    public RideRequest(String customerName, String startingLocation, String desiredDestination,
                       double distance, double requestTimestamp, RideType rideType) {
        this.customerName = customerName;
        this.startingLocation = startingLocation;
        this.desiredDestination = desiredDestination;
        this.distance = distance;
        this.requestTimestamp = requestTimestamp;
        this.rideType = rideType;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getStartingLocation() {
        return startingLocation;
    }

    public String getDesiredDestination() {
        return desiredDestination;
    }

    public double getDistance() {
        return distance;
    }

    public double getRequestTimestamp() {
        return requestTimestamp;
    }

    public RideType getRideType() {
        return rideType;
    }

    public double getDurationMinutes(){
        double hours = getDistance()/AVERAGE_SPEED_MPH;
        return hours * MINUTES_PER_HOUR;
    }

    @Override
    public String toString(){
        return customerName + " | " + rideType + " | " + distance + " mi | t=" +
                requestTimestamp;
    }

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
