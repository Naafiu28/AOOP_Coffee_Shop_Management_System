package com.naafiu.cafeshop.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Salted PBKDF2. Deliberately slow, so a stolen users table is expensive to guess. */
public final class PasswordHasher {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ROUNDS = 210_000;

    private PasswordHasher() {}

    public static String hash(String plain) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return "pbkdf2$" + ROUNDS + "$" + encode(salt) + "$" + encode(derive(plain, salt, ROUNDS));
    }

    public static boolean verify(String plain, String stored) {
        if (plain == null || stored == null) {
            return false;
        }
        try {
            String[] p = stored.split("\\$");
            if (p.length == 4 && p[0].equals("pbkdf2")) {
                return MessageDigest.isEqual(decode(p[3]), derive(plain, decode(p[2]), Integer.parseInt(p[1])));
            }
            String[] old = stored.split(":"); // accounts made by version 1
            if (old.length == 2) {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                md.update(decode(old[0]));
                return MessageDigest.isEqual(decode(old[1]), md.digest(plain.getBytes(StandardCharsets.UTF_8)));
            }
        } catch (IllegalArgumentException | GeneralSecurityException e) {
            return false;
        }
        return false;
    }

    /** True for hashes that should be replaced at the next successful sign-in. */
    public static boolean isOutdated(String stored) {
        return !stored.startsWith("pbkdf2$" + ROUNDS + "$");
    }

    private static byte[] derive(String plain, byte[] salt, int rounds) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA512").generateSecret(new PBEKeySpec(plain.toCharArray(), salt, rounds, 256)).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("This Java has no PBKDF2", e);
        }
    }

    private static String encode(byte[] bytes) { return Base64.getEncoder().encodeToString(bytes); }

    private static byte[] decode(String text) { return Base64.getDecoder().decode(text); }
}
