import org.junit.jupiter.api.Test;
import restaurant.processor.RestaurantProcessor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GetRestaurantsByNeighborhoodAndCuisineTest {

    private final RestaurantProcessor processor = NeighborhoodTestData.makeProcessor();

    @Test
    void findsMatchingRestaurantsInAlphabeticalOrder() {
        List<String> names = NeighborhoodTestData.names(
                processor.getRestaurantsByNeighborhoodAndCuisine("  hArLeM ", " pIzZa "));

        assertEquals(List.of("Prince St Pizza", "Two Boots Pizza", "Uncle Sams Pizza"), names);
    }

    @Test
    void returnsEmptyListWhenCuisineHasNoMatches() {
        assertTrue(processor.getRestaurantsByNeighborhoodAndCuisine("Harlem", "Sushi").isEmpty());
    }

    @Test
    void rejectsBlankCuisine() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getRestaurantsByNeighborhoodAndCuisine("Harlem", " "));
    }

    @Test
    void rejectsBlankNeighborhood() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getRestaurantsByNeighborhoodAndCuisine(" ", "Pizza"));
    }
}
