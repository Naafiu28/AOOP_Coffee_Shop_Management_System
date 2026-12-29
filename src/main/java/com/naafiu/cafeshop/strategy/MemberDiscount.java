package com.naafiu.cafeshop.strategy;

public class MemberDiscount implements DiscountStrategy {
    private static final double RATE = 0.15;

    @Override
    public String getLabel() {
        return "Loyalty Member (15%)";
    }

    @Override
    public double computeDiscount(double subtotal) {
        return Math.round(subtotal * RATE * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return getLabel();
    }
}
