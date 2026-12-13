import org.junit.jupiter.api.Test;
import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GetRestaurantsByPriceLevelTest {

    private final RestaurantProcessor processor = new RestaurantProcessor(
            new RatingReader("unused.csv") {
                @Override
                public List<Rating> readRatings() {
                    return List.of(
                            new Rating("Budget Cafe", "10027", "Cafe", "4.0", "1"),
                            
                            new Rating("Market Cafe", "10027", "Cafe", "4.2", " 2 "),
                            
                            new Rating("West Bistro", "10027", "French", "4.5", "3"),
                            
                            new Rating("East Bistro", "10027", "French", "4.2", "3"),
                            
                            new Rating("Premium Cafe", "10027", "Cafe", "4.8", "4"),
                            
                            new Rating("Chelsea Cafe", "10001", "Cafe", "4.0", "3"),
                            
                            new Rating("Missing Price", "10027", "Cafe", "4.0", null),
                            
                            new Rating("Unknown Price", "10027", "Cafe", "4.0", "N/A"),
                            
                            new Rating("Zero Price", "10027", "Cafe", "4.0", "0")
                    );
                }
            },
            new InspectionReader("unused.csv") {
                @Override
                public List<Inspection> readInspections() {
                    return List.of();
                }
            },
            new ZipCodeReader("unused.csv") {
                @Override
                public List<ZipCode> readZipCodes() {
                    return List.of(
                            
                            new ZipCode("Manhattan", "Harlem", "10027"),
                            
                            new ZipCode("Manhattan", "Chelsea", "10001")
                    );
                }
            }
    );

    @Test
    void filtersAndSortsByDescendingPrice() {
        List<String> names = processor.getRestaurantsByPriceLevel("  hArLeM  ", 3)
                .stream()
                .map(summary -> summary.restaurant)
                .collect(Collectors.toList());

        assertEquals(List.of("East Bistro", "West Bistro", "Market Cafe", "Budget Cafe"), names);
    }

    @Test
    void includesLevelFourWhenTheLimitIsFour() {
        List<RestaurantSummary> results = processor.getRestaurantsByPriceLevel("Harlem", 4);

        assertEquals("Premium Cafe", results.get(0).restaurant);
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
}
