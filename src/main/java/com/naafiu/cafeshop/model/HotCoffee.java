package com.naafiu.cafeshop.model;

import java.util.List;

public final class HotCoffee extends Drink {
    public HotCoffee(String id, String name, Money price, int stock, boolean onSale, String note, List<Layer> layers) {
        super(id, name, price, stock, onSale, note, layers);
    }

    @Override
    public MenuCategory getCategory() {
        return MenuCategory.HOT_COFFEE;
    }

    @Override
    public String getPreparation() {
        return "Warm the cup, then pour from the bottom layer up.";
    }
}
