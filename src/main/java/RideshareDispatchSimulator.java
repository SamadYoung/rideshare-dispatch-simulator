import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class RideshareDispatchSimulator {
    private final PriorityQueue<Event> eventPriorityQueue = new PriorityQueue<>();
    private final PriorityQueue<RideRequest> waitingRequest = new PriorityQueue<>();
    private final ArrayDeque<Driver> availableDrivers = new ArrayDeque<>();
    private final List<Driver> drivers = new ArrayList<>();
    private double totalWaitTime;
    private int ridesStarted;

    public RideshareDispatchSimulator(int numberOfDrivers) {

        if (numberOfDrivers <= 0){
            throw new IllegalArgumentException("Must be 1 or more number of drivers");
        }
        for(int i = 1; i <= numberOfDrivers; i++){
            Driver driver = new Driver(i);
            availableDrivers.add(driver);
            drivers.add(driver);


        }
    }
}


