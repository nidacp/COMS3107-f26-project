package restaurant.processor;

import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;

import java.util.*;

public class RestaurantProcessor {

    protected final List<Rating> ratings;
    protected final List<Inspection> inspections;
    protected final List<ZipCode> zipCodes;

    public RestaurantProcessor(RatingReader ratingReader,
                               InspectionReader inspectionReader,
                               ZipCodeReader zipCodeReader) {
        Objects.requireNonNull(ratingReader, "ratingReader must not be null");
        Objects.requireNonNull(inspectionReader, "inspectionReader must not be null");
        Objects.requireNonNull(zipCodeReader, "zipCodeReader must not be null");

        this.ratings = Collections.unmodifiableList(ratingReader.readRatings());
        this.inspections = Collections.unmodifiableList(inspectionReader.readInspections());
        this.zipCodes = Collections.unmodifiableList(zipCodeReader.readZipCodes());
    }

    public Optional<Inspection> getInspectionForRestaurant(String name) {
        requireNonBlank(name, "Restaurant name");
        return findInspection(name);
    }

    public Optional<RestaurantSummary> getRestaurantInfo(String name) {
        requireNonBlank(name, "Restaurant name");
        for (Rating rating : ratings) {
            if (sameText(rating.restaurant, name)) {
                return Optional.of(buildSummary(rating));
            }
        }
        return Optional.empty();
    }

    public List<RestaurantSummary> getRestaurantsInNeighborhood(String neighborhood) {
        requireNonBlank(neighborhood, "Neighborhood");

        Set<String> zipsInNeighborhood = new HashSet<>();
        for (ZipCode zipCode : zipCodes) {
            if (sameText(zipCode.neighborhood, neighborhood)) {
                zipsInNeighborhood.add(zipCode.zip.trim());
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();
        for (Rating rating : ratings) {
            if (rating.zip != null && zipsInNeighborhood.contains(rating.zip.trim())) {
                results.add(buildSummary(rating));
            }
        }

        results.sort((a, b) -> a.restaurant.compareToIgnoreCase(b.restaurant));
        return results;
    }

    public List<RestaurantSummary> getRestaurantsByNeighborhoodAndCuisine(String neighborhood, String cuisine) {
        requireNonBlank(neighborhood, "Neighborhood");
        requireNonBlank(cuisine, "Cuisine");

        List<RestaurantSummary> results = new ArrayList<>();
        for (RestaurantSummary summary : getRestaurantsInNeighborhood(neighborhood)) {
            if (sameText(summary.cuisine, cuisine)) {
                results.add(summary);
            }
        }
        return results; // already sorted alphabetically by restaurant name
    }

    /**
     * For each cuisine present in the neighborhood, returns the restaurant(s) with the highest
     * review rating (ties are all included). Results are ordered by cuisine, then restaurant name.
     * Restaurants whose rating is not a number are ignored.
     */
    public List<RestaurantSummary> getBestRestaurantsByCuisineInNeighborhood(String neighborhood) {
        requireNonBlank(neighborhood, "Neighborhood");

        Map<String, List<RestaurantSummary>> byCuisine = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (RestaurantSummary summary : getRestaurantsInNeighborhood(neighborhood)) {
            if (summary.cuisine != null && parseRating(summary.rating) != null) {
                byCuisine.computeIfAbsent(summary.cuisine.trim(), k -> new ArrayList<>()).add(summary);
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();
        for (List<RestaurantSummary> group : byCuisine.values()) {
            double best = group.stream().mapToDouble(s -> parseRating(s.rating)).max().getAsDouble();
            for (RestaurantSummary summary : group) {
                if (parseRating(summary.rating) == best) {
                    results.add(summary);
                }
            }
        }
        return results;
    }

    public List<RestaurantSummary> getRestaurantsByPriceLevel(String neighborhood, int maxPriceLevel) {
        
        requireNonBlank(neighborhood, "Neighborhood");

        if (maxPriceLevel < 1 || maxPriceLevel > 4) {

            throw new IllegalArgumentException("Price level must be between 1 and 4.");
        
        }

        Map<Integer, List<RestaurantSummary>> byPrice = new TreeMap<>(Comparator.reverseOrder());
        
        for (RestaurantSummary summary : getRestaurantsInNeighborhood(neighborhood)) {
            if(summary.priceLevel == null) continue;

            int priceLevel;
            
            try {
                priceLevel = Integer.parseInt(summary.priceLevel.trim());
            } 
            catch (NumberFormatException e) {
                continue;
            }

            if (priceLevel >= 1 && priceLevel <= maxPriceLevel) {
                byPrice.computeIfAbsent(priceLevel, level -> new ArrayList<>()).add(summary);
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();

        for (List<RestaurantSummary> group : byPrice.values()) {
            
            results.addAll(group);

        }

        return results;

    }

    public List<RestaurantSummary> getTopRestaurants(
            
            
            String neighborhood, double minRating, String minGrade, int limit) {
        
        requireNonBlank(neighborhood, "Neighborhood");
        
        requireNonBlank(minGrade, "Inspection grade");

        if(!Double.isFinite(minRating) || minRating < 0 || minRating > 5) {
            
            throw new IllegalArgumentException("Review rating must be between 0 and 5.");
        }

        List<String> grades = List.of("A", "B", "C");
       
        
        int maxGradeIndex = grades.indexOf(minGrade.trim().toUpperCase(Locale.ROOT));
        
        
        if (maxGradeIndex < 0) {
            throw new IllegalArgumentException("Inspection grade must be A, B, or C.");
        }

        
        
        
        if (limit < 1) {
            throw new IllegalArgumentException("Number of restaurants must be positive.");
        }

        List<RestaurantSummary> restaurants = getRestaurantsInNeighborhood(neighborhood);
        
        List<RestaurantSummary> results = new ArrayList<>();

        for (RestaurantSummary restaurant : restaurants) {
            
            
            Double rating = parseRating(restaurant.rating);
            
            if (rating == null || !Double.isFinite(rating) || rating < minRating) continue;

            
            String grade = restaurant.inspectionGrade.trim().toUpperCase(Locale.ROOT);
            
            int gradeIndex = grades.indexOf(grade);
            
            if (gradeIndex < 0 || gradeIndex > maxGradeIndex) continue;

            
            results.add(restaurant);
            
            if (results.size() == limit) break;
        }

        
        
        
        return results;
    }

    private static Double parseRating(String rating) {

        if (rating == null) return null;

        try {
            return Double.valueOf(rating.trim());
        } 
        catch (NumberFormatException e) {
            return null;
        }
    }

    private RestaurantSummary buildSummary(Rating rating) {
        String street = "N/A";
        
        String grade = "N/A";
        
        String score = "N/A";

        Optional<Inspection> result = findInspection(rating.restaurant);
        if (result.isPresent()) {
            Inspection inspection = result.get();
            if (inspection.street != null) street = inspection.street;
            if (inspection.grade != null) grade = inspection.grade;
            if (inspection.score != null) score = inspection.score;
        }

        return new RestaurantSummary(
                rating.restaurant, street, rating.zip, rating.cuisine,
                rating.rating, rating.priceLevel, grade, score);
    }

    private Optional<Inspection> findInspection(String name) {
        for (Inspection inspection : inspections) {
            if (sameText(inspection.restaurant, name)) {
                return Optional.of(inspection);
            }
        }
        return Optional.empty();
    }

    private static boolean sameText(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    private static void requireNonBlank(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be empty.");
        }
    }
}
