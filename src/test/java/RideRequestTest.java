import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RideRequestTest {

    @Test
    void durationInMinutesEqualsMilesAtSixtyMph() {
        RideRequest request = new RideRequest("Bo", "A", "B", 10, 0, RideType.STANDARD);
        assertEquals(10.0, request.getDurationMinutes(), 0.001);
    }

    @Test
    void expressComesBeforeEco() {
        RideRequest express = new RideRequest("Ana", "A", "B", 9, 0, RideType.EXPRESS);
        RideRequest eco = new RideRequest("Cy", "A", "B", 2, 0, RideType.ECO);
        assertTrue(express.compareTo(eco) < 0);
    }
}
