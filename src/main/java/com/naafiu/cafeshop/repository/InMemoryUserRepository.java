package com.naafiu.cafeshop.repository;

import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.security.PasswordHasher;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> users = new LinkedHashMap<>();

    public void seedDefaultAdmin() {
        save(new User(
                "admin",
                "Cafe Administrator",
                PasswordHasher.hash("admin123"),
                User.Role.ADMIN,
                "What is your favorite roast?",
                PasswordHasher.hash("espresso")
        ));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        if (username == null) return Optional.empty();
        return Optional.ofNullable(users.get(username.trim().toLowerCase()));
    }

    @Override
    public void save(User user) {
        users.put(user.getUsername(), user);
    }
}
