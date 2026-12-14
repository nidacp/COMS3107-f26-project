package restaurant.ui;

import restaurant.processor.RestaurantProcessor;
import restaurant.common.Inspection;
import restaurant.common.RestaurantSummary;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class UI {
    private final RestaurantProcessor processor;
    private boolean inputEnded;

    public UI(RestaurantProcessor processor) {
        this.processor = processor;
    }

    public void doInspectionForRestaurant(Scanner scanner) {
        String name = readInput(scanner, "Enter a restaurant name: ");
        if (name == null) return;
        if (name.isEmpty()) {
            System.out.println("No data found");
            return;
        }
        Optional<Inspection> inspection = processor.getInspectionForRestaurant(name);
        if (inspection.isPresent()) {
            System.out.println(inspection.get());
        } else {
            System.out.println("No data found");
        }
    }

    public void doRestaurantInfo(Scanner scanner) {
        String name = readInput(scanner, "Enter a restaurant name: ");
        if (name == null) return;
        if (name.isEmpty()) {
            System.out.println("No data found");
            return;
        }
        Optional<RestaurantSummary> summary = processor.getRestaurantInfo(name);
        if (summary.isPresent()) {
            System.out.println(summary.get());
        } else {
            System.out.println("No data found");
        }
    }

    public void doRestaurantsInNeighborhood(Scanner scanner) {
        String name = readInput(scanner, "Enter a neighborhood name: ");
        if (name == null) return;
        if (name.isEmpty()) {
            System.out.println("No data found");
            return;
        }
        List<RestaurantSummary> restaurants = processor.getRestaurantsInNeighborhood(name);
        if (restaurants.isEmpty()) {
            System.out.println("No data found");
        } else {
            for (RestaurantSummary restaurant : restaurants) {
                System.out.println(restaurant);
            }
        }
    }

    public void doSearchByNeighborhoodAndCuisine(Scanner scanner) {
        String neighborhood = readInput(scanner, "Enter a neighborhood name: ");
        if (neighborhood == null) return;
        String cuisine = readInput(scanner, "Enter a cuisine type: ");
        if (cuisine == null) return;
        if (neighborhood.isEmpty() || cuisine.isEmpty()) {
            System.out.println("No restaurants found");
            return;
        }
        List<RestaurantSummary> restaurants =
                processor.getRestaurantsByNeighborhoodAndCuisine(neighborhood, cuisine);
        if (restaurants.isEmpty()) {
            System.out.println("No restaurants found");
        } else {
            for (RestaurantSummary restaurant : restaurants) {
                System.out.println(restaurant);
            }
        }
    }

    public void doBestRestaurantsByCuisine(Scanner scanner) {
        String neighborhood = readInput(scanner, "Enter a neighborhood name: ");
        if (neighborhood == null) return;
        if (neighborhood.isEmpty()) {
            System.out.println("No restaurants found");
            return;
        }
        List<RestaurantSummary> restaurants =
                processor.getBestRestaurantsByCuisineInNeighborhood(neighborhood);
        if (restaurants.isEmpty()) {
            System.out.println("No restaurants found");
        } else {
            for (RestaurantSummary restaurant : restaurants) {
                System.out.println(restaurant);
            }
        }
    }

    public void doRestaurantsByPriceLevel(Scanner scanner) {
        String neighborhood = readInput(scanner, "Enter a neighborhood name: ");
        
        if(neighborhood == null) return;

        int maxPriceLevel;
        
        while (true) {
            
            String selection = readInput(scanner, "Enter a maximum price level (1-4): ");
            
            if (selection == null) return;

            try {
                maxPriceLevel = Integer.parseInt(selection);
            } catch (NumberFormatException e) {
                maxPriceLevel = 0;
            }

            if (maxPriceLevel >= 1 && maxPriceLevel <= 4) break;
            
            System.out.println("Invalid selection");
        }

        if (neighborhood.isBlank()) {
            
            System.out.println("No restaurants found");
            
            return;

        }

        List<RestaurantSummary> restaurants =
                
                processor.getRestaurantsByPriceLevel(neighborhood, maxPriceLevel);
        if(restaurants.isEmpty()) {
            
            System.out.println("No restaurants found");
        } 
        else {
            
            
            for (RestaurantSummary restaurant : restaurants) {
                System.out.println(restaurant);
            }
        }
    }

    public void doTopRestaurants(Scanner scanner) {
        
        String neighborhood = readInput(scanner, "Enter a neighborhood name: ");
        
        if(neighborhood == null) return;

        double minRating;
        while(true) {
            String input = readInput(scanner, "Enter a minimum review rating (0-5): ");
            if (input == null) return;

            try {
                
                minRating = Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid selection");
                continue;
            }

            if (minRating >= 0 && minRating <= 5) break;

            
            System.out.println("Invalid selection");
        }

        String minGrade;
        while(true) {
            minGrade = readInput(scanner, "Enter a minimum inspection grade (A, B, or C): ");
            if (minGrade == null) return;

            if (minGrade.equalsIgnoreCase("A") || minGrade.equalsIgnoreCase("B")
                    || minGrade.equalsIgnoreCase("C")) break;

            System.out.println("Invalid selection");
        }

        int limit;
        
        while(true) {
            String input = readInput(scanner, "Enter the number of restaurants to show: ");
            
            if (input == null) return;

            try {
                limit = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid selection");
                continue;
            }

            if (limit > 0) break;

            System.out.println("Invalid selection");
        }

        if(neighborhood.isBlank()) {
            System.out.println("No restaurants found");
            
            return;
        }

        List<RestaurantSummary> restaurants =
                processor.getTopRestaurants(neighborhood, minRating, minGrade, limit);

        if(restaurants.isEmpty()) {
            
            System.out.println("No restaurants found");
            
            return;
        }

        for (RestaurantSummary restaurant : restaurants) {
           
            System.out.println(restaurant);
        }
    }

    public void showMenu() {
        System.out.println("1: Show inspection for restaurant");
        System.out.println("2: Show restaurant info");
        System.out.println("3: Get restaurants in neighborhood");
        System.out.println("4: Search by neighborhood and cuisine");
        System.out.println("5: Best restaurants by cuisine in neighborhood");
        System.out.println("6: Restaurants by price level");
        System.out.println("7: Top N restaurants by inspection grade and rating");
        System.out.println("0: Exit");
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);
        inputEnded = false;
        while (!inputEnded) {
            showMenu();
            String option = readInput(scanner, "Hello! Please select an option: ");
            if (option == null) break;
            if (option.equals("1")) {
                doInspectionForRestaurant(scanner);
            } else if (option.equals("2")) {
                doRestaurantInfo(scanner);
            } else if (option.equals("3")) {
                doRestaurantsInNeighborhood(scanner);
            } else if (option.equals("4")) {
                doSearchByNeighborhoodAndCuisine(scanner);
            } else if (option.equals("5")) {
                doBestRestaurantsByCuisine(scanner);
            } else if (option.equals("6")) {
                doRestaurantsByPriceLevel(scanner);
            } else if (option.equals("7")) {
                doTopRestaurants(scanner);
            } else if (option.equals("0")) {
                break;
            } else {
                System.out.println("Invalid selection");
            }
        }
    }

    private String readInput(Scanner scanner, String prompt) {
        System.out.println(prompt);
        if (!scanner.hasNextLine()) {
            inputEnded = true;
            return null;
        }
        return scanner.nextLine().trim();
    }
}
