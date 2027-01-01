package com.naafiu.cafeshop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.naafiu.cafeshop.model.Drink;
import com.naafiu.cafeshop.model.Layer;
import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Money;
import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.model.OrderItem;
import com.naafiu.cafeshop.pricing.Bill;
import com.naafiu.cafeshop.pricing.Discount;
import com.naafiu.cafeshop.service.CafeService;
import com.naafiu.cafeshop.service.Cart;
import com.naafiu.cafeshop.service.Receipt;
import com.naafiu.cafeshop.store.MemoryStore;
import com.naafiu.cafeshop.store.Seed;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class CounterTest {
    private final MemoryStore store = new MemoryStore();

    CounterTest() {
        Seed.into(store);
    }

    @Test
    void theCartMergesRepeatsAndStopsAtTheStock() {
        MenuItem cheesecake = store.findItem("bk-303").orElseThrow();
        Cart cart = new Cart();
        cart.add(cheesecake, 1);
        cart.add(cheesecake, 2);
        assertEquals(1, cart.lines().size());
        assertEquals(3, cart.count("BK-303"));
        assertThrows(IllegalStateException.class, () -> cart.add(cheesecake, 16));
        cart.add(cheesecake, -3);
        assertTrue(cart.isEmpty());
    }

    @Test
    void anOrderMustBePaidForAndNotEmpty() {
        CafeService cafe = new CafeService(store);
        var rafi = store.findUser("barista").orElseThrow();
        assertThrows(IllegalArgumentException.class, () -> cafe.checkout(new Cart(), Discount.NONE, Money.of("5"), "", rafi));
        Cart cart = new Cart();
        cart.add(store.findItem("CF-101").orElseThrow(), 1);
        var short5 = assertThrows(IllegalArgumentException.class, () -> cafe.checkout(cart, Discount.NONE, Money.of("3.10"), "", rafi));
        assertEquals("The customer still owes $0.05.", short5.getMessage());
        assertEquals(50, store.findItem("CF-101").orElseThrow().getStock());
    }

    @Test
    void recipesSurviveBeingWrittenAndRead() {
        Drink macchiato = (Drink) store.findItem("CF-104").orElseThrow();
        assertEquals(List.of("vanilla", "milk", "espresso", "foam", "caramel"), macchiato.getLayers().stream().map(Layer::ingredient).toList());
        assertEquals("vanilla 1|milk 5|espresso 2|foam 1|caramel 0.5", macchiato.getRecipe());
    }

    @Test
    void theReceiptIsTheSameEverywhere() throws IOException {
        List<OrderItem> lines = List.of(new OrderItem("CF-102", "Caffe Latte", new Money(450), 2), new OrderItem("BK-301", "Butter Croissant", new Money(350), 1));
        Order order = new Order("K7M2P", "Tania", "Rafi Hasan", lines, Bill.of(lines, Discount.STUDENT, Money.of("20")), LocalDateTime.of(2026, 12, 16, 9, 5));
        String expected = Files.readString(Path.of("src/test/resources/receipt.txt"));
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("bn-BD"));
            assertEquals(expected, Receipt.print(order));
        } finally {
            Locale.setDefault(before);
        }
        Path file = Receipt.save(order, Files.createTempDirectory("receipts"));
        assertEquals("K7M2P.txt", file.getFileName().toString());
        assertEquals(expected, Files.readString(file));
    }
}
