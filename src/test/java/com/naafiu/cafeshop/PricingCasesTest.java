package com.naafiu.cafeshop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Money;
import com.naafiu.cafeshop.model.OrderItem;
import com.naafiu.cafeshop.pricing.Bill;
import com.naafiu.cafeshop.pricing.Discount;
import com.naafiu.cafeshop.store.Seed;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** The same file is checked against the web demo by tests/demo.test.mjs, so the two can never disagree about a price. */
class PricingCasesTest {
    private static final Map<String, Discount> DISCOUNTS = Map.of("NONE", Discount.NONE, "STUDENT", Discount.STUDENT, "MEMBER", Discount.MEMBER);

    @Test
    void sharedCases() throws IOException {
        Map<String, MenuItem> menu = Seed.menu().stream().collect(Collectors.toMap(MenuItem::getId, Function.identity()));
        List<String> rows = Files.readAllLines(Path.of("src/test/resources/pricing-cases.csv"));
        assertEquals(8, rows.size());
        for (String row : rows.subList(1, rows.size())) {
            String[] f = row.split(",");
            List<OrderItem> lines = Arrays.stream(f[0].split(";")).map(l -> OrderItem.of(menu.get(l.split("x")[0]), Integer.parseInt(l.split("x")[1]))).toList();
            Bill bill = Bill.of(lines, DISCOUNTS.get(f[1]), Money.of(f[2]));
            assertEquals(List.of("$" + f[3], "$" + f[4], "$" + f[5], "$" + f[6], "$" + f[7]),
                    List.of(bill.subtotal().toString(), bill.discount().toString(), bill.tax().toString(), bill.total().toString(), bill.change().toString()), row);
        }
    }

    @Test
    void aNewDiscountIsJustAnotherStrategy() {
        List<OrderItem> lines = List.of(new OrderItem("X", "Anything", new Money(1000), 1));
        Discount twoOff = new Discount() {
            @Override public String label() { return "$2 off"; }
            @Override public Money on(Money subtotal) { return new Money(200); }
        };
        assertEquals(new Money(840), Bill.of(lines, twoOff, Money.ZERO).total());
        Discount tooMuch = new Discount.Percent("Broken", "1.2");
        assertThrows(IllegalArgumentException.class, () -> Bill.of(lines, tooMuch, Money.ZERO));
    }
}
