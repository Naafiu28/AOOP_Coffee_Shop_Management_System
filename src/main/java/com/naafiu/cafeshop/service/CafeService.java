package com.naafiu.cafeshop.service;

import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.model.OrderItem;
import com.naafiu.cafeshop.repository.MenuRepository;
import com.naafiu.cafeshop.repository.OrderRepository;
import com.naafiu.cafeshop.strategy.DiscountStrategy;
import com.naafiu.cafeshop.strategy.NoDiscount;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Core POS, inventory, and dashboard analytics service.
 */
public class CafeService {
    public static final double TAX_RATE = 0.05;

    private final MenuRepository menuRepository;
    private final OrderRepository orderRepository;

    public CafeService(MenuRepository menuRepository, OrderRepository orderRepository) {
        this.menuRepository = menuRepository;
        this.orderRepository = orderRepository;
    }

    public List<MenuItem> listMenu() {
        return menuRepository.findAll();
    }

    public void saveMenuItem(MenuItem item) {
        menuRepository.save(item);
    }

    public boolean deleteMenuItem(String productId) {
        return menuRepository.deleteByProductId(productId);
    }

    public List<Order> listOrders() {
        return orderRepository.findAll();
    }

    public Order placeOrder(
            String customerName,
            String servedBy,
            List<OrderItem> cartItems,
            DiscountStrategy discountStrategy,
            double amountPaid) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart cannot be empty");
        }
        DiscountStrategy strategy = discountStrategy == null ? new NoDiscount() : discountStrategy;

        double subtotal = round2(cartItems.stream().mapToDouble(OrderItem::getLineTotal).sum());
        double discount = round2(strategy.computeDiscount(subtotal));
        double taxable = Math.max(0.0, subtotal - discount);
        double tax = round2(taxable * TAX_RATE);
        double total = round2(taxable + tax);

        if (amountPaid + 1e-6 < total) {
            throw new IllegalArgumentException(String.format("Insufficient payment: paid $%.2f, total $%.2f", amountPaid, total));
        }

        // Verify combined quantities per product and decrement stock atomically
        Map<String, Integer> requiredByProduct = new LinkedHashMap<>();
        for (OrderItem line : cartItems) {
            requiredByProduct.merge(line.getProductId(), line.getQuantity(), Integer::sum);
        }
        for (Map.Entry<String, Integer> entry : requiredByProduct.entrySet()) {
            MenuItem managed = menuRepository.findByProductId(entry.getKey())
                    .orElseThrow(() -> new IllegalStateException("Product not found: " + entry.getKey()));
            if (managed.getStock() < entry.getValue()) {
                throw new IllegalStateException("Insufficient stock for " + managed.getName());
            }
        }
        for (Map.Entry<String, Integer> entry : requiredByProduct.entrySet()) {
            MenuItem managed = menuRepository.findByProductId(entry.getKey()).orElseThrow();
            managed.decrementStock(entry.getValue());
            menuRepository.save(managed);
        }

        String code = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Order order = new Order(
                code,
                customerName == null || customerName.isBlank() ? "Walk-in Guest" : customerName.trim(),
                servedBy == null || servedBy.isBlank() ? "system" : servedBy.trim(),
                strategy.getLabel(),
                cartItems,
                subtotal,
                discount,
                tax,
                total,
                round2(amountPaid),
                round2(amountPaid - total),
                LocalDateTime.now()
        );
        orderRepository.save(order);
        return order;
    }

    public int getTotalOrdersToday() {
        LocalDate today = LocalDate.now();
        return (int) orderRepository.findAll().stream()
                .filter(o -> o.getCreatedAt().toLocalDate().equals(today))
                .count();
    }

    public double getDailyIncome() {
        LocalDate today = LocalDate.now();
        return round2(orderRepository.findAll().stream()
                .filter(o -> o.getCreatedAt().toLocalDate().equals(today))
                .mapToDouble(Order::getTotalAmount)
                .sum());
    }

    public double getTotalIncome() {
        return round2(orderRepository.findAll().stream()
                .mapToDouble(Order::getTotalAmount)
                .sum());
    }

    public int getTotalUnitsSold() {
        return orderRepository.findAll().stream()
                .mapToInt(Order::getTotalUnits)
                .sum();
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
