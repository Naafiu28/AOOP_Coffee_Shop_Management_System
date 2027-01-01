package com.naafiu.cafeshop.store;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Picks the store: MySQL when CAFE_DB_URL is set (environment or cafe.properties), otherwise memory. */
public final class Stores {
    /** Where the installed app looks for its settings and keeps saved receipts. */
    public static final Path HOME = Path.of(System.getProperty("user.home"), "Brew and Bean");

    private Stores() {}

    public static Store fromSettings() {
        Properties file = new Properties();
        Path here = Path.of("cafe.properties");
        Path path = Files.isReadable(here) ? here : HOME.resolve("cafe.properties");
        if (Files.isReadable(path)) {
            try (Reader in = Files.newBufferedReader(path)) {
                file.load(in);
            } catch (IOException e) {
                throw new StoreException("cafe.properties could not be read", e);
            }
        }
        String url = setting(file, "CAFE_DB_URL", "");
        Store store = url.isBlank() ? new MemoryStore() : new MySqlStore(url, setting(file, "CAFE_DB_USER", "root"), setting(file, "CAFE_DB_PASSWORD", ""));
        Seed.into(store);
        return store;
    }

    private static String setting(Properties file, String key, String fallback) {
        String env = System.getenv(key);
        return env != null ? env : file.getProperty(key, fallback);
    }
}
