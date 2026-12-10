# UML class diagram: Rideshare Dispatch Simulator

Written by hand in Mermaid (not generated). In Mermaid, a `$` after a member makes it **static**,
which is drawn **underlined**.

```mermaid
classDiagram
    direction TB

    class RideshareDispatchSimulator {
      -PriorityBlockingQueue~Event~ eventPriorityQueue
      -PriorityBlockingQueue~RideRequest~ waitingRequest
      -ConcurrentLinkedDeque~Driver~ availableDrivers
      -List~Driver~ drivers
      -double totalWaitTime
      -int ridesStarted
      -double totalRideTime
      +RideshareDispatchSimulator(int numberOfDrivers, Comparator~RideRequest~ strategy) throws IllegalArgumentException
      -startRide(RideRequest request, Driver driver, double now) void
      -handleRequest(RideRequestEvent event) void
      -handleFinish(RideFinishedEvent event) void
      +run() void
      +generateRequest(int numberOfRides, Random random) void throws IllegalArgumentException
      +addRequest(RideRequest request) void
      +getAverageWaitTime() double
      +getAverageRideTime() double
      +getAverageRidesPerDriver() double
      +main(String[] args)$ void throws ExecutionException, InterruptedException
    }

    class Event {
      <<abstract>>
      -double time
      +Event(double time)
      +getTime() double
      +compareTo(Event other) int
    }

    class RideRequestEvent {
      -RideRequest request
      +RideRequestEvent(RideRequest request)
      +getRequest() RideRequest
    }

    class RideFinishedEvent {
      -Driver driver
      -RideRequest rideRequest
      +RideFinishedEvent(double time, Driver driver, RideRequest rideRequest)
      +getDriver() Driver
      +getRideRequest() RideRequest
    }

    class RideRequest {
      -double AVERAGE_SPEED_MPH$
      -double MINUTES_PER_HOUR$
      -String customerName
      -String startingLocation
      -String desiredDestination
      -double distance
      -double requestTimestamp
      -RideType rideType
      +RideRequest(String customerName, String startingLocation, String desiredDestination, double distance, double requestTimestamp, RideType rideType)
      +getCustomerName() String
      +getStartingLocation() String
      +getDesiredDestination() String
      +getDistance() double
      +getRequestTimestamp() double
      +getRideType() RideType
      +getDurationMinutes() double
      +compareTo(RideRequest other) int
      +toString() String
    }

    class RideType {
      <<enumeration>>
      EXPRESS
      STANDARD
      WAIT_AND_SAVE
      ECO
    }

    class Driver {
      -int driverId
      -int ridesCompleted
      +Driver(int id)
      +getDriverId() int
      +getRidesCompleted() int
      +finishRide() void
      +toString() String
    }

    class DispatchStrategies {
      <<final>>
      +Comparator~RideRequest~ RIDE_TYPE_FIRST$
      +Comparator~RideRequest~ SHORTEST_RIDE_FIRST$
      -DispatchStrategies()
    }

    class RideRequestFactory {
      <<final>>
      -double MAX_REQUEST_TIME$
      -double MIN_DISTANCE$
      -double MAX_DISTANCE$
      -RideRequestFactory()
      +createRandom(int customerNumber, Random random)$ RideRequest
    }

    class Comparable~T~ {
      <<interface>>
      +compareTo(T other) int
    }

    class Comparator~T~ {
      <<interface>>
      +compare(T a, T b) int
    }

    %% ---------- inheritance and realization ----------
    Event <|-- RideRequestEvent
    Event <|-- RideFinishedEvent
    Comparable <|.. Event : T = Event
    Comparable <|.. RideRequest : T = RideRequest

    %% ---------- the simulator's four collections (one line per field) ----------
    RideshareDispatchSimulator "1" o-- "0..*" Event : eventPriorityQueue (ordered by time, run() polls)
    RideshareDispatchSimulator "1" o-- "0..*" RideRequest : waitingRequest (ordered by strategy, handleFinish polls)
    RideshareDispatchSimulator "1" o-- "0..*" Driver : availableDrivers (free drivers, handleRequest polls)
    RideshareDispatchSimulator "1" *-- "1..*" Driver : drivers (all drivers, created in constructor)

    %% ---------- associations held by fields ----------
    RideRequest --> "1" RideType : rideType
    RideRequestEvent --> "1" RideRequest : request
    RideFinishedEvent --> "1" Driver : driver
    RideFinishedEvent --> "1" RideRequest : rideRequest

    %% ---------- dependencies (used or created, not stored as a field) ----------
    RideshareDispatchSimulator ..> RideRequestEvent : creates in addRequest()
    RideshareDispatchSimulator ..> RideFinishedEvent : creates in startRide()
    RideshareDispatchSimulator ..> RideRequestFactory : generateRequest() calls createRandom()
    RideshareDispatchSimulator ..> DispatchStrategies : main() passes RIDE_TYPE_FIRST
    RideshareDispatchSimulator ..> Comparator : constructor parameter (strategy)
    DispatchStrategies ..> Comparator : builds two
    DispatchStrategies ..> RideRequest : compares
    RideRequestFactory ..> RideRequest : creates
    RideRequestFactory ..> RideType : picks a random value
```

## How to read it

| Symbol | Meaning |
|---|---|
| `<\|--` solid line, hollow triangle | **inheritance** (`extends`) |
| `<\|..` dashed line, hollow triangle | **realization** (`implements`) |
| `*--` filled diamond | **composition**: the simulator creates and owns every `Driver` |
| `o--` hollow diamond | **aggregation**: a collection field holding objects that exist on their own |
| `-->` solid arrow | **association**: a field that refers to another object |
| `..>` dashed arrow | **dependency**: used or created, but not kept as a field |
| `-` / `+` | private / public |
| underlined (`$`) | static |

## The four collections in `RideshareDispatchSimulator`

| Field | Type | Holds | Added by | Removed by |
|---|---|---|---|---|
| `eventPriorityQueue` | `PriorityBlockingQueue<Event>` | upcoming events, earliest first | `addRequest()`, `startRide()` | `run()` |
| `waitingRequest` | `PriorityBlockingQueue<RideRequest>` | customers with no driver, ordered by the strategy | `handleRequest()` | `handleFinish()` |
| `availableDrivers` | `ConcurrentLinkedDeque<Driver>` | free drivers | constructor, `handleFinish()` | `handleRequest()` |
| `drivers` | `List<Driver>` | every driver, for statistics | constructor | never |

A driver is always either in `availableDrivers` **or** inside exactly one `RideFinishedEvent` in `eventPriorityQueue`.

## Design patterns
- **Strategy:** `Comparator<RideRequest>` is the strategy interface. `DispatchStrategies.RIDE_TYPE_FIRST` and `SHORTEST_RIDE_FIRST` are the concrete strategies. `RideshareDispatchSimulator` is the context: its constructor receives a strategy and uses it to order `waitingRequest`.
- **Factory:** `RideRequestFactory.createRandom(...)` builds random ride requests, so the simulator doesn't need to know the ranges or the random logic.

## Concurrency (not drawn as classes)
`main()` creates an `ExecutorService` (3 threads). It submits one `Callable` per scenario and reads each `Future<RideshareDispatchSimulator>` in order. `getAverageWaitTime()`, `getAverageRideTime()` and `getAverageRidesPerDriver()` are `synchronized`, and `startRide()` updates the totals inside a `synchronized (this)` block.
