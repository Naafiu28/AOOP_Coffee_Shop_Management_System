package com.naafiu.cafeshop.store;

import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.model.User;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** Repository pattern: everything the cafe remembers. The services never know whether it is MySQL or memory. */
public interface Store extends AutoCloseable {
    /** Shelf by shelf, then by code. */
    List<MenuItem> menu();

    Optional<MenuItem> findItem(String id);

    void saveItem(MenuItem item);

    boolean deleteItem(String id);

    /** Takes stock only if there is enough left. Returns false, and changes nothing, if there is not. */
    boolean takeStock(String id, int quantity);

    /** Newest first. */
    List<Order> orders();

    void saveOrder(Order order);

    Optional<User> findUser(String username);

    void saveUser(User user);

    /** Runs the work completely or not at all. */
    <T> T inTransaction(Supplier<T> work);

    /** Shown in the window, so staff can tell whether orders are being kept. */
    String describe();

    @Override
    default void close() {}
}
