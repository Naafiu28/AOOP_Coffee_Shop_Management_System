package com.naafiu.cafeshop.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC MySQL connection helper driven by environment variables (no hardcoded secrets).
 */
public final class DatabaseConfig {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/cafe_shop?useSSL=false&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";

    private DatabaseConfig() {}

    public static String getUrl() {
        return System.getenv().getOrDefault("CAFE_DB_URL", DEFAULT_URL);
    }

    public static String getUser() {
        return System.getenv().getOrDefault("CAFE_DB_USER", DEFAULT_USER);
    }

    public static String getPassword() {
        return System.getenv().getOrDefault("CAFE_DB_PASSWORD", "");
    }

    public static Connection openConnection() throws SQLException {
        return DriverManager.getConnection(getUrl(), getUser(), getPassword());
    }
}
