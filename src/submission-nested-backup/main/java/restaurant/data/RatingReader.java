package restaurant.data;

import restaurant.common.Rating;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class RatingReader {
    protected String filename;

    public RatingReader(String filename) {
        this.filename = filename;
    }

    public List<Rating> readRatings() {
        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("File name is not valid.");

        List<Rating> ratings = new ArrayList<>();
        try (Scanner scanner = new Scanner(new File(filename))) {

            String[] header = InspectionReader.splitCsvLine(scanner.nextLine());
            int restaurantIndex = findColumn(header, "DBA");
            int zipIndex = findColumn(header, "ZIPCODE");
            int cuisineIndex = findColumn(header, "CUISINE DESCRIPTION");
            int ratingIndex = findColumn(header, "RATING");
            int priceLevelIndex = findColumn(header, "PRICE LEVEL");

            while (scanner.hasNextLine()) {
                String[] fields = InspectionReader.splitCsvLine(scanner.nextLine());

                // Trailing blank fields don't count, so a row missing its last value is skipped.
                int length = fields.length;
                while (length > 0 && fields[length - 1].isEmpty()) {
                    length--;
                }

                if (length <= restaurantIndex || length <= zipIndex || length <= cuisineIndex ||
                        length <= ratingIndex || length <= priceLevelIndex) {
                    continue;
                }

                Rating r = new Rating();
                r.restaurant = fields[restaurantIndex].trim();
                r.zip = fields[zipIndex].trim();
                r.cuisine = fields[cuisineIndex].trim();
                r.rating = fields[ratingIndex].trim();
                r.priceLevel = fields[priceLevelIndex].trim();

                ratings.add(r);
            }

        } catch (FileNotFoundException e) {
            throw new IllegalStateException("File not found: " + filename);
        }

        return ratings;
    }

    private int findColumn(String[] header, String name) {
        for (int i = 0; i < header.length; i++) {
            if (header[i].trim().equals(name)) return i;
        }
        throw new IllegalStateException("CSV header is missing required columns.");
    }
}
