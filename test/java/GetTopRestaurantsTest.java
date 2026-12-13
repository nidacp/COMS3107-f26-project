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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GetTopRestaurantsTest {

    private final RestaurantProcessor processor = makeProcessor();

    @Test
    void requiresBothMinimumsAndIgnoresCase() {
        List<RestaurantSummary> results =
                processor.getTopRestaurants("  hArLeM  ", 4.5, " b ", 10);

        assertEquals(2, results.size());
        assertEquals("Alpha Cafe", results.get(0).restaurant);
        assertEquals("Bravo Cafe", results.get(1).restaurant);
    }

    @Test
    void stopsAfterTheRequestedNumberOfMatches() {
        List<RestaurantSummary> results =
                processor.getTopRestaurants("Harlem", 4.5, "B", 1);

        assertEquals(1, results.size());
        assertEquals("Alpha Cafe", results.get(0).restaurant);
    }

    @Test
    void returnsAnEmptyListWhenNothingQualifies() {
        assertTrue(processor.getTopRestaurants("Harlem", 5.0, "A", 3).isEmpty());
    }

    @Test
    void acceptsGradeCAndTheLowestRatingLimit() {
        List<RestaurantSummary> results =
                processor.getTopRestaurants("Harlem", 0, "C", 10);

        assertEquals(4, results.size());
        assertEquals("Grade C Cafe", results.get(3).restaurant);
    }

    @Test
    void rejectsAnUnsupportedGrade() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getTopRestaurants("Harlem", 4.0, "Z", 3));
    }

    @Test
    void rejectsAZeroLimit() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getTopRestaurants("Harlem", 4.0, "B", 0));
    }

    @Test
    void rejectsARatingAboveFive() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getTopRestaurants("Harlem", 5.1, "B", 3));
    }

    @Test
    void rejectsANegativeRating() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getTopRestaurants("Harlem", -0.1, "B", 3));
    }

    @Test
    void rejectsNaNAsTheMinimumRating() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getTopRestaurants("Harlem", Double.NaN, "B", 3));
    }

    @Test
    void rejectsABlankGrade() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getTopRestaurants("Harlem", 4.0, " ", 3));
    }

    @Test
    void rejectsABlankNeighborhood() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.getTopRestaurants(" ", 4.0, "B", 3));
    }

    private RestaurantProcessor makeProcessor() {
        RatingReader ratings = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return List.of(
                        rating("Bravo Cafe", "10027", "4.5"),
                        rating("Alpha Cafe", "10027", "4.8"),
                        rating("Below Cafe", "10027", "4.4"),
                        rating("Grade C Cafe", "10027", "4.9"),
                        rating("Pending Cafe", "10027", "4.9"),
                        rating("Missing Inspection", "10027", "4.9"),
                        rating("Missing Rating", "10027", null),
                        rating("Invalid Rating", "10027", "NaN"),
                        rating("Chelsea Cafe", "10001", "4.9")
                );
            }
        };

        InspectionReader inspections = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return List.of(
                        inspection("Alpha Cafe", "10027", "A"),
                        inspection("Bravo Cafe", "10027", " b "),
                        inspection("Below Cafe", "10027", "A"),
                        inspection("Grade C Cafe", "10027", "C"),
                        inspection("Pending Cafe", "10027", "Z"),
                        inspection("Missing Rating", "10027", "A"),
                        inspection("Invalid Rating", "10027", "A"),
                        inspection("Chelsea Cafe", "10001", "A")
                );
            }
        };

        ZipCodeReader zipCodes = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return List.of(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Chelsea", "10001")
                );
            }
        };

        return new RestaurantProcessor(ratings, inspections, zipCodes);
    }

    private Rating rating(String name, String zip, String rating) {
        return new Rating(name, zip, "Cafe", rating, "2");
    }

    private Inspection inspection(String name, String zip, String grade) {
        return new Inspection(name, "Manhattan", "Broadway", zip,
                "Some violation", "Y", "12", grade, "2026-06-01");
    }
}
