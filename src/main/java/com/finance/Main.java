package com.finance;

import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Path csvFile = args.length > 0
                ? Path.of(args[0])
                : Path.of("data/assets-30dec-2026.csv");

        try {
            CsvAssetReader reader = new CsvAssetReader();
            List<Asset> assets = reader.read(csvFile);
            Portfolio portfolio = new Portfolio(assets);
            portfolio.printReport();

            // further analysis
            Analyser analyser = new Analyser(assets);
            analyser.printAsserts();
        } catch (Exception exception) {
            System.err.println("Unable to generate financial report: "
                    + exception.getMessage());
            System.err.println("Check the CSV path, format, and category values.");
            System.exit(1);
        }
    }
}
