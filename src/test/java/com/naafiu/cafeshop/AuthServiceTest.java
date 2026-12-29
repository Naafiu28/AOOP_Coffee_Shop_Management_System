package com.naafiu.cafeshop;

import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.repository.InMemoryUserRepository;
import com.naafiu.cafeshop.security.PasswordHasher;
import com.naafiu.cafeshop.service.AuthService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {
    private AuthService authService;

    @BeforeEach
    void setUp() {
        InMemoryUserRepository repo = new InMemoryUserRepository();
        repo.seedDefaultAdmin();
        authService = new AuthService(repo);
    }

    @Test
    void saltedPasswordHasherProducesUniqueHashesAndVerifies() {
        String h1 = PasswordHasher.hash("secret123");
        String h2 = PasswordHasher.hash("secret123");

        assertNotEquals(h1, h2);
        assertTrue(PasswordHasher.verify("secret123", h1));
        assertTrue(PasswordHasher.verify("secret123", h2));
        assertFalse(PasswordHasher.verify("wrongpass", h1));
    }

    @Test
    void defaultAdminCanLoginAndWrongPasswordFails() {
        Optional<User> ok = authService.login("admin", "admin123");
        assertTrue(ok.isPresent());
        assertEquals(User.Role.ADMIN, ok.get().getRole());

        assertTrue(authService.login("admin", "badpass").isEmpty());
        assertTrue(authService.login("unknown", "admin123").isEmpty());
    }

    @Test
    void registerCreatesUserAndRejectsDuplicateOrShortPassword() {
        User created = authService.register("barista1", "Nadia Rahman", "brew2026", "Pet?", "Milo");
        assertEquals("barista1", created.getUsername());
        assertEquals(User.Role.BARISTA, created.getRole());

        assertThrows(IllegalStateException.class, () ->
                authService.register("barista1", "Dup", "brew2026", "Q", "A"));
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("barista2", "Short", "123", "Q", "A"));
    }

    @Test
    void resetPasswordWorksCaseInsensitivelyOnSecurityAnswer() {
        assertFalse(authService.resetPassword("admin", "latte", "newpass99"));
        assertFalse(authService.resetPassword("admin", "espresso", "123"));
        assertTrue(authService.resetPassword("admin", "ESPRESSO", "newpass99"));

        assertTrue(authService.login("admin", "admin123").isEmpty());
        assertTrue(authService.login("admin", "newpass99").isPresent());
    }
}
