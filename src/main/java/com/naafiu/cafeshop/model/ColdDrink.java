package com.naafiu.cafeshop.model;

public class ColdDrink extends MenuItem {
    private final String sizeNote;

    public ColdDrink(String productId, String name, double price, int stock, boolean available, String sizeNote) {
        super(productId, name, price, stock, available);
        this.sizeNote = sizeNote == null ? "Chilled 16oz" : sizeNote;
    }

    @Override
    public MenuCategory getCategory() {
        return MenuCategory.COLD_DRINK;
    }

    @Override
    public String getPreparationNote() {
        return "Serve over ice • " + sizeNote;
    }

    public String getSizeNote() {
        return sizeNote;
    }
}
