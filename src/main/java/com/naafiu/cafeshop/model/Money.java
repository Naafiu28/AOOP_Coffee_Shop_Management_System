package com.naafiu.cafeshop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** An exact amount of money in whole cents. Immutable, so an amount on a receipt can never change later. */
public record Money(long cents) implements Comparable<Money> {
    public static final Money ZERO = new Money(0);

    public static Money of(String text) {
        return of(new BigDecimal(latinDigits(text).replace("$", "").replace(",", "").trim()));
    }

    public static Money of(BigDecimal amount) {
        return new Money(amount.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact());
    }

    public Money plus(Money other) {
        return new Money(Math.addExact(cents, other.cents));
    }

    public Money minus(Money other) {
        return new Money(Math.subtractExact(cents, other.cents));
    }

    public Money times(int quantity) {
        return new Money(Math.multiplyExact(cents, quantity));
    }

    /** A share such as 0.15, rounded half up to the nearest cent. */
    public Money share(BigDecimal rate) {
        return new Money(BigDecimal.valueOf(cents).multiply(rate).setScale(0, RoundingMode.HALF_UP).longValueExact());
    }

    public BigDecimal toDecimal() {
        return BigDecimal.valueOf(cents, 2);
    }

    public boolean isNegative() {
        return cents < 0;
    }

    @Override
    public int compareTo(Money other) {
        return Long.compare(cents, other.cents);
    }

    /** Always Latin digits and a dot, whatever language the computer is set to. */
    @Override
    public String toString() {
        return (cents < 0 ? "-$" : "$") + toDecimal().abs().toPlainString();
    }

    /** Lets staff type ৩.৫০ on a Bangla keyboard. */
    public static String latinDigits(String text) {
        StringBuilder out = new StringBuilder();
        for (char c : (text == null ? "" : text).toCharArray()) {
            int digit = Character.digit(c, 10);
            out.append(digit >= 0 ? (char) ('0' + digit) : c);
        }
        return out.toString();
    }
}
