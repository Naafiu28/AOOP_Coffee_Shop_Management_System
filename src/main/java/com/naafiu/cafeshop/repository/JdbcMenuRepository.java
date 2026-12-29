package com.naafiu.cafeshop.repository;

import com.naafiu.cafeshop.model.BakeryItem;
import com.naafiu.cafeshop.model.ColdDrink;
import com.naafiu.cafeshop.model.CoffeeBeverage;
import com.naafiu.cafeshop.model.MenuItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Parameterized JDBC MySQL implementation of MenuRepository.
 * Matches sql/cafe_schema.sql for live university database demos.
 */
public class JdbcMenuRepository implements MenuRepository {

    @Override
    public List<MenuItem> findAll() {
        String sql = "SELECT prod_id, name, category, price, stock, status, attribute_note FROM menu_items ORDER BY prod_id";
        List<MenuItem> items = new ArrayList<>();
        try (Connection conn = DatabaseConfig.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch menu items from MySQL", e);
        }
        return items;
    }

    @Override
    public Optional<MenuItem> findByProductId(String productId) {
        String sql = "SELECT prod_id, name, category, price, stock, status, attribute_note FROM menu_items WHERE prod_id = ?";
        try (Connection conn = DatabaseConfig.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find menu item: " + productId, e);
        }
    }

    @Override
    public void save(MenuItem item) {
        String sql = """
            INSERT INTO menu_items (prod_id, name, category, price, stock, status, attribute_note)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                name = VALUES(name),
                category = VALUES(category),
                price = VALUES(price),
                stock = VALUES(stock),
                status = VALUES(status),
                attribute_note = VALUES(attribute_note)
            """;
        try (Connection conn = DatabaseConfig.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getProductId());
            ps.setString(2, item.getName());
            ps.setString(3, item.getCategory().name());
            ps.setDouble(4, item.getPrice());
            ps.setInt(5, item.getStock());
            ps.setString(6, item.isAvailable() ? "AVAILABLE" : "UNAVAILABLE");
            ps.setString(7, extractNote(item));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save menu item: " + item.getProductId(), e);
        }
    }

    @Override
    public boolean deleteByProductId(String productId) {
        String sql = "DELETE FROM menu_items WHERE prod_id = ?";
        try (Connection conn = DatabaseConfig.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete menu item: " + productId, e);
        }
    }

    private MenuItem mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("prod_id");
        String name = rs.getString("name");
        String category = rs.getString("category");
        double price = rs.getDouble("price");
        int stock = rs.getInt("stock");
        boolean available = "AVAILABLE".equalsIgnoreCase(rs.getString("status"));
        String note = rs.getString("attribute_note");

        return switch (category) {
            case "COLD_DRINK" -> new ColdDrink(id, name, price, stock, available, note);
            case "BAKERY" -> new BakeryItem(id, name, price, stock, available, note);
            default -> new CoffeeBeverage(id, name, price, stock, available, note);
        };
    }

    private String extractNote(MenuItem item) {
        if (item instanceof CoffeeBeverage cb) return cb.getRoastNote();
        if (item instanceof ColdDrink cd) return cd.getSizeNote();
        if (item instanceof BakeryItem bi) return bi.getFreshnessNote();
        return "";
    }
}
