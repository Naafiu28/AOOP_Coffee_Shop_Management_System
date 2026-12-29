package com.naafiu.cafeshop.model;

public class BakeryItem extends MenuItem {
    private final String freshnessNote;

    public BakeryItem(String productId, String name, double price, int stock, boolean available, String freshnessNote) {
        super(productId, name, price, stock, available);
        this.freshnessNote = freshnessNote == null ? "Baked Fresh" : freshnessNote;
    }

    @Override
    public MenuCategory getCategory() {
        return MenuCategory.BAKERY;
    }

    @Override
    public String getPreparationNote() {
        return "Warm on request • " + freshnessNote;
    }

    public String getFreshnessNote() {
        return freshnessNote;
    }
}
