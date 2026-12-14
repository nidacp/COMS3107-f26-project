package restaurant.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import restaurant.common.Inspection;
import restaurant.common.RestaurantSummary;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

/**
 * Swing graphical user interface for the restaurant application.
 * Each feature of the console UI has its own tab with input fields, a button and a results area.
 */
public class AppGUI extends JFrame {

    private static final String NO_DATA = "No data found";
    private static final String NO_RESTAURANTS = "No restaurants found";
    private static final String INVALID = "Invalid selection";

    private final RestaurantProcessor processor;

    public AppGUI(RestaurantProcessor processor) {
        super("NYC Restaurants");
        this.processor = processor;

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inspection", buildTab(
                new String[]{"Restaurant name"}, this::inspectionForRestaurant));
        tabs.addTab("Restaurant info", buildTab(
                new String[]{"Restaurant name"}, this::restaurantInfo));
        tabs.addTab("Neighborhood", buildTab(
                new String[]{"Neighborhood"}, this::restaurantsInNeighborhood));
        tabs.addTab("Neighborhood + cuisine", buildTab(
                new String[]{"Neighborhood", "Cuisine"}, this::searchByNeighborhoodAndCuisine));
        tabs.addTab("Best by cuisine", buildTab(
                new String[]{"Neighborhood"}, this::bestByCuisine));
        tabs.addTab("Price level", buildTab(
                new String[]{"Neighborhood", "Maximum price level (1-4)"}, this::byPriceLevel));
        tabs.addTab("Top N", buildTab(
                new String[]{"Neighborhood", "Minimum review rating (0-5)",
                        "Minimum inspection grade (A, B or C)", "Number of restaurants (N)"},
                this::topRestaurants));

        add(tabs);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 560);
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------
    // Layout
    // ------------------------------------------------------------------

    /** Builds a tab with one text field per label; the action maps the field values to output text. */
    private JPanel buildTab(String[] labels, Function<String[], String> action) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        JTextField[] fields = new JTextField[labels.length];

        for (int i = 0; i < labels.length; i++) {
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(3, 3, 3, 8);
            c.gridy = i;
            c.anchor = GridBagConstraints.WEST;
            form.add(new JLabel(labels[i] + ":"), c);

            fields[i] = new JTextField(28);
            c = new GridBagConstraints();
            c.gridx = 1;
            c.gridy = i;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(3, 3, 3, 3);
            form.add(fields[i], c);
        }

        JTextArea output = new JTextArea();
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JButton search = new JButton("Search");
        Runnable run = () -> {
            String[] values = new String[fields.length];
            for (int i = 0; i < fields.length; i++) {
                values[i] = fields[i].getText().trim();
            }
            String text;
            try {
                text = action.apply(values);
            } catch (IllegalArgumentException | IllegalStateException e) {
                text = INVALID + ": " + e.getMessage();
            }
            output.setText(text);
            output.setCaretPosition(0);
        };
        search.addActionListener(e -> run.run());
        for (JTextField field : fields) {
            field.addActionListener(e -> run.run());
        }

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = labels.length;
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(8, 3, 3, 3);
        form.add(search, c);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.WEST);

        JScrollPane scroll = new JScrollPane(output);
        scroll.setPreferredSize(new Dimension(900, 360));
        scroll.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ------------------------------------------------------------------
    // Feature actions: field values in, output text out
    // ------------------------------------------------------------------

    private String inspectionForRestaurant(String[] in) {
        if (in[0].isEmpty()) return NO_DATA;
        Optional<Inspection> inspection = processor.getInspectionForRestaurant(in[0]);
        return inspection.map(Inspection::toString).orElse(NO_DATA);
    }

    private String restaurantInfo(String[] in) {
        if (in[0].isEmpty()) return NO_DATA;
        Optional<RestaurantSummary> summary = processor.getRestaurantInfo(in[0]);
        return summary.map(RestaurantSummary::toString).orElse(NO_DATA);
    }

    private String restaurantsInNeighborhood(String[] in) {
        if (in[0].isEmpty()) return NO_DATA;
        return format(processor.getRestaurantsInNeighborhood(in[0]), NO_DATA);
    }

    private String searchByNeighborhoodAndCuisine(String[] in) {
        if (in[0].isEmpty() || in[1].isEmpty()) return NO_RESTAURANTS;
        return format(processor.getRestaurantsByNeighborhoodAndCuisine(in[0], in[1]), NO_RESTAURANTS);
    }

    private String bestByCuisine(String[] in) {
        if (in[0].isEmpty()) return NO_RESTAURANTS;
        return format(processor.getBestRestaurantsByCuisineInNeighborhood(in[0]), NO_RESTAURANTS);
    }

    private String byPriceLevel(String[] in) {
        int maxPrice;
        try {
            maxPrice = Integer.parseInt(in[1]);
        } catch (NumberFormatException e) {
            maxPrice = 0;
        }
        if (maxPrice < 1 || maxPrice > 4) return INVALID + ": price level must be an integer from 1 to 4";
        if (in[0].isEmpty()) return NO_RESTAURANTS;
        return format(processor.getRestaurantsByPriceLevel(in[0], maxPrice), NO_RESTAURANTS);
    }

    private String topRestaurants(String[] in) {
        double minRating;
        try {
            minRating = Double.parseDouble(in[1]);
        } catch (NumberFormatException e) {
            minRating = -1;
        }
        if (!(minRating >= 0 && minRating <= 5)) {
            return INVALID + ": review rating must be a number from 0 to 5";
        }

        String grade = in[2].toUpperCase();
        if (!(grade.equals("A") || grade.equals("B") || grade.equals("C"))) {
            return INVALID + ": inspection grade must be A, B or C";
        }

        int limit;
        try {
            limit = Integer.parseInt(in[3]);
        } catch (NumberFormatException e) {
            limit = 0;
        }
        if (limit <= 0) return INVALID + ": number of restaurants must be a positive integer";

        if (in[0].isEmpty()) return NO_RESTAURANTS;
        return format(processor.getTopRestaurants(in[0], minRating, grade, limit), NO_RESTAURANTS);
    }

    private static String format(List<RestaurantSummary> restaurants, String emptyMessage) {
        if (restaurants.isEmpty()) return emptyMessage;
        StringBuilder sb = new StringBuilder();
        for (RestaurantSummary restaurant : restaurants) {
            sb.append(restaurant).append("\n");
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        RestaurantProcessor processor;
        try {
            processor = new RestaurantProcessor(
                    new RatingReader("ratings.csv"),
                    new InspectionReader("inspections.csv"),
                    new ZipCodeReader("nyc-zip-codes.csv"));
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not load the data files (run from the project root):\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new AppGUI(processor).setVisible(true));
    }
}
