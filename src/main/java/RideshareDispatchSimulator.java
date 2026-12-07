import java.util.*;
import java.util.Random;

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

    private void startRide(RideRequest request, Driver driver, double now){
        double wait = now - request.getRequestTimestamp();
        totalWaitTime += wait;
        ridesStarted ++;
        double finishTime = now + request.getDurationMinutes();
        eventPriorityQueue.add(new RideFinishedEvent(finishTime, driver, request));
    }

    private void handleRequest(RideRequestEvent event){
        if (!availableDrivers.isEmpty()) {
            Driver driver = availableDrivers.poll();
            startRide(event.getRequest(), driver, event.getTime());
        } else {
            waitingRequest.add(event.getRequest());
        }

    }
    private void handleFinish(RideFinishedEvent event){

        Driver returnedDriver = event.getDriver();

        returnedDriver.finishRide();

        if (!waitingRequest.isEmpty()){
            RideRequest next = waitingRequest.poll();
            startRide(next, returnedDriver, event.getTime());
        } else {
            availableDrivers.add(returnedDriver);

        }
    }
    public void run(){
        while (!eventPriorityQueue.isEmpty()){
            Event event = eventPriorityQueue.poll();
            if (event instanceof RideRequestEvent request){
                handleRequest(request);
            }
            else if (event instanceof RideFinishedEvent rideFinishedEvent){
                handleFinish(rideFinishedEvent);
            }
        }
    }

    public void generateRequest(int numberOfRides, Random random){
        if (numberOfRides <= 0){
            throw new IllegalArgumentException("Number of rides must be more than 0");
        }

        RideType[] types = RideType.values();
        for (int i = 1; i <= numberOfRides; i++){
            double requestTime = random.nextDouble(60);
            double distance = random.nextDouble(19) + 1 ;
            RideType type = types[random.nextInt(types.length)];
            RideRequest request = new RideRequest("Customer " + i, "Start",
                    "End", distance, requestTime, type);
            eventPriorityQueue.add(new RideRequestEvent(request));
        }
    }

}


