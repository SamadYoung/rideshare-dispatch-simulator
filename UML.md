# UML class diagram: Rideshare Dispatch Simulator

```mermaid
classDiagram
    direction LR

    class RideType {
      <<enumeration>>
      EXPRESS
      STANDARD
      WAIT_AND_SAVE
      ECO
    }

    class RideRequest {
      <<immutable>>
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

    class Driver {
      -int driverId
      -int ridesCompleted
      +Driver(int id)
      +getDriverId() int
      +getRidesCompleted() int
      +finishRide() void
      +toString() String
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

    class Comparable~T~ {
      <<interface>>
      +compareTo(T other) int
    }

    class Comparator~T~ {
      <<interface>>
      +compare(T a, T b) int
    }

    class DispatchStrategies {
      <<utility>>
      +Comparator~RideRequest~ RIDE_TYPE_FIRST$
      +Comparator~RideRequest~ SHORTEST_RIDE_FIRST$
    }

    class RideRequestFactory {
      <<utility>>
      -double MAX_REQUEST_TIME$
      -double MIN_DISTANCE$
      -double MAX_DISTANCE$
      +createRandom(int customerNumber, Random random)$ RideRequest
    }

    class RideshareDispatchSimulator {
      -PriorityBlockingQueue~Event~ eventPriorityQueue
      -PriorityBlockingQueue~RideRequest~ waitingRequest
      -ConcurrentLinkedDeque~Driver~ availableDrivers
      -List~Driver~ drivers
      -double totalWaitTime
      -int ridesStarted
      -double totalRideTime
      +RideshareDispatchSimulator(int numberOfDrivers, Comparator~RideRequest~ strategy)
      +addRequest(RideRequest request) void
      +generateRequest(int numberOfRides, Random random) void
      +run() void
      -handleRequest(RideRequestEvent event) void
      -handleFinish(RideFinishedEvent event) void
      -startRide(RideRequest request, Driver driver, double now) void
      +getAverageWaitTime() double
      +getAverageRideTime() double
      +getAverageRidesPerDriver() double
      +main(String[] args)$ void
    }

    %% inheritance / realization
    Event <|-- RideRequestEvent
    Event <|-- RideFinishedEvent
    Comparable <|.. Event : Comparable~Event~
    Comparable <|.. RideRequest : Comparable~RideRequest~

    %% associations (has-a)
    RideRequest --> "1" RideType : rideType
    RideRequestEvent --> "1" RideRequest : request
    RideFinishedEvent --> "1" Driver : driver
    RideFinishedEvent --> "1" RideRequest : rideRequest

    %% the simulator (Strategy "context")
    RideshareDispatchSimulator "1" *-- "1..*" Driver : drivers
    RideshareDispatchSimulator "1" o-- "0..*" Event : eventPriorityQueue
    RideshareDispatchSimulator "1" o-- "0..*" RideRequest : waitingRequest
    RideshareDispatchSimulator ..> Comparator : strategy passed to constructor, orders waitingRequest

    %% dependencies (uses)
    DispatchStrategies ..> Comparator : creates
    RideshareDispatchSimulator ..> DispatchStrategies : uses in main
    RideshareDispatchSimulator ..> RideRequestFactory : uses
    RideRequestFactory ..> RideRequest : creates
```

## How to read it

| Symbol | Meaning |
|---|---|
| `<\|--` solid line, hollow triangle | **inheritance** (`extends`): RideRequestEvent *is an* Event |
| `<\|..` dashed line, hollow triangle | **realization** (`implements`): Event implements Comparable |
| `*--` filled diamond | **composition**: the simulator creates and owns its Drivers |
| `o--` hollow diamond | **aggregation**: the simulator holds events/requests that exist independently |
| `-->` solid arrow | **association**: a field that points to another object |
| `..>` dashed arrow | **dependency**: uses or creates, without keeping a field |
| `-` / `+` | private / public |
| `$` | static |

## Design patterns in this diagram

- **Strategy:** `Comparator<RideRequest>` is the strategy interface. `DispatchStrategies.RIDE_TYPE_FIRST` and `SHORTEST_RIDE_FIRST` are the concrete strategies. `RideshareDispatchSimulator` is the context: it receives a strategy in its constructor and uses it to order `waitingRequest`.
- **Factory:** `RideRequestFactory.createRandom(...)` hides how a random ride request is built. The simulator asks for a request without knowing the ranges or the random logic.
