package com.naafiu.cafeshop.model;

/** One line on a receipt. It keeps the name and price of that moment, so later price changes do not rewrite history. */
public record OrderItem(String productId, String name, Money unitPrice, int quantity) {
    public OrderItem {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
    }

    public static OrderItem of(MenuItem item, int quantity) {
        return new OrderItem(item.getId(), item.getName(), item.getPrice(), quantity);
    }

    public Money lineTotal() {
        return unitPrice.times(quantity);
    }
}
