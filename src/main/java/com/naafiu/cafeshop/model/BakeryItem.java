package com.naafiu.cafeshop.model;

public final class BakeryItem extends MenuItem {
    public BakeryItem(String id, String name, Money price, int stock, boolean onSale, String note) {
        super(id, name, price, stock, onSale, note);
    }

    @Override
    public MenuCategory getCategory() {
        return MenuCategory.BAKERY;
    }

    @Override
    public String getPreparation() {
        return "Ask if it should be warmed, then plate it.";
    }

    @Override
    public String getRecipe() {
        return "";
    }
}
