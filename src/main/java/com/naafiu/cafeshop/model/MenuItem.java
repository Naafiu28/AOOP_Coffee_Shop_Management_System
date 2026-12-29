package com.naafiu.cafeshop.model;

/**
 * Abstract base class representing any sellable item on the cafe menu.
 * Demonstrates encapsulation and polymorphism across drink and bakery subclasses.
 */
public abstract class MenuItem {
    private final String productId;
    private String name;
    private double price;
    private int stock;
    private boolean available;

    protected MenuItem(String productId, String name, double price, int stock, boolean available) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID must not be empty");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        this.productId = productId.trim();
        this.name = name.trim();
        this.price = price;
        this.stock = stock;
        this.available = available;
    }

    public abstract MenuCategory getCategory();

    public abstract String getPreparationNote();

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty");
        }
        this.name = name.trim();
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        this.stock = stock;
    }

    public void decrementStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (quantity > stock) {
            throw new IllegalStateException("Insufficient stock for " + name + " (available: " + stock + ")");
        }
        this.stock -= quantity;
        if (this.stock == 0) {
            this.available = false;
        }
    }

    public boolean isAvailable() {
        return available && stock > 0;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return String.format("%s - %s ($%.2f)", productId, name, price);
    }
}
