package com.naafiu.cafeshop.strategy;

public class StudentDiscount implements DiscountStrategy {
    private static final double RATE = 0.10;

    @Override
    public String getLabel() {
        return "Student (10%)";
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
