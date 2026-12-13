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
