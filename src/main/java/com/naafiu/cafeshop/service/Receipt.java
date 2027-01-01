package com.naafiu.cafeshop.service;

import com.naafiu.cafeshop.model.Money;
import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.model.OrderItem;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Prints an order as 36-column till paper. */
public final class Receipt {
    private static final int WIDTH = 36;
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);

    private Receipt() {}

    public static String print(Order order) {
        StringBuilder out = new StringBuilder();
        out.append(centre("BREW & BEAN")).append(centre("Order " + order.code())).append(centre(order.paidAt().format(WHEN))).append('\n');
        for (OrderItem line : order.items()) {
            out.append(row(line.quantity() + " x " + line.name(), line.lineTotal()));
        }
        out.append("-".repeat(WIDTH)).append('\n').append(row("Subtotal", order.bill().subtotal()));
        if (order.bill().discount().cents() > 0) {
            out.append(row(order.bill().discountLabel(), Money.ZERO.minus(order.bill().discount())));
        }
        out.append(row("Tax 5%", order.bill().tax())).append(row("TOTAL", order.bill().total())).append('\n')
                .append(row("Cash", order.bill().paid())).append(row("Change", order.bill().change())).append('\n')
                .append("For ").append(order.customer()).append('\n').append("Served by ").append(order.servedBy()).append('\n');
        return out.toString();
    }

    public static Path save(Order order, Path folder) throws IOException {
        Files.createDirectories(folder);
        return Files.writeString(folder.resolve(order.code() + ".txt"), print(order));
    }

    private static String row(String left, Money amount) {
        String right = amount.toString();
        int room = WIDTH - right.length() - 1;
        String name = left.length() > room ? left.substring(0, room - 1) + "." : left;
        return name + " ".repeat(WIDTH - name.length() - right.length()) + right + "\n";
    }

    private static String centre(String text) {
        return " ".repeat(Math.max(0, (WIDTH - text.length()) / 2)) + text + "\n";
    }
}
