package com.naafiu.cafeshop.pricing;

import com.naafiu.cafeshop.model.Money;
import com.naafiu.cafeshop.model.OrderItem;
import java.math.BigDecimal;
import java.util.List;

/** The arithmetic of an order, in one place. The same cases are checked in Java and in the web demo. */
public record Bill(Money subtotal, String discountLabel, Money discount, Money tax, Money total, Money paid) {
    public static final BigDecimal TAX_RATE = new BigDecimal("0.05");

    public static Bill of(List<OrderItem> items, Discount discount, Money paid) {
        Money subtotal = items.stream().map(OrderItem::lineTotal).reduce(Money.ZERO, Money::plus);
        Money off = discount.on(subtotal);
        if (off.isNegative() || off.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException("The discount does not fit this order.");
        }
        Money taxable = subtotal.minus(off);
        Money tax = taxable.share(TAX_RATE);
        return new Bill(subtotal, discount.label(), off, tax, taxable.plus(tax), paid);
    }

    public Money change() {
        return paid.minus(total);
    }

    public boolean isCovered() {
        return !change().isNegative();
    }
}
