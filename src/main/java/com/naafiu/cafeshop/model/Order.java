package com.naafiu.cafeshop.model;

import com.naafiu.cafeshop.pricing.Bill;
import java.time.LocalDateTime;
import java.util.List;

/** A paid order. */
public record Order(String code, String customer, String servedBy, List<OrderItem> items, Bill bill, LocalDateTime paidAt) {
    public Order {
        items = List.copyOf(items);
    }

    public int units() {
        return items.stream().mapToInt(OrderItem::quantity).sum();
    }
}
