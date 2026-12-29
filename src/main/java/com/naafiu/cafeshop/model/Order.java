package com.naafiu.cafeshop.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public class Order {
    private final String orderCode;
    private final String customerName;
    private final String servedBy;
    private final String discountLabel;
    private final List<OrderItem> items;
    private final double subtotal;
    private final double discountAmount;
    private final double taxAmount;
    private final double totalAmount;
    private final double amountPaid;
    private final double changeDue;
    private final LocalDateTime createdAt;

    public Order(
            String orderCode,
            String customerName,
            String servedBy,
            String discountLabel,
            List<OrderItem> items,
            double subtotal,
            double discountAmount,
            double taxAmount,
            double totalAmount,
            double amountPaid,
            double changeDue,
            LocalDateTime createdAt) {
        this.orderCode = orderCode;
        this.customerName = customerName;
        this.servedBy = servedBy;
        this.discountLabel = discountLabel;
        this.items = List.copyOf(items);
        this.subtotal = subtotal;
        this.discountAmount = discountAmount;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
        this.amountPaid = amountPaid;
        this.changeDue = changeDue;
        this.createdAt = createdAt;
    }

    public String getOrderCode() { return orderCode; }
    public String getCustomerName() { return customerName; }
    public String getServedBy() { return servedBy; }
    public String getDiscountLabel() { return discountLabel; }
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }
    public double getSubtotal() { return subtotal; }
    public double getDiscountAmount() { return discountAmount; }
    public double getTaxAmount() { return taxAmount; }
    public double getTotalAmount() { return totalAmount; }
    public double getAmountPaid() { return amountPaid; }
    public double getChangeDue() { return changeDue; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public int getTotalUnits() {
        return items.stream().mapToInt(OrderItem::getQuantity).sum();
    }
}
