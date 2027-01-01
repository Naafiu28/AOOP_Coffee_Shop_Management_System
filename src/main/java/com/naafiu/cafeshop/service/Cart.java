package com.naafiu.cafeshop.service;

import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Money;
import com.naafiu.cafeshop.model.OrderItem;
import com.naafiu.cafeshop.pricing.Bill;
import com.naafiu.cafeshop.pricing.Discount;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The order being put together. Adding the same item twice raises its quantity, and never above what is in stock. */
public class Cart {
    private final Map<String, MenuItem> items = new LinkedHashMap<>();
    private final Map<String, Integer> counts = new LinkedHashMap<>();

    public void add(MenuItem item, int quantity) {
        set(item, counts.getOrDefault(item.getId(), 0) + quantity);
    }

    public void set(MenuItem item, int quantity) {
        if (quantity <= 0) {
            items.remove(item.getId());
            counts.remove(item.getId());
            return;
        }
        if (!item.isAvailable() || quantity > item.getStock()) {
            throw new IllegalStateException(item.isAvailable() ? "Only " + item.getStock() + " " + item.getName() + " left." : item.getName() + " is sold out.");
        }
        items.put(item.getId(), item);
        counts.put(item.getId(), quantity);
    }

    public MenuItem item(String id) { return items.get(id); }

    public int count(String id) { return counts.getOrDefault(id, 0); }

    public boolean isEmpty() { return items.isEmpty(); }

    public void clear() {
        items.clear();
        counts.clear();
    }

    public List<OrderItem> lines() {
        return items.values().stream().map(i -> OrderItem.of(i, counts.get(i.getId()))).toList();
    }

    public Bill bill(Discount discount, Money paid) {
        return Bill.of(lines(), discount, paid);
    }
}
