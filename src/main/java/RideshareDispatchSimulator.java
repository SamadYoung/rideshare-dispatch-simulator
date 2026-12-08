import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.PriorityBlockingQueue;

public class RideshareDispatchSimulator {
    private final PriorityBlockingQueue<Event> eventPriorityQueue = new PriorityBlockingQueue<>();
    private final PriorityBlockingQueue<RideRequest> waitingRequest = new PriorityBlockingQueue<>();
    private final ConcurrentLinkedDeque<Driver> availableDrivers = new ConcurrentLinkedDeque<>();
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

        Driver driver = availableDrivers.poll();
        if (driver != null) {
            startRide(event.getRequest(), driver, event.getTime());
        } else {
            waitingRequest.add(event.getRequest());
        }

    }
    private void handleFinish(RideFinishedEvent event){

        Driver returnedDriver = event.getDriver();

        returnedDriver.finishRide();
        RideRequest next = waitingRequest.poll();

        if (next != null){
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

    public double getAverageWaitTime(){
        if (ridesStarted == 0){
            return 0;
        }
        return totalWaitTime / ridesStarted;
    }

    public double getAverageRidesPerDriver(){
        return (double) ridesStarted / drivers.size();
    }

    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);

        int userDriverCount = 0;

        while (userDriverCount < 1){
            System.out.println("Please enter how many drivers you would like: ");

            try {
                userDriverCount = scanner.nextInt();

                if (userDriverCount < 1){
                    System.out.println("Please enter at least 1 driver.");
                }
            } catch (InputMismatchException e){
                System.out.println("Invalid input. Please enter a whole number. ");
                scanner.next(); // Discard invalid input
            }
        }

        int[] simulationRuns = {25, 100, 250};
        for (int runs : simulationRuns){
            RideshareDispatchSimulator simulator = new RideshareDispatchSimulator(userDriverCount);
            simulator.generateRequest(runs, new Random(42));
            simulator.run();
            System.out.println("Rides: " + runs + " | Avg wait: " +
                    String.format("%.2f", simulator.getAverageWaitTime())
            + " min | Avg rides/driver: " +
                    String.format("%.2f", simulator.getAverageRidesPerDriver()));
        }
    }



}


