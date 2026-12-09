import java.util.*;
import java.util.concurrent.*;

public class RideshareDispatchSimulator {
    private final PriorityBlockingQueue<Event> eventPriorityQueue = new PriorityBlockingQueue<>();
    private final PriorityBlockingQueue<RideRequest> waitingRequest;
    private final ConcurrentLinkedDeque<Driver> availableDrivers = new ConcurrentLinkedDeque<>();
    private final List<Driver> drivers = new ArrayList<>();
    private double totalWaitTime;
    private int ridesStarted;


    public RideshareDispatchSimulator(int numberOfDrivers, Comparator<RideRequest> strategy) {
        waitingRequest = new PriorityBlockingQueue<>(11, strategy);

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

        synchronized (this) {
            totalWaitTime += wait;
            ridesStarted++;
        }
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

        for (int i = 1; i <= numberOfRides; i++){
            addRequest(RideRequestFactory.createRandom(i, random));
        }
    }

    public void addRequest(RideRequest request){
        eventPriorityQueue.add(new RideRequestEvent(request));
    }

    public synchronized double getAverageWaitTime(){
        if (ridesStarted == 0){
            return 0;
        }
        return totalWaitTime / ridesStarted;
    }

    public synchronized double getAverageRidesPerDriver(){
        int totalRides = drivers.stream()
                .mapToInt(Driver::getRidesCompleted)
                .sum();
        return (double) totalRides / drivers.size();
    }

    public static void main(String[] args) throws ExecutionException, InterruptedException {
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

        ExecutorService pool = Executors.newFixedThreadPool(simulationRuns.length);

        List<Future<RideshareDispatchSimulator>> tickets = new ArrayList<>();

        final int driverCount = userDriverCount;

        for (int rideCount : simulationRuns) {
            tickets.add(pool.submit(() -> {
                RideshareDispatchSimulator simulator =
                        new RideshareDispatchSimulator(driverCount, DispatchStrategies.RIDE_TYPE_FIRST);

                simulator.generateRequest(rideCount, new Random(42));
                simulator.run();

                return simulator;
            }));
        }

        pool.shutdown();

        for (int i = 0; i < simulationRuns.length; i++) {
            RideshareDispatchSimulator finished = tickets.get(i).get();

            System.out.println("Rides: " + simulationRuns[i] + " | Avg wait: " +
                    String.format("%.2f", finished.getAverageWaitTime())
                    + " min | Avg rides/driver: " +
                    String.format("%.2f", finished.getAverageRidesPerDriver()));
        }
    }





}


