import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DriverTest {

    @Test
    void finishRideIncrementsRidesCompleted() {
        Driver driver = new Driver(1);
        assertEquals(0, driver.getRidesCompleted());
        driver.finishRide();
        assertEquals(1, driver.getRidesCompleted());
    }
}
