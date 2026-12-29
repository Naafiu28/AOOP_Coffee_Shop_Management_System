package com.naafiu.cafeshop.model;

public class CoffeeBeverage extends MenuItem {
    private final String roastNote;

    public CoffeeBeverage(String productId, String name, double price, int stock, boolean available, String roastNote) {
        super(productId, name, price, stock, available);
        this.roastNote = roastNote == null ? "House Blend" : roastNote;
    }

    @Override
    public MenuCategory getCategory() {
        return MenuCategory.HOT_COFFEE;
    }

    @Override
    public String getPreparationNote() {
        return "Serve hot • " + roastNote;
    }

    public String getRoastNote() {
        return roastNote;
    }
}
