import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import java.util.ArrayList;
import java.util.List;

class NeighborhoodTestData {

    static RestaurantProcessor makeProcessor() {
        return processorWith(List.of(
                new Rating("Two Boots Pizza", "10027", "Pizza", "4.8", "2"),
                new Rating("Uncle Sams Pizza", "10027", "Pizza", "4.1", "2"),
                new Rating("Prince St Pizza", "10027", "pizza", "4.8", "2"),
                new Rating("One More Thai", "10027", "Thai", "4.7", "2"),
                new Rating("Cafe Cubana", "10027", "Cuban", "N/A", "2"),
                new Rating("Missing Cuisine", "10027", null, "5.0", "2"),
                new Rating("Out of Area Pizza", "10001", "Pizza", "5.0", "2")
        ), List.of());
    }

    static RestaurantProcessor processorWith(List<Rating> ratings, List<Inspection> inspections) {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return ratings;
            }
        };

        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return inspections;
            }
        };

        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return List.of(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Chelsea", "10001")
                );
            }
        };

        return new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);
    }

    static List<String> names(List<RestaurantSummary> restaurants) {
        List<String> names = new ArrayList<>();
        for (RestaurantSummary restaurant : restaurants) {
            names.add(restaurant.restaurant);
        }
        return names;
    }
}