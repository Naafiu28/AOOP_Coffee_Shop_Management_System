package com.naafiu.cafeshop.service;

import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.model.OrderItem;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;

public final class ReceiptGenerator {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ReceiptGenerator() {}

    public static String formatReceipt(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("        BREW & BEAN CAFE (AOOP)         \n");
        sb.append("========================================\n");
        sb.append("Order:    ").append(order.getOrderCode()).append('\n');
        sb.append("Date:     ").append(order.getCreatedAt().format(FMT)).append('\n');
        sb.append("Customer: ").append(order.getCustomerName()).append('\n');
        sb.append("Served:   ").append(order.getServedBy()).append('\n');
        sb.append("----------------------------------------\n");
        for (OrderItem line : order.getItems()) {
            sb.append(String.format("%-22s x%-2d  $%7.2f%n",
                    truncate(line.getItemName(), 22), line.getQuantity(), line.getLineTotal()));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("Subtotal:                      $%7.2f%n", order.getSubtotal()));
        sb.append(String.format("Discount (%-18s): -$%6.2f%n",
                truncate(order.getDiscountLabel(), 18), order.getDiscountAmount()));
        sb.append(String.format("Tax (5%%):                      $%7.2f%n", order.getTaxAmount()));
        sb.append(String.format("TOTAL:                         $%7.2f%n", order.getTotalAmount()));
        sb.append(String.format("Paid:                          $%7.2f%n", order.getAmountPaid()));
        sb.append(String.format("Change:                        $%7.2f%n", order.getChangeDue()));
        sb.append("========================================\n");
        sb.append("       Thank you for visiting!          \n");
        return sb.toString();
    }

    public static Path saveReceipt(Order order, Path directory) throws IOException {
        Files.createDirectories(directory);
        Path output = directory.resolve(order.getOrderCode() + ".txt");
        Files.writeString(output, formatReceipt(order), StandardCharsets.UTF_8);
        return output;
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
