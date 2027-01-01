package com.naafiu.cafeshop.model;

/**
 * Anything the cafe sells. Subclasses decide how it is prepared and served.
 * Items are immutable: editing one creates a new object, so open orders never change under the barista's hands.
 */
public abstract sealed class MenuItem permits Drink, BakeryItem {
    private final String id;
    private final String name;
    private final Money price;
    private final int stock;
    private final boolean onSale;
    private final String note;

    protected MenuItem(String id, String name, Money price, int stock, boolean onSale, String note) {
        this.id = required(id, "Product code").toUpperCase(java.util.Locale.ROOT);
        this.name = required(name, "Name");
        if (price == null || price.isNegative()) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.price = price;
        this.stock = stock;
        this.onSale = onSale;
        this.note = note == null ? "" : note.trim();
    }

    /** Builds the right subclass for a category. */
    public static MenuItem create(MenuCategory category, String id, String name, Money price, int stock, boolean onSale, String note, String recipe) {
        return switch (category) {
            case HOT_COFFEE -> new HotCoffee(id, name, price, stock, onSale, note, Layer.parse(recipe));
            case COLD_DRINK -> new ColdDrink(id, name, price, stock, onSale, note, Layer.parse(recipe));
            case BAKERY -> new BakeryItem(id, name, price, stock, onSale, note);
        };
    }

    public abstract MenuCategory getCategory();

    /** What the barista should do, different for every kind of item. */
    public abstract String getPreparation();

    public abstract String getRecipe();

    public MenuItem withStock(int newStock) {
        return create(getCategory(), id, name, price, newStock, onSale, note, getRecipe());
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Money getPrice() { return price; }
    public int getStock() { return stock; }
    public boolean isOnSale() { return onSale; }
    public String getNote() { return note; }

    /** Can be sold right now. Selling out does not switch the item off, so restocking is enough to bring it back. */
    public boolean isAvailable() {
        return onSale && stock > 0;
    }

    private static String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return id + " " + name + " " + price;
    }
}
