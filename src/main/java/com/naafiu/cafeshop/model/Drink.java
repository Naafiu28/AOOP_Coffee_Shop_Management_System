package com.naafiu.cafeshop.model;

import java.util.List;

/** A drink built from layers, which the counter screen draws as a cut through the cup. */
public abstract sealed class Drink extends MenuItem permits HotCoffee, ColdDrink {
    private final List<Layer> layers;

    protected Drink(String id, String name, Money price, int stock, boolean onSale, String note, List<Layer> layers) {
        super(id, name, price, stock, onSale, note);
        this.layers = List.copyOf(layers);
    }

    public List<Layer> getLayers() {
        return layers;
    }

    @Override
    public String getRecipe() {
        return Layer.write(layers);
    }
}
