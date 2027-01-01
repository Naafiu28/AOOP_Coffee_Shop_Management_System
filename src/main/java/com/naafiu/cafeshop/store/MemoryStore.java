package com.naafiu.cafeshop.store;

import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.model.User;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Supplier;

/** Keeps everything in memory. Good for trying the app and for tests. */
public class MemoryStore implements Store {
    private Map<String, MenuItem> items = new TreeMap<>();
    private Map<String, User> users = new TreeMap<>();
    private List<Order> orders = new ArrayList<>();

    private static String key(String text) {
        return text == null ? "" : text.trim().toUpperCase(Locale.ROOT);
    }

    @Override public List<MenuItem> menu() { return items.values().stream().sorted(Comparator.comparing(MenuItem::getCategory).thenComparing(MenuItem::getId)).toList(); }

    @Override public Optional<MenuItem> findItem(String id) { return Optional.ofNullable(items.get(key(id))); }

    @Override public void saveItem(MenuItem item) { items.put(item.getId(), item); }

    @Override public boolean deleteItem(String id) { return items.remove(key(id)) != null; }

    @Override
    public boolean takeStock(String id, int quantity) {
        MenuItem item = items.get(key(id));
        if (item == null || item.getStock() < quantity) {
            return false;
        }
        saveItem(item.withStock(item.getStock() - quantity));
        return true;
    }

    @Override public List<Order> orders() { return List.copyOf(orders); }

    @Override public void saveOrder(Order order) { orders.add(0, order); }

    @Override public Optional<User> findUser(String username) { return Optional.ofNullable(users.get(key(username))); }

    @Override public void saveUser(User user) { users.put(key(user.username()), user); }

    @Override
    public synchronized <T> T inTransaction(Supplier<T> work) {
        var itemsBefore = new TreeMap<>(items);
        var usersBefore = new TreeMap<>(users);
        var ordersBefore = new ArrayList<>(orders);
        try {
            return work.get();
        } catch (RuntimeException e) {
            items = itemsBefore;
            users = usersBefore;
            orders = ordersBefore;
            throw e;
        }
    }

    @Override public String describe() { return "Practice mode. Orders are forgotten when you close the app."; }
}
