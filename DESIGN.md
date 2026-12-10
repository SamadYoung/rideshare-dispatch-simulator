# Design Document: Rideshare Dispatch Simulator

## 1. How the simulation works

The simulator is **event-driven**: it doesn't tick minute by minute. It jumps from one event to
the next. There are two kinds of events:

- **RideRequestEvent:** a customer asks for a ride (at the request's timestamp)
- **RideFinishedEvent:** a driver drops off a customer (at start time + ride duration)

Three collections hold the state:

| Collection | Type | Holds |
|---|---|---|
| Event queue | `PriorityBlockingQueue<Event>` | All upcoming events, **earliest time first** |
| Waiting queue | `PriorityBlockingQueue<RideRequest>` | Customers with no driver yet, **highest priority first** |
| Free drivers | `ConcurrentLinkedDeque<Driver>` | Drivers not currently driving |

`run()` keeps taking the earliest event and handling it:

- **Request:** if a driver is free, the ride starts now (wait = 0). Otherwise the request joins the waiting queue.
- **Finish:** the driver's ride count goes up. If someone is waiting, this driver takes the
  highest-priority waiting request immediately. Otherwise the driver goes back to the free pool.

A driver is always in exactly one place: in the free pool, or inside one `RideFinishedEvent`. This
rule prevents double-booking.

**Timing:** at 60 mph, distance in miles = ride duration in minutes.
**Wait time** = ride start time − request time. **Finish time** = start time + duration.
Statistics printed: average wait, **average ride time** (total ride minutes ÷ rides), average rides per driver.

## 2. Priority rules

Default rule (`DispatchStrategies.RIDE_TYPE_FIRST`, also `RideRequest.compareTo`):

1. **Ride type:** EXPRESS > STANDARD > WAIT_AND_SAVE > ECO (enum declaration order)
2. **Shorter distance first:** short rides free up drivers sooner, which lowers the average wait
3. **Earlier request time first:** FIFO when type and distance are the same

Alternative rule (`SHORTEST_RIDE_FIRST`): shorter distance, then earlier request time; ride type
is ignored.

**Tradeoff:** shortest-first gives a lower average wait (205.48 → 158.09 min with 5 drivers and
250 rides), but long rides and EXPRESS customers can be **starved**, waiting a long time behind
short rides. Ride-type-first respects what customers paid for.

## 3. Design patterns

**Strategy.** The priority rule is a `Comparator<RideRequest>` passed into the simulator's
constructor. `Comparator` is the strategy interface, the two constants in `DispatchStrategies` are
the concrete strategies, and the simulator is the context that uses one to order its waiting queue.
A new rule can be added without changing the simulator (Open/Closed principle).

**Factory.** `RideRequestFactory.createRandom(customerNumber, random)` builds a random request
(time 0–60 min, distance 1–20 mi, random ride type). The simulator asks for a request without
knowing how it's made.

## 4. Object-oriented design
- **Polymorphism / inheritance:** `RideRequestEvent` and `RideFinishedEvent` extend the abstract
  class `Event`, so both live in one event queue. `run()` uses `instanceof` to send each event to
  the right handler.
- **Abstract class vs interface:** `Event` is an abstract class because both events share data (the time).
- **Comparable:** `Event` compares by time and `RideRequest` by priority, so the priority queues order them.
- **Generics:** `PriorityBlockingQueue<Event>`, `List<Driver>`, `Comparator<RideRequest>`, `Future<RideshareDispatchSimulator>`.
- **Encapsulation:** all fields are private; the handlers are private helpers.
- **Coupling:** events carry whole `Driver` / `RideRequest` objects (stamp coupling) instead of
  IDs. That's simpler than looking objects up by ID, and the events only read what they need.

## 5. Functional programming
- **Lambdas / method references:** the strategies are built with `Comparator.comparing(RideRequest::getRideType).thenComparingDouble(...)`.
  The thread-pool tasks are lambdas.
- **Map / reduce with streams:** average rides per driver =
  `drivers.stream().mapToInt(Driver::getRidesCompleted).sum()`.
- **Immutability:** `RideRequest`, `Event`, `RideRequestEvent` and `RideFinishedEvent` have only
  `final` fields and no setters. The strategies are `static final` constants.

## 6. Concurrency
- **Parallel scenarios:** `main` submits the 25/100/250-ride scenarios to an `ExecutorService`
  (fixed thread pool of 3) as `Callable` tasks. Each returns its finished simulator through a
  `Future`. Results print in scenario order because the futures are read in the order they were submitted.
- **No shared state between threads:** each scenario has its own simulator, so the threads can't race.
- **Thread-safe collections:** `PriorityBlockingQueue` (event and waiting queues) and
  `ConcurrentLinkedDeque` (driver pool), so several dispatcher threads could share one simulator.
- **Check-then-act race avoided:** dispatch uses `poll()` then a null check, not
  `isEmpty()` then `poll()`. Two threads could otherwise both see "not empty" and one would get `null`.
- **Locks:** `totalWaitTime`, `ridesStarted` and `totalRideTime` must change together, so they're updated in a
  `synchronized (this)` block. The three average getters are `synchronized` on the same lock.

## 7. Input validation
The driver count is read in a loop with `try/catch (InputMismatchException)`. Non-numbers and
values below 1 are rejected and the user is asked again. **Regex is not used** because the only
input is one integer, so there's no text to parse.

## 8. Test results
JUnit 5, 7 tests, all passing. Coverage (JaCoCo): **65.5% of lines, 59.2% of instructions**
(`main` isn't covered).

| Test | Checks |
|---|---|
| durationInMinutesEqualsMilesAtSixtyMph | 10 mi gives 10 min |
| expressComesBeforeEco | ride-type priority in `compareTo` |
| finishRideIncrementsRidesCompleted | driver ride count |
| zeroDriversThrows | constructor validation |
| secondRiderWaitsForTheOnlyDriver | 1 driver, 2 riders: average wait 3.5, rides/driver 2.0, ride time 10.0 |
| rideTypeFirstServesExpressBeforeShorterEco | Strategy 1: average wait 8.33 |
| shortestRideFirstServesEcoBeforeLongerExpress | Strategy 2 with the same riders: average wait 6.33 |

**Scenario results** (seed 42, ride-type-first):

| Drivers | Rides | Avg wait (min) | Avg ride time (min) | Avg rides/driver |
|---|---|---|---|---|
| 50 | 25 | 0.00 | 10.95 | 0.50 |
| 50 | 100 | 0.00 | 11.12 | 2.00 |
| 50 | 250 | 0.52 | 10.54 | 5.00 |
| 5 | 25 | 0.89 | 10.95 | 5.00 |
| 5 | 100 | 71.05 | 11.12 | 20.00 |
| 5 | 250 | 205.48 | 10.54 | 50.00 |

With 50 drivers, nobody waits until 250 rides. That's when the drivers run out and priority starts to matter.

## 9. Limitations
- If a request and a finish happen at the exact same time, their order isn't guaranteed. Ideally
  the finish would go first, so the freed driver could take the new request.
- Locations are placeholders ("Start"/"End"); only the distance is used.
- Shortest-first can starve long rides (see section 2).
