package com.naafiu.cafeshop.service;

import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.repository.UserRepository;
import com.naafiu.cafeshop.security.PasswordHasher;
import java.util.Optional;

public class AuthService {
    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> login(String username, String password) {
        if (username == null || password == null || username.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findByUsername(username)
                .filter(u -> PasswordHasher.verify(password, u.getPasswordHash()));
    }

    public User register(String username, String fullName, String password, String question, String answer) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalStateException("Username already exists: " + username);
        }
        User user = new User(
                username,
                fullName == null || fullName.isBlank() ? username : fullName,
                PasswordHasher.hash(password),
                User.Role.BARISTA,
                question == null || question.isBlank() ? "Default security question" : question,
                PasswordHasher.hash((answer == null ? "" : answer).trim().toLowerCase())
        );
        userRepository.save(user);
        return user;
    }

    public boolean resetPassword(String username, String securityAnswer, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            return false;
        }
        Optional<User> opt = userRepository.findByUsername(username);
        if (opt.isEmpty()) return false;
        User user = opt.get();
        String normalized = (securityAnswer == null ? "" : securityAnswer).trim().toLowerCase();
        if (!PasswordHasher.verify(normalized, user.getSecurityAnswerHash())) {
            return false;
        }
        user.setPasswordHash(PasswordHasher.hash(newPassword));
        userRepository.save(user);
        return true;
    }
}
