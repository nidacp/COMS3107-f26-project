import org.junit.jupiter.api.Test;
import restaurant.processor.RestaurantProcessor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GetBestRestaurantsByCuisineInNeighborhoodTest {

    private final RestaurantProcessor processor = NeighborhoodTestData.makeProcessor();

    @Test
    void returnsBestRestaurantsForEachCuisineAndKeepsTies() {
        List<String> names = NeighborhoodTestData.names(
                processor.getBestRestaurantsByCuisineInNeighborhood("  hArLeM "));

        assertEquals(List.of("Prince St Pizza", "Two Boots Pizza", "One More Thai"), names);
    }

    @Test
    void returnsEmptyListForAnUnknownNeighborhood() {
        assertTrue(processor.getBestRestaurantsByCuisineInNeighborhood("Atlantis").isEmpty());
    }

    @Test
    void rejectsBlankNeighborhood() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getBestRestaurantsByCuisineInNeighborhood(" "));
    }
}
