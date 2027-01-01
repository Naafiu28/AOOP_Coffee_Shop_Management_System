package com.naafiu.cafeshop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.security.PasswordHasher;
import com.naafiu.cafeshop.service.AuthService;
import com.naafiu.cafeshop.store.MemoryStore;
import com.naafiu.cafeshop.store.Seed;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthServiceTest {
    private final MemoryStore store = new MemoryStore();
    private final AuthService auth = new AuthService(store);

    @BeforeEach
    void seed() {
        Seed.into(store);
    }

    @Test
    void demoAccountsWork() {
        assertEquals("Nadia Karim", auth.login("admin", "admin123").orElseThrow().fullName());
        assertEquals(User.Role.BARISTA, auth.login(" Barista ", "barista123").orElseThrow().role());
        assertTrue(auth.login("admin", "Admin123").isEmpty());
        assertTrue(auth.login("nobody", "admin123").isEmpty());
        assertTrue(auth.login(null, null).isEmpty());
    }

    @Test
    void nobodyCanSignUpAsAManager() {
        assertFalse(auth.register("rafi", "Rafi", "secret1", "First pet?", "Mini").role().canManage());
    }

    @Test
    void anEmptyAnswerNeverResetsAPassword() {
        assertThrows(IllegalArgumentException.class, () -> auth.register("rafi", "Rafi", "secret1", "", ""));
        assertThrows(IllegalArgumentException.class, () -> auth.register("rafi", "Rafi", "secret1", "First pet?", "  "));
        auth.register("rafi", "Rafi", "secret1", "First pet?", "Mini");
        assertFalse(auth.resetPassword("rafi", "", "hacked1"));
        assertFalse(auth.resetPassword("rafi", null, "hacked1"));
        assertTrue(auth.resetPassword("rafi", " MINI ", "better1"));
        assertTrue(auth.login("rafi", "better1").isPresent());
    }

    @Test
    void usernamesAreCheckedAndUnique() {
        assertThrows(IllegalArgumentException.class, () -> auth.register("a b", "A", "secret1", "First pet?", "Mini"));
        assertThrows(IllegalArgumentException.class, () -> auth.register("rafi", "Rafi", "short", "First pet?", "Mini"));
        assertThrows(IllegalStateException.class, () -> auth.register("ADMIN", "Me", "secret1", "First pet?", "Mini"));
    }

    @Test
    void passwordsFromVersionOneStillWorkAndAreUpgraded() throws Exception {
        byte[] salt = {1, 2, 3, 4, 5, 6, 7, 8};
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt);
        String old = Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(md.digest("latte99".getBytes(StandardCharsets.UTF_8)));
        store.saveUser(new User("mitu", "Mitu", old, User.Role.BARISTA, "Q", PasswordHasher.hash("a1")));
        assertTrue(auth.login("mitu", "latte98").isEmpty());
        assertTrue(auth.login("mitu", "latte99").isPresent());
        assertTrue(store.findUser("mitu").orElseThrow().passwordHash().startsWith("pbkdf2$"));
        assertTrue(auth.login("mitu", "latte99").isPresent());
    }

    @Test
    void theSamePasswordNeverHasTheSameHash() {
        assertNotEquals(PasswordHasher.hash("espresso"), PasswordHasher.hash("espresso"));
        assertFalse(PasswordHasher.verify("espresso", "not a hash"));
    }
}
