package com.naafiu.cafeshop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.naafiu.cafeshop.store.MySqlStore;
import com.naafiu.cafeshop.store.Store;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Needs a server with sql/cafe_schema.sql loaded. It empties the tables, so never point it at a shop's real data. */
@EnabledIfEnvironmentVariable(named = "CAFE_TEST_DB_URL", matches = ".+")
class MySqlStoreTest extends StoreContract {
    private static MySqlStore connect() {
        return new MySqlStore(System.getenv("CAFE_TEST_DB_URL"), System.getenv("CAFE_TEST_DB_USER"), System.getenv("CAFE_TEST_DB_PASSWORD"));
    }

    private static Connection raw() throws SQLException {
        return DriverManager.getConnection(System.getenv("CAFE_TEST_DB_URL"), System.getenv("CAFE_TEST_DB_USER"), System.getenv("CAFE_TEST_DB_PASSWORD"));
    }

    @Override
    Store emptyStore() {
        try (Connection c = raw(); Statement s = c.createStatement()) {
            for (String table : new String[] {"order_items", "orders", "menu_items", "users"}) {
                s.executeUpdate("DELETE FROM " + table);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        return connect();
    }

    @Test
    void ordersSurviveClosingTheApp() {
        var sold = sell("CF-103", 1);
        try (Store nextMorning = connect()) {
            assertEquals(sold, nextMorning.orders().get(0));
        }
    }

    @Test
    void twoTillsCannotSellTheSameLastSlice() throws Exception {
        store.saveItem(item("BK-303").withStock(5));
        var pool = Executors.newFixedThreadPool(8);
        var tries = IntStream.range(0, 20).<Callable<Boolean>>mapToObj(n -> () -> {
            try (Store till = connect()) {
                return till.takeStock("BK-303", 1);
            }
        }).toList();
        int sold = 0;
        for (var result : pool.invokeAll(tries)) {
            sold += result.get() ? 1 : 0;
        }
        pool.shutdown();
        assertEquals(5, sold);
        assertEquals(0, item("BK-303").getStock());
    }

    @Test
    void theSalesViewsAgreeWithTheApp() throws SQLException {
        sell("CF-101", 2);
        sell("CF-102", 3);
        try (Connection c = raw(); Statement s = c.createStatement()) {
            ResultSet day = s.executeQuery("SELECT total_orders, units_sold, takings FROM v_daily_sales");
            assertTrue(day.next());
            assertEquals("2 5 17.40", day.getInt(1) + " " + day.getInt(2) + " " + day.getBigDecimal(3));
            ResultSet top = s.executeQuery("SELECT name, units_sold, sales_before_discount FROM v_top_products");
            assertTrue(top.next());
            assertEquals("Caffe Latte 3 13.50", top.getString(1) + " " + top.getInt(2) + " " + top.getBigDecimal(3));
        }
    }
}
