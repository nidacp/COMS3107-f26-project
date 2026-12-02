package restaurant.data;

import restaurant.common.Inspection;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InspectionReader {
    protected String filename;

    public InspectionReader(String filename) {
        this.filename = filename;
    }

    public List<Inspection> readInspections() {
        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("File name is not valid.");

        List<Inspection> inspections = new ArrayList<>();
        try (Scanner scanner = new Scanner(new File(filename))) {

            String[] header = splitCsvLine(scanner.nextLine());
            int restaurantIndex = findColumn(header, "DBA");
            int boroughIndex = findColumn(header, "BORO");
            int streetIndex = findColumn(header, "STREET");
            int zipIndex = findColumn(header, "ZIPCODE");
            int violationIndex = findColumn(header, "VIOLATION DESCRIPTION");
            int flagIndex = findColumn(header, "CRITICAL FLAG");
            int scoreIndex = findColumn(header, "SCORE");
            int gradeIndex = findColumn(header, "GRADE");
            int gradeDateIndex = findColumn(header, "GRADE DATE");

            while (scanner.hasNextLine()) {
                String[] fields = splitCsvLine(scanner.nextLine());

                if (fields.length <= restaurantIndex || fields.length <= boroughIndex || fields.length <= streetIndex || fields.length <= zipIndex ||
                        fields.length <= violationIndex || fields.length <= flagIndex || fields.length <= scoreIndex ||
                        fields.length <= gradeIndex || fields.length <= gradeDateIndex) {
                    continue;
                }

                Inspection inspection = new Inspection(
                        fields[restaurantIndex],
                        fields[boroughIndex],
                        fields[streetIndex],
                        fields[zipIndex],
                        fields[violationIndex],
                        fields[flagIndex],
                        fields[scoreIndex],
                        fields[gradeIndex],
                        fields[gradeDateIndex]
                );

                inspections.add(inspection);
            }

        } catch (FileNotFoundException e) {
            throw new IllegalStateException("File not found: " + filename);
        }

        return inspections;
    }

    private int findColumn(String[] header, String name) {
        for (int i = 0; i < header.length; i++) {
            if (header[i].equals(name)) return i;
        }
        throw new IllegalStateException("CSV header is missing required columns.");
    }

    private static String[] splitCsvLine(String line) {
        String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            if (p.length() >= 2 && p.startsWith("\"") && p.endsWith("\"")) {
                p = p.substring(1, p.length() - 1).replace("\"\"", "\"").trim();
            }
            parts[i] = p;
        }
        return parts;
    }
}
