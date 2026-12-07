public class Driver {
    private final int driverId;
    private int ridesCompleted;

    public Driver(int id) {
        this.driverId = id;
    }

    public int getDriverId() {
        return driverId;
    }

    public int getRidesCompleted() {
        return ridesCompleted;
    }

    public void finishRide(){
        ridesCompleted++;
    }

    @Override
    public String toString(){
        return "Driver " + driverId + " | Rides completed: " + ridesCompleted;
    }
}
