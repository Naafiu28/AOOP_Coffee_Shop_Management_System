package com.naafiu.cafeshop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.naafiu.cafeshop.model.Money;
import com.naafiu.cafeshop.pricing.Discount;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class MoneyTest {
    @Test
    void everyMemberDiscountUpTo200DollarsIsRightToTheCent() {
        for (int cents = 0; cents <= 20_000; cents++) {
            long expected = new BigDecimal(cents).multiply(new BigDecimal("0.15")).setScale(0, RoundingMode.HALF_UP).longValue();
            assertEquals(expected, Discount.MEMBER.on(new Money(cents)).cents());
        }
    }

    @Test
    void readsWhatStaffType() {
        assertEquals(new Money(350), Money.of("3.5"));
        assertEquals(new Money(350), Money.of("৩.৫০"));
        assertEquals(new Money(125_000), Money.of(" $1,250 "));
        assertThrows(NumberFormatException.class, () -> Money.of("three"));
        assertThrows(NumberFormatException.class, () -> Money.of(""));
    }

    @Test
    void looksTheSameOnAComputerSetToBangla() {
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("bn-BD"));
            assertEquals("$3.05", new Money(305).toString());
            assertEquals("-$0.50", new Money(-50).toString());
        } finally {
            Locale.setDefault(before);
        }
    }
}
