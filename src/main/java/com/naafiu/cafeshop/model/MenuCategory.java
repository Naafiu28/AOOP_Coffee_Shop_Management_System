package com.naafiu.cafeshop.model;

public enum MenuCategory {
    HOT_COFFEE("Hot coffee"),
    COLD_DRINK("Cold drinks"),
    BAKERY("Bakery");

    private final String label;

    MenuCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
