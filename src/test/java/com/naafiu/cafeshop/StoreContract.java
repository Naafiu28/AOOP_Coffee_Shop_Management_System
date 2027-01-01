package com.naafiu.cafeshop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.naafiu.cafeshop.model.MenuCategory;
import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Money;
import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.pricing.Discount;
import com.naafiu.cafeshop.service.CafeService;
import com.naafiu.cafeshop.service.Cart;
import com.naafiu.cafeshop.store.Seed;
import com.naafiu.cafeshop.store.Store;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What any store has to get right. Runs once against memory and once against a real MySQL server. */
abstract class StoreContract {
    static final ZoneId DHAKA = ZoneId.of("Asia/Dhaka");
    static final Clock NOON = Clock.fixed(Instant.parse("2026-12-16T06:00:00Z"), DHAKA);
    Store store;
    CafeService cafe;
    User admin;
    User barista;

    abstract Store emptyStore();

    @BeforeEach
    void open() {
        store = emptyStore();
        Seed.into(store);
        cafe = new CafeService(store, NOON);
        admin = store.findUser("admin").orElseThrow();
        barista = store.findUser("barista").orElseThrow();
    }

    @AfterEach
    void close() {
        store.close();
    }

    MenuItem item(String id) {
        return store.findItem(id).orElseThrow();
    }

    Order sell(String id, int quantity) {
        Cart cart = new Cart();
        cart.add(item(id), quantity);
        return cafe.checkout(cart, Discount.MEMBER, Money.of("500"), "Tania", barista);
    }

    @Test
    void firstRunFillsTheMenuAndLaterRunsLeaveItAlone() {
        assertEquals(10, store.menu().size());
        store.deleteItem("BK-303");
        Seed.into(store);
        assertEquals(9, store.menu().size());
    }

    @Test
    void menuItemsComeBackAsTheSubclassTheyWentInAs() {
        assertEquals(Seed.menu().stream().map(i -> i.getClass().getSimpleName() + i + i.getRecipe() + i.getNote()).sorted().toList(),
                store.menu().stream().map(i -> i.getClass().getSimpleName() + i + i.getRecipe() + i.getNote()).sorted().toList());
    }

    @Test
    void aSaleTakesStockAndIsRemembered() {
        Order sold = sell("CF-102", 3);
        assertEquals(42, item("CF-102").getStock());
        assertEquals(List.of(sold), store.orders());
        assertEquals("$12.04", sold.bill().total().toString());
    }

    @Test
    void changingAPriceDoesNotRewriteOldReceipts() {
        Order sold = sell("CF-101", 2);
        cafe.saveItem(admin, MenuItem.create(MenuCategory.HOT_COFFEE, "CF-101", "Ristretto", Money.of("9.99"), 50, true, "", "espresso 1"));
        assertEquals(sold, store.orders().get(0));
        assertEquals("Classic Espresso", store.orders().get(0).items().get(0).name());
    }

    @Test
    void aFailedOrderChangesNothing() {
        Cart cart = new Cart();
        cart.add(item("CF-101"), 2);
        cart.add(item("BK-303"), 18);
        store.takeStock("BK-303", 1); // somebody else buys a slice first
        assertThrows(IllegalStateException.class, () -> cafe.checkout(cart, Discount.NONE, Money.of("500"), "", barista));
        assertEquals(50, item("CF-101").getStock());
        assertTrue(store.orders().isEmpty());
    }

    @Test
    void soldOutItemsComeBackWhenRestocked() {
        sell("BK-303", 18);
        assertFalse(item("BK-303").isAvailable());
        cafe.saveItem(admin, item("BK-303").withStock(6));
        assertTrue(item("BK-303").isAvailable());
    }

    @Test
    void anItemThatHasBeenSoldCanStillBeDeletedAndAddedAgain() {
        sell("BK-301", 1);
        cafe.deleteItem(admin, "BK-301");
        assertTrue(store.findItem("BK-301").isEmpty());
        assertFalse(store.takeStock("BK-301", 1));
        assertEquals("Butter Croissant", store.orders().get(0).items().get(0).name());
        cafe.saveItem(admin, MenuItem.create(MenuCategory.BAKERY, "BK-301", "Almond Croissant", Money.of("4"), 5, true, "", ""));
        assertEquals("Almond Croissant", item("BK-301").getName());
    }

    @Test
    void onlyManagersChangeTheMenu() {
        MenuItem free = item("CF-101").withStock(999);
        assertThrows(IllegalStateException.class, () -> cafe.saveItem(barista, free));
        assertThrows(IllegalStateException.class, () -> cafe.deleteItem(barista, "CF-101"));
        assertEquals(50, item("CF-101").getStock());
    }

    @Test
    void todayCountsOnlyToday() {
        Cart cart = new Cart();
        cart.add(item("CF-101"), 1);
        new CafeService(store, Clock.offset(NOON, java.time.Duration.ofHours(-13))).checkout(cart, Discount.NONE, Money.of("5"), "", barista);
        sell("CF-101", 2);
        sell("CF-102", 3);
        CafeService.Day day = cafe.today();
        assertEquals(LocalDate.of(2026, 12, 16), day.date());
        assertEquals(List.of(2, 5), List.of(day.orders(), day.units()));
        assertEquals("$17.40", day.takings().toString());
        assertEquals(List.of("Caffe Latte", "Classic Espresso"), day.best().stream().map(CafeService.Sold::name).toList());
    }
}
