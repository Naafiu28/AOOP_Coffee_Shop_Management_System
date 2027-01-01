package com.naafiu.cafeshop.service;

import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.security.PasswordHasher;
import com.naafiu.cafeshop.store.Store;
import java.util.Locale;
import java.util.Optional;

public class AuthService {
    private final Store store;

    public AuthService(Store store) {
        this.store = store;
    }

    public Optional<User> login(String username, String password) {
        Optional<User> user = store.findUser(username).filter(u -> PasswordHasher.verify(password, u.passwordHash()));
        user.filter(u -> PasswordHasher.isOutdated(u.passwordHash())).ifPresent(u -> store.saveUser(u.withPassword(PasswordHasher.hash(password))));
        return user;
    }

    /** New accounts are always baristas. An admin can raise the role later. */
    public User register(String username, String fullName, String password, String question, String answer) {
        if (username == null || !username.trim().matches("[A-Za-z0-9._-]{3,40}")) {
            throw new IllegalArgumentException("Choose a username of 3 to 40 letters, digits, dots or dashes.");
        }
        checkPassword(password);
        if (question == null || question.isBlank() || normal(answer).length() < 2) {
            throw new IllegalArgumentException("Write a security question and its answer. They are the only way to reset your password.");
        }
        if (store.findUser(username).isPresent()) {
            throw new IllegalStateException("The username " + username.trim() + " is taken.");
        }
        User user = new User(username, fullName == null || fullName.isBlank() ? username : fullName, PasswordHasher.hash(password), User.Role.BARISTA, question.trim(), PasswordHasher.hash(normal(answer)));
        store.saveUser(user);
        return user;
    }

    public Optional<String> questionFor(String username) {
        return store.findUser(username).map(User::question);
    }

    public boolean resetPassword(String username, String answer, String newPassword) {
        checkPassword(newPassword);
        Optional<User> user = store.findUser(username).filter(u -> !normal(answer).isEmpty() && PasswordHasher.verify(normal(answer), u.answerHash()));
        user.ifPresent(u -> store.saveUser(u.withPassword(PasswordHasher.hash(newPassword))));
        return user.isPresent();
    }

    private static void checkPassword(String password) {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("The password needs at least 6 characters.");
        }
    }

    private static String normal(String answer) {
        return answer == null ? "" : answer.trim().toLowerCase(Locale.ROOT);
    }
}
