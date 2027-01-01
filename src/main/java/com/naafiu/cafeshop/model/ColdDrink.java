package com.naafiu.cafeshop.model;

import java.util.List;

public final class ColdDrink extends Drink {
    public ColdDrink(String id, String name, Money price, int stock, boolean onSale, String note, List<Layer> layers) {
        super(id, name, price, stock, onSale, note, layers);
    }

    @Override
    public MenuCategory getCategory() {
        return MenuCategory.COLD_DRINK;
    }

    @Override
    public String getPreparation() {
        return "Fill the glass with ice first, then pour slowly.";
    }
}
