package com.naafiu.cafeshop.model;

public enum MenuCategory {
    HOT_COFFEE("Hot Coffee"),
    COLD_DRINK("Cold Drink"),
    BAKERY("Bakery");

    private final String displayName;

    MenuCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
