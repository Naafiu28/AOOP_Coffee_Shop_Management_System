package com.naafiu.cafeshop.strategy;

public class NoDiscount implements DiscountStrategy {
    @Override
    public String getLabel() {
        return "Standard (0%)";
    }

    @Override
    public double computeDiscount(double subtotal) {
        return 0.0;
    }

    @Override
    public String toString() {
        return getLabel();
    }
}
