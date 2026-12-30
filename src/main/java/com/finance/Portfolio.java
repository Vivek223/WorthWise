package com.finance;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Portfolio {
    private final List<Asset> assets;

    public Portfolio(List<Asset> assets) {
        this.assets = List.copyOf(assets);
    }

    public double totalAssets() {
        return assets.stream()
                .filter(asset -> !asset.liability())
                .mapToDouble(Asset::value)
                .sum();
    }

    public double totalLiabilities() {
        return assets.stream()
                .filter(Asset::liability)
                .mapToDouble(Asset::value)
                .sum();
    }

    public double netWorth() {
        return totalAssets() - totalLiabilities();
    }

    public Map<AssetCategory, Double> allocation() {
        return assets.stream()
                .filter(asset -> !asset.liability())
                .collect(Collectors.groupingBy(
                        Asset::category,
                        () -> new EnumMap<>(AssetCategory.class),
                        Collectors.summingDouble(Asset::value)));
    }

    public double allocationPercentage(AssetCategory category) {
        if (totalAssets() == 0) {
            return 0;
        }
        return allocation().getOrDefault(category, 0.0) / totalAssets() * 100;
    }

    public void printReport() {
        System.out.println();
        System.out.println("================================================");
        System.out.println("              PERSONAL FINANCE REPORT");
        System.out.println("================================================");
        System.out.printf("Total Assets      : ₹%,.2f%n", totalAssets());
        System.out.printf("Total Liabilities : ₹%,.2f%n", totalLiabilities());
        System.out.printf("NET WORTH         : ₹%,.2f%n", netWorth());
        System.out.printf("Net Worth (Crore) : ₹%.2f crore%n", netWorth() / 10_000_000.0);

        System.out.println();
        System.out.println("ASSET ALLOCATION (based on total assets)");
        System.out.println("------------------------------------------------");
        allocation().entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .forEach(entry -> System.out.printf(
                        "%-15s ₹%,15.2f  %6.2f%%%n",
                        entry.getKey(),
                        entry.getValue(),
                        allocationPercentage(entry.getKey())));

        System.out.println();
        System.out.println("INDIVIDUAL ASSETS AND LIABILITIES");
        System.out.println("------------------------------------------------");
        assets.stream()
                .sorted(Comparator.comparingDouble(Asset::value).reversed())
                .forEach(asset -> System.out.printf(
                        "%-25s %-12s ₹%,15.2f %s%n",
                        asset.name(),
                        asset.category(),
                        asset.value(),
                        asset.liability() ? "(Liability)" : ""));

        System.out.println("================================================");
    }
}
