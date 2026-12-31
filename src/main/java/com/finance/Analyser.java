package com.finance;

import java.util.List;

public class Analyser {

    private List<Asset> assets;

    public Analyser(List<Asset> assets){
        this.assets = assets;
    }

    public void printAsserts(){
        printLiquidAssets();
    }

    void printLiquidAssets(){
        List<Asset> liquidAssets = assets.stream()
                .filter(asset -> asset.category() == AssetCategory.CASH
                        || asset.category() == AssetCategory.EQUITY
                        || asset.category() == AssetCategory.DEBT)
                .toList();

        liquidAssets.forEach(asset ->
                System.out.printf("Liquid Asset: %s, Value: ₹%,.2f%n", asset.name(), asset.value()));
        System.out.printf("Total Liquid Assets: ₹%,.2f%n",
                liquidAssets.stream().mapToDouble(Asset::value).sum());
    }
}
