# Rideshare Dispatch Simulator

CS 5010 Final Project, Ride Share **Option 1: Dispatch Simulator**.

An event-driven simulation of a ride-share dispatcher. Customers request rides with different
ride types (EXPRESS, STANDARD, WAIT_AND_SAVE, ECO). When every driver is busy, requests wait in a
priority queue, and the next free driver takes the highest-priority waiting request.

The program asks for the number of drivers, runs three scenarios (25, 100 and 250 rides) in
parallel, and prints the **average wait time**, **average ride time** and **average rides per driver** for each.

## Requirements
- Java 21
- Gradle (the wrapper is included, so nothing needs installing)

## How to run

**IntelliJ:** open the `RideShareSimulator` folder, then run `main` in `RideshareDispatchSimulator`.

**Command line** (from the `RideShareSimulator` folder):
```
javac -d out src/main/java/*.java
java -cp out RideshareDispatchSimulator
```

**Tests:**
```
./gradlew test
```

## Sample output (50 drivers)
```
Please enter how many drivers you would like:
50
Rides: 25 | Avg wait: 0.00 min | Avg ride time: 10.95 min | Avg rides/driver: 0.50
Rides: 100 | Avg wait: 0.00 min | Avg ride time: 11.12 min | Avg rides/driver: 2.00
Rides: 250 | Avg wait: 0.52 min | Avg ride time: 10.54 min | Avg rides/driver: 5.00
```
Requests are generated with a fixed seed (`new Random(42)`), so the output is the same every run.

## Project structure
| File | Purpose |
|---|---|
| `RideshareDispatchSimulator` | Main class: event loop, dispatching, statistics, runs the scenarios |
| `RideRequest` | Immutable ride request (customer, distance, request time, ride type) |
| `RideType` | Enum of ride types in priority order |
| `Driver` | A driver and how many rides they completed |
| `Event` | Abstract base for timed events, ordered by time |
| `RideRequestEvent` / `RideFinishedEvent` | The two event types |
| `DispatchStrategies` | Priority rules (Strategy pattern) |
| `RideRequestFactory` | Creates random ride requests (Factory pattern) |

See [DESIGN.md](DESIGN.md) for the design and [UML.md](UML.md) for the class diagram.
