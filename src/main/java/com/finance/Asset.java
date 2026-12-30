package com.finance;

public record Asset(
        String name,
        AssetCategory category,
        double value,
        boolean liability
) {
}
