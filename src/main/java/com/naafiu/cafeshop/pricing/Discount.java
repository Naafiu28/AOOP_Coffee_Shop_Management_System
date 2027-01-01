package com.naafiu.cafeshop.pricing;

import com.naafiu.cafeshop.model.Money;
import java.math.BigDecimal;

/** Strategy pattern: how much comes off a subtotal. Any other rule can be passed in as a lambda or class. */
public interface Discount {
    String label();

    Money on(Money subtotal);

    Discount NONE = new Percent("No discount", "0");
    Discount STUDENT = new Percent("Student, 10% off", "0.10");
    Discount MEMBER = new Percent("Member, 15% off", "0.15");

    record Percent(String label, BigDecimal rate) implements Discount {
        public Percent(String label, String rate) {
            this(label, new BigDecimal(rate));
        }

        @Override
        public Money on(Money subtotal) {
            return subtotal.share(rate);
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
