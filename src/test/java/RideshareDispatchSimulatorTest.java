import org.junit.jupiter.api.Test;

import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RideshareDispatchSimulatorTest {

    @Test
    void zeroDriversThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new RideshareDispatchSimulator(0, DispatchStrategies.RIDE_TYPE_FIRST));
    }

    @Test
    void secondRiderWaitsForTheOnlyDriver() {
        RideshareDispatchSimulator simulator =
                new RideshareDispatchSimulator(1, DispatchStrategies.RIDE_TYPE_FIRST);
        // Bo: starts at 2, finishes at 12. Ana: requests at 5, starts at 12 -> waits 7.
        simulator.addRequest(new RideRequest("Bo", "A", "B", 10, 2, RideType.STANDARD));
        simulator.addRequest(new RideRequest("Ana", "A", "B", 10, 5, RideType.STANDARD));
        simulator.run();

        assertEquals(3.5, simulator.getAverageWaitTime(), 0.001);       // (0 + 7) / 2
        assertEquals(2.0, simulator.getAverageRidesPerDriver(), 0.001);
        assertEquals(10.0, simulator.getAverageRideTime(), 0.001);      // both rides are 10 mi
    }

    @Test
    void rideTypeFirstServesExpressBeforeShorterEco() {
        // waits: First 0, ExpressLong 10-2 = 8, EcoShort 18-1 = 17 -> 25 / 3
        assertEquals(25.0 / 3, runPriorityScenario(DispatchStrategies.RIDE_TYPE_FIRST), 0.001);
    }

    @Test
    void shortestRideFirstServesEcoBeforeLongerExpress() {
        // waits: First 0, EcoShort 10-1 = 9, ExpressLong 12-2 = 10 -> 19 / 3
        assertEquals(19.0 / 3, runPriorityScenario(DispatchStrategies.SHORTEST_RIDE_FIRST), 0.001);
    }

    /** One driver is busy 0-10 while an ECO (2 mi) and an EXPRESS (8 mi) request wait. */
    private double runPriorityScenario(Comparator<RideRequest> strategy) {
        RideshareDispatchSimulator simulator = new RideshareDispatchSimulator(1, strategy);
        simulator.addRequest(new RideRequest("First", "A", "B", 10, 0, RideType.STANDARD));
        simulator.addRequest(new RideRequest("EcoShort", "A", "B", 2, 1, RideType.ECO));
        simulator.addRequest(new RideRequest("ExpressLong", "A", "B", 8, 2, RideType.EXPRESS));
        simulator.run();
        return simulator.getAverageWaitTime();
    }
}
