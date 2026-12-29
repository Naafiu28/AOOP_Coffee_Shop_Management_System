package com.naafiu.cafeshop.model;

public class OrderItem {
    private final MenuItem item;
    private final int quantity;

    public OrderItem(MenuItem item, int quantity) {
        if (item == null) {
            throw new IllegalArgumentException("Menu item cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        this.item = item;
        this.quantity = quantity;
    }

    public MenuItem getItem() {
        return item;
    }

    public String getProductId() {
        return item.getProductId();
    }

    public String getItemName() {
        return item.getName();
    }

    public double getUnitPrice() {
        return item.getPrice();
    }

    public int getQuantity() {
        return quantity;
    }

    public double getLineTotal() {
        return Math.round(item.getPrice() * quantity * 100.0) / 100.0;
    }
}
