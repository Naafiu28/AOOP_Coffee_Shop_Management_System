package com.naafiu.cafeshop.strategy;

/**
 * Strategy pattern interface for pluggable cafe discount policies.
 */
public interface DiscountStrategy {
    String getLabel();

    double computeDiscount(double subtotal);
}
