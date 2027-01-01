package com.naafiu.cafeshop.store;

import com.naafiu.cafeshop.model.MenuCategory;
import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Money;
import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.model.OrderItem;
import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.pricing.Bill;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/** Keeps everything in MySQL 8 (see sql/cafe_schema.sql). Every statement is parameterised. */
public class MySqlStore implements Store {
    private final String url;
    private final String user;
    private final String password;
    private Connection connection;
    private boolean inside;

    public MySqlStore(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        open();
    }

    private interface Binder { void bind(PreparedStatement ps) throws SQLException; }

    private interface Mapper<T> { T map(ResultSet rs) throws SQLException; }

    /** Reconnects by itself if MySQL closed an idle connection overnight, but never in the middle of a transaction. */
    private Connection open() {
        try {
            if (connection == null || (!inside && !connection.isValid(2))) {
                connection = DriverManager.getConnection(url, user, password);
            }
            return connection;
        } catch (SQLException e) {
            throw new StoreException("MySQL cannot be reached: " + e.getMessage(), e);
        }
    }

    private <T> List<T> query(String sql, Binder binder, Mapper<T> mapper) {
        try (PreparedStatement ps = open().prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(mapper.map(rs));
                }
                return out;
            }
        } catch (SQLException e) {
            throw new StoreException("MySQL could not answer: " + e.getMessage(), e);
        }
    }

    private int update(String sql, Binder binder) {
        try (PreparedStatement ps = open().prepareStatement(sql)) {
            binder.bind(ps);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new StoreException("MySQL could not save: " + e.getMessage(), e);
        }
    }

    private static MenuItem item(ResultSet rs) throws SQLException {
        return MenuItem.create(MenuCategory.valueOf(rs.getString("category")), rs.getString("prod_id"), rs.getString("name"), Money.of(rs.getBigDecimal("price")),
                rs.getInt("stock"), rs.getBoolean("on_sale"), rs.getString("note"), rs.getString("recipe"));
    }

    @Override
    public List<MenuItem> menu() {
        return query("SELECT * FROM menu_items WHERE deleted_at IS NULL ORDER BY category, prod_id", ps -> {}, MySqlStore::item);
    }

    @Override
    public Optional<MenuItem> findItem(String id) {
        return query("SELECT * FROM menu_items WHERE prod_id = ? AND deleted_at IS NULL", ps -> ps.setString(1, id), MySqlStore::item).stream().findFirst();
    }

    @Override
    public void saveItem(MenuItem i) {
        update("""
                INSERT INTO menu_items (prod_id, name, category, price, stock, on_sale, note, recipe) VALUES (?, ?, ?, ?, ?, ?, ?, ?) AS n
                ON DUPLICATE KEY UPDATE name = n.name, category = n.category, price = n.price, stock = n.stock,
                    on_sale = n.on_sale, note = n.note, recipe = n.recipe, deleted_at = NULL
                """, ps -> {
            ps.setString(1, i.getId());
            ps.setString(2, i.getName());
            ps.setString(3, i.getCategory().name());
            ps.setBigDecimal(4, i.getPrice().toDecimal());
            ps.setInt(5, i.getStock());
            ps.setBoolean(6, i.isOnSale());
            ps.setString(7, i.getNote());
            ps.setString(8, i.getRecipe());
        });
    }

    /** Marked as deleted rather than removed, because old receipts still refer to it. */
    @Override
    public boolean deleteItem(String id) {
        return update("UPDATE menu_items SET deleted_at = NOW() WHERE prod_id = ? AND deleted_at IS NULL", ps -> ps.setString(1, id)) == 1;
    }

    /** The check and the change are one statement, so two tills cannot sell the same last croissant. */
    @Override
    public boolean takeStock(String id, int quantity) {
        return update("UPDATE menu_items SET stock = stock - ? WHERE prod_id = ? AND stock >= ? AND deleted_at IS NULL", ps -> {
            ps.setInt(1, quantity);
            ps.setString(2, id);
            ps.setInt(3, quantity);
        }) == 1;
    }

    @Override
    public List<Order> orders() {
        Map<Long, List<OrderItem>> lines = new LinkedHashMap<>();
        query("SELECT order_id, prod_id, item_name, unit_price, quantity FROM order_items ORDER BY id", ps -> {}, rs -> lines
                .computeIfAbsent(rs.getLong(1), k -> new ArrayList<>())
                .add(new OrderItem(rs.getString(2), rs.getString(3), Money.of(rs.getBigDecimal(4)), rs.getInt(5))));
        return query("SELECT * FROM orders ORDER BY id DESC", ps -> {}, rs -> new Order(rs.getString("order_code"), rs.getString("customer_name"), rs.getString("served_by"),
                lines.getOrDefault(rs.getLong("id"), List.of()),
                new Bill(Money.of(rs.getBigDecimal("subtotal")), rs.getString("discount_type"), Money.of(rs.getBigDecimal("discount_amount")),
                        Money.of(rs.getBigDecimal("tax_amount")), Money.of(rs.getBigDecimal("total_amount")), Money.of(rs.getBigDecimal("amount_paid"))),
                rs.getTimestamp("created_at").toLocalDateTime()));
    }

    @Override
    public void saveOrder(Order o) {
        String sql = "INSERT INTO orders (order_code, customer_name, discount_type, subtotal, discount_amount, tax_amount, total_amount, amount_paid, change_due, served_by, created_at)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = open().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            Bill b = o.bill();
            ps.setString(1, o.code());
            ps.setString(2, o.customer());
            ps.setString(3, b.discountLabel());
            int n = 4;
            for (Money m : List.of(b.subtotal(), b.discount(), b.tax(), b.total(), b.paid(), b.change())) {
                ps.setBigDecimal(n++, m.toDecimal());
            }
            ps.setString(10, o.servedBy());
            ps.setTimestamp(11, Timestamp.valueOf(o.paidAt()));
            ps.executeUpdate();
            try (ResultSet key = ps.getGeneratedKeys()) {
                key.next();
                long id = key.getLong(1);
                for (OrderItem line : o.items()) {
                    update("INSERT INTO order_items (order_id, prod_id, item_name, unit_price, quantity, line_total) VALUES (?, ?, ?, ?, ?, ?)", p -> {
                        p.setLong(1, id);
                        p.setString(2, line.productId());
                        p.setString(3, line.name());
                        p.setBigDecimal(4, line.unitPrice().toDecimal());
                        p.setInt(5, line.quantity());
                        p.setBigDecimal(6, line.lineTotal().toDecimal());
                    });
                }
            }
        } catch (SQLException e) {
            throw new StoreException("MySQL could not save the order: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findUser(String username) {
        if (username == null) {
            return Optional.empty();
        }
        return query("SELECT * FROM users WHERE username = ?", ps -> ps.setString(1, username.trim()), rs -> new User(rs.getString("username"), rs.getString("full_name"),
                rs.getString("password_hash"), User.Role.valueOf(rs.getString("role")), rs.getString("security_question"), rs.getString("security_answer_hash"))).stream().findFirst();
    }

    @Override
    public void saveUser(User u) {
        update("INSERT INTO users (username, full_name, password_hash, role, security_question, security_answer_hash) VALUES (?, ?, ?, ?, ?, ?) AS n"
                + " ON DUPLICATE KEY UPDATE full_name = n.full_name, password_hash = n.password_hash, role = n.role", ps -> {
            ps.setString(1, u.username());
            ps.setString(2, u.fullName());
            ps.setString(3, u.passwordHash());
            ps.setString(4, u.role().name());
            ps.setString(5, u.question());
            ps.setString(6, u.answerHash());
        });
    }

    @Override
    public synchronized <T> T inTransaction(Supplier<T> work) {
        Connection c = open();
        try {
            c.setAutoCommit(false);
            inside = true;
            T result = work.get();
            c.commit();
            return result;
        } catch (SQLException | RuntimeException e) {
            try {
                c.rollback();
            } catch (SQLException ignored) {
                // The connection is gone, and MySQL rolls back by itself when that happens.
            }
            throw e instanceof RuntimeException r ? r : new StoreException("MySQL could not finish: " + e.getMessage(), e);
        } finally {
            inside = false;
            try {
                c.setAutoCommit(true);
            } catch (SQLException ignored) {
                connection = null;
            }
        }
    }

    @Override public String describe() { return "Saved in MySQL."; }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException ignored) {
            // Nothing left to save.
        }
    }
}
