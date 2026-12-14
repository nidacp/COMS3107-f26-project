package restaurant.data;

import restaurant.common.ZipCode;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ZipCodeReader {
    protected String filename;

    public ZipCodeReader(String filename) {
        this.filename = filename;
    }

    public List<ZipCode> readZipCodes() {
        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("File name is not valid.");

        List<ZipCode> zipCodes = new ArrayList<>();
        try (Scanner scanner = new Scanner(new File(filename))) {

            String[] header = scanner.nextLine().split(",");
            int boroughIndex = findColumn(header, "Borough");
            int neighborhoodIndex = findColumn(header, "Neighborhood");
            int zipIndex = findColumn(header, "ZipCode");

            while (scanner.hasNextLine()) {
                String[] fields = scanner.nextLine().split(",");

                if (fields.length <= boroughIndex || fields.length <= neighborhoodIndex || fields.length <= zipIndex) {
                    continue;
                }

                ZipCode zipCode = new ZipCode(
                        fields[boroughIndex],
                        fields[neighborhoodIndex],
                        fields[zipIndex]
                );
                zipCodes.add(zipCode);
            }

        } catch (FileNotFoundException e) {
            throw new IllegalStateException("File not found: " + filename);
        }

        return zipCodes;
    }

    private int findColumn(String[] header, String name) {
        for (int i = 0; i < header.length; i++) {
            if (header[i].equals(name)) return i;
        }
        throw new IllegalStateException("CSV header is missing required columns.");
    }
}
