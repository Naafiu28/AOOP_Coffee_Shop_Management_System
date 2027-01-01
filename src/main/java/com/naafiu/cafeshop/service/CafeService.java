package com.naafiu.cafeshop.service;

import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Money;
import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.model.OrderItem;
import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.pricing.Bill;
import com.naafiu.cafeshop.pricing.Discount;
import com.naafiu.cafeshop.store.Store;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Selling, the menu, and the day's figures. */
public class CafeService {
    private static final String CODE_LETTERS = "23456789ABCDEFGHJKMNPQRSTUVWXYZ"; // no 0/O or 1/I, easier to call out
    private final Store store;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public CafeService(Store store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    public CafeService(Store store) {
        this(store, Clock.systemDefaultZone());
    }

    public List<MenuItem> menu() { return store.menu(); }

    public List<Order> orders() { return store.orders(); }

    public void saveItem(User by, MenuItem item) {
        requireManager(by);
        store.saveItem(item);
    }

    public void deleteItem(User by, String id) {
        requireManager(by);
        store.deleteItem(id);
    }

    private static void requireManager(User by) {
        if (by == null || !by.role().canManage()) {
            throw new IllegalStateException("Only a manager can change the menu.");
        }
    }

    /** Takes the stock and writes the order together. If either fails, neither happens. */
    public Order checkout(Cart cart, Discount discount, Money paid, String customer, User servedBy) {
        if (cart.isEmpty()) {
            throw new IllegalArgumentException("Add something to the order first.");
        }
        List<OrderItem> lines = cart.lines();
        Bill bill = Bill.of(lines, discount, paid);
        if (!bill.isCovered()) {
            throw new IllegalArgumentException("The customer still owes " + Money.ZERO.minus(bill.change()) + ".");
        }
        Order order = new Order(newCode(), customer == null || customer.isBlank() ? "Walk-in" : customer.trim(), servedBy.fullName(), lines, bill, LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS));
        return store.inTransaction(() -> {
            for (OrderItem line : lines) {
                if (!store.takeStock(line.productId(), line.quantity())) {
                    throw new IllegalStateException("There is not enough " + line.name() + " left.");
                }
            }
            store.saveOrder(order);
            return order;
        });
    }

    private String newCode() {
        return random.ints(5, 0, CODE_LETTERS.length()).mapToObj(i -> String.valueOf(CODE_LETTERS.charAt(i))).collect(Collectors.joining());
    }

    public record Sold(String name, int units, Money takings) {}

    public record Day(LocalDate date, int orders, int units, Money takings, List<Sold> best) {}

    public Day today() {
        LocalDate date = LocalDate.now(clock);
        List<Order> list = orders().stream().filter(o -> o.paidAt().toLocalDate().equals(date)).toList();
        List<Sold> best = list.stream().flatMap(o -> o.items().stream())
                .collect(Collectors.toMap(OrderItem::name, l -> new Sold(l.name(), l.quantity(), l.lineTotal()), (a, b) -> new Sold(a.name(), a.units() + b.units(), a.takings().plus(b.takings()))))
                .values().stream().sorted(Comparator.comparingInt(Sold::units).reversed().thenComparing(Sold::name)).toList();
        return new Day(date, list.size(), list.stream().mapToInt(Order::units).sum(), list.stream().map(o -> o.bill().total()).reduce(Money.ZERO, Money::plus), best);
    }
}
