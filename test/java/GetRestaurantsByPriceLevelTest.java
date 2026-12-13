import org.junit.jupiter.api.Test;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.processor.RestaurantProcessor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GetRestaurantsByPriceLevelTest {

    private final RestaurantProcessor processor = NeighborhoodTestData.processorWith(
            List.of(
                    rating("7th St Burger", "10027", "1"),
                    rating("Clinton St Bakery", "10027", " 2 "),
                    rating("Two Boots Pizza", "10027", "3"),
                    rating("Prince St Pizza", "10027", "3"),
                    rating("POST", "10027", "4"),
                    rating("Chelsea Cafe", "10001", "3"),
                    rating("Missing Price", "10027", null),
                    rating("Unknown Price", "10027", "N/A"),
                    rating("Zero Price", "10027", "0")
            ),
            List.of()
    );

    @Test
    void filtersAndSortsByDescendingPrice() {
        List<String> names = NeighborhoodTestData.names(
                processor.getRestaurantsByPriceLevel("  hArLeM  ", 3));

        assertEquals(List.of("Prince St Pizza", "Two Boots Pizza", "Clinton St Bakery", "7th St Burger"),
                names);
    }

    @Test
    void includesLevelFourWhenTheLimitIsFour() {
        List<RestaurantSummary> results = processor.getRestaurantsByPriceLevel("Harlem", 4);

        assertEquals("POST", results.get(0).restaurant);
    }

    @Test
    void returnsEmptyListWhenNoRestaurantMeetsTheLimit() {
        assertTrue(processor.getRestaurantsByPriceLevel("Chelsea", 1).isEmpty());
    }

    @Test
    void rejectsPriceBelowOne() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getRestaurantsByPriceLevel("Harlem", 0));
    }

    @Test
    void rejectsPriceAboveFour() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getRestaurantsByPriceLevel("Harlem", 5));
    }

    @Test
    void rejectsBlankNeighborhood() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getRestaurantsByPriceLevel(" ", 3));
    }

    private Rating rating(String name, String zip, String price) {
        return new Rating(name, zip, "Cafe", "4.0", price);
    }
}
