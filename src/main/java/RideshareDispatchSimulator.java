import java.util.*;
import java.util.concurrent.*;

/**
 * Simulates a rideshare dispatch system that assigns available drivers
 * to incoming customer ride requests.
 *
 * The simulator processes events in chronological order using a
 * priority queue. When a ride request arrives, an available driver
 * is assigned if one exists. Otherwise, the request is added to a
 * waiting queue until a driver becomes available.
 *
 * The simulator also tracks average wait time, average ride time,
 * and average rides completed per driver.
 */
public class RideshareDispatchSimulator {

    /** Priority queue that stores simulation events in chronological order. */
    private final PriorityBlockingQueue<Event> eventPriorityQueue = new PriorityBlockingQueue<>();

    /** Priority queue that stores ride requests waiting for an available driver. */
    private final PriorityBlockingQueue<RideRequest> waitingRequest;

    /** Thread-safe deque containing drivers currently available for rides. */
    private final ConcurrentLinkedDeque<Driver> availableDrivers = new ConcurrentLinkedDeque<>();

    /** List containing all drivers participating in the simulation. */
    private final List<Driver> drivers = new ArrayList<>();

    /** Total waiting time accumulated by all started rides. */
    private double totalWaitTime;

    /** Total number of rides that have started. */
    private int ridesStarted;

    /** Total estimated ride duration accumulated by all started rides. */
    private double totalRideTime;


    /**
     * Creates a rideshare dispatch simulator with the specified number
     * of drivers and ride request prioritization strategy.
     *
     * All drivers are initially added to the available drivers' collection.
     *
     * @param numberOfDrivers number of drivers participating in the simulation
     * @param strategy comparator used to prioritize waiting ride requests
     * @throws IllegalArgumentException if the number of drivers is less than one
     */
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

    /**
     * Starts a ride by assigning the specified driver to the ride request.
     *
     * Updates the total waiting time, number of started rides, and
     * total ride duration. A ride-finished event is then added to the
     * event queue based on the estimated completion time.
     *
     * @param request ride request being started
     * @param driver driver assigned to the ride
     * @param now current simulation time
     */
    private void startRide(RideRequest request, Driver driver, double now){
        double wait = now - request.getRequestTimestamp();

        synchronized (this) {
            totalWaitTime += wait;
            ridesStarted++;
            totalRideTime += request.getDurationMinutes();
        }
        double finishTime = now + request.getDurationMinutes();
        eventPriorityQueue.add(new RideFinishedEvent(finishTime, driver, request));
    }

    /**
     * Handles an incoming ride request event.
     *
     * If a driver is available, the driver is assigned to the request
     * immediately. Otherwise, the request is added to the waiting queue.
     *
     * @param event ride request event being processed
     */
    private void handleRequest(RideRequestEvent event){

        Driver driver = availableDrivers.poll();
        if (driver != null) {
            startRide(event.getRequest(), driver, event.getTime());
        } else {
            waitingRequest.add(event.getRequest());
        }

    }
    /**
     * Handles a ride-finished event.
     *
     * The driver who completed the ride is either assigned to the next
     * waiting request or returned to the collection of available drivers
     * if no requests are waiting.
     *
     * @param event ride-finished event being processed
     */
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
    /**
     * Runs the simulation by processing events in chronological order.
     *
     * Each event is removed from the priority queue and handled according
     * to its type. Processing continues until the event queue is empty.
     */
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

    /**
     * Generates and adds the specified number of random ride requests
     * to the simulation.
     *
     * @param numberOfRides number of ride requests to generate
     * @param random random number generator used by the request factory
     * @throws IllegalArgumentException if the number of rides is less than one
     */
    public void generateRequest(int numberOfRides, Random random){
        if (numberOfRides <= 0){
            throw new IllegalArgumentException("Number of rides must be more than 0");
        }

        for (int i = 1; i <= numberOfRides; i++){
            addRequest(RideRequestFactory.createRandom(i, random));
        }
    }

    /**
     * Adds a ride request to the simulation by creating a corresponding
     * ride request event and placing it in the event priority queue.
     *
     * @param request ride request to add to the simulation
     */
    public void addRequest(RideRequest request){
        eventPriorityQueue.add(new RideRequestEvent(request));
    }

    /**
     * Calculates the average waiting time for all rides that have started.
     *
     * @return average waiting time in minutes, or zero if no rides have started
     */
    public synchronized double getAverageWaitTime(){
        if (ridesStarted == 0){
            return 0;
        }
        return totalWaitTime / ridesStarted;
    }

    /**
     * Calculates the average estimated duration of all rides that have started.
     *
     * @return average ride duration in minutes, or zero if no rides have started
     */
    public synchronized double getAverageRideTime(){
        if (ridesStarted == 0){
            return 0;
        }
        return totalRideTime / ridesStarted;
    }

    /**
     * Calculates the average number of completed rides per driver.
     *
     * The total number of completed rides across all drivers is divided
     * by the total number of drivers participating in the simulation.
     *
     * @return average number of completed rides per driver
     */
    public synchronized double getAverageRidesPerDriver(){
        int totalRides = drivers.stream()
                .mapToInt(Driver::getRidesCompleted)
                .sum();
        return (double) totalRides / drivers.size();
    }

    /**
     * Main entry point of the rideshare dispatch simulation.
     *
     * Prompts the user for the number of drivers, validates the input,
     * and runs multiple simulation scenarios using a fixed thread pool.
     * Each scenario processes a different number of ride requests.
     *
     * @param args command-line arguments (not used)
     * @throws ExecutionException if a simulation task completes exceptionally
     * @throws InterruptedException if the current thread is interrupted while waiting
     */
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
                    + " min | Avg ride time: " +
                    String.format("%.2f", finished.getAverageRideTime())
                    + " min | Avg rides/driver: " +
                    String.format("%.2f", finished.getAverageRidesPerDriver()));
        }
    }





}


