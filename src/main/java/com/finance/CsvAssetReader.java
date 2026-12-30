package com.finance;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvAssetReader {

    public List<Asset> read(Path path) throws IOException {
        List<Asset> assets = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line = reader.readLine(); // Skip CSV header

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(",", -1);
                if (fields.length != 4) {
                    throw new IllegalArgumentException("Invalid CSV row: " + line);
                }

                String name = fields[0].trim();
                AssetCategory category = AssetCategory.valueOf(fields[1].trim());
                double value = Double.parseDouble(fields[2].trim());
                boolean liability = Boolean.parseBoolean(fields[3].trim());

                if (name.isBlank()) {
                    throw new IllegalArgumentException("Asset name cannot be blank");
                }
                if (value < 0) {
                    throw new IllegalArgumentException("Negative value for: " + name);
                }
                if (!fields[3].trim().equalsIgnoreCase("true")
                        && !fields[3].trim().equalsIgnoreCase("false")) {
                    throw new IllegalArgumentException(
                            "Liability must be true or false for: " + name);
                }

                assets.add(new Asset(name, category, value, liability));
            }
        }

        return assets;
    }
}
