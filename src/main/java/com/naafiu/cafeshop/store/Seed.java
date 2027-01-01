package com.naafiu.cafeshop.store;

import com.naafiu.cafeshop.model.MenuCategory;
import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Money;
import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.security.PasswordHasher;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/** First-run data. The menu lives in menu.csv, which the web demo uses too. */
public final class Seed {
    private Seed() {}

    public static List<MenuItem> menu() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(Seed.class.getResourceAsStream("/menu.csv"), "menu.csv is missing"), StandardCharsets.UTF_8))) {
            return in.lines().skip(1).filter(l -> !l.isBlank()).map(line -> {
                String[] f = line.split(",", 7);
                return MenuItem.create(MenuCategory.valueOf(f[1]), f[0], f[2], Money.of(f[3]), Integer.parseInt(f[4]), true, f[5], f[6]);
            }).toList();
        } catch (IOException e) {
            throw new StoreException("menu.csv could not be read", e);
        }
    }

    public static List<User> users() {
        return List.of(
                user("admin", "Nadia Karim", "admin123", User.Role.ADMIN, "espresso"),
                user("barista", "Rafi Hasan", "barista123", User.Role.BARISTA, "latte"));
    }

    private static User user(String name, String fullName, String password, User.Role role, String answer) {
        return new User(name, fullName, PasswordHasher.hash(password), role, "Which drink do you order most?", PasswordHasher.hash(answer));
    }

    /** Fills an empty store and leaves one that is in use alone. */
    public static void into(Store store) {
        store.inTransaction(() -> {
            if (store.menu().isEmpty()) {
                menu().forEach(store::saveItem);
            }
            if (store.findUser("admin").isEmpty()) {
                users().forEach(store::saveUser);
            }
            return null;
        });
    }
}
