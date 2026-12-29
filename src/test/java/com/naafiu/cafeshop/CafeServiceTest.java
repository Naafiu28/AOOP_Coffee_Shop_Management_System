package com.naafiu.cafeshop;

import com.naafiu.cafeshop.model.CoffeeBeverage;
import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.model.OrderItem;
import com.naafiu.cafeshop.repository.InMemoryMenuRepository;
import com.naafiu.cafeshop.repository.InMemoryOrderRepository;
import com.naafiu.cafeshop.service.CafeService;
import com.naafiu.cafeshop.service.ReceiptGenerator;
import com.naafiu.cafeshop.strategy.MemberDiscount;
import com.naafiu.cafeshop.strategy.NoDiscount;
import com.naafiu.cafeshop.strategy.StudentDiscount;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CafeServiceTest {
    private InMemoryMenuRepository menuRepo;
    private CafeService service;

    @BeforeEach
    void setUp() {
        menuRepo = new InMemoryMenuRepository();
        menuRepo.seedDefaults();
        service = new CafeService(menuRepo, new InMemoryOrderRepository());
    }

    @Test
    void placeOrderWithNoDiscountCalculatesTaxAndDecrementsStock() {
        MenuItem espresso = menuRepo.findByProductId("CF-101").orElseThrow();
        int initialStock = espresso.getStock();

        Order order = service.placeOrder(
                "Aisha",
                "admin",
                List.of(new OrderItem(espresso, 2)),
                new NoDiscount(),
                10.00);

        assertEquals(6.00, order.getSubtotal(), 0.001);
        assertEquals(0.00, order.getDiscountAmount(), 0.001);
        assertEquals(0.30, order.getTaxAmount(), 0.001);
        assertEquals(6.30, order.getTotalAmount(), 0.001);
        assertEquals(3.70, order.getChangeDue(), 0.001);
        assertEquals(initialStock - 2, menuRepo.findByProductId("CF-101").orElseThrow().getStock());
    }

    @Test
    void placeOrderAppliesStudentAndMemberDiscountStrategies() {
        MenuItem latte = menuRepo.findByProductId("CF-104").orElseThrow(); // $5.00

        Order studentOrder = service.placeOrder(
                "Student Guest", "admin",
                List.of(new OrderItem(latte, 2)),
                new StudentDiscount(), 20.00);
        // subtotal = 10.00, discount = 1.00, taxable = 9.00, tax = 0.45, total = 9.45
        assertEquals(1.00, studentOrder.getDiscountAmount(), 0.001);
        assertEquals(9.45, studentOrder.getTotalAmount(), 0.001);

        Order memberOrder = service.placeOrder(
                "VIP Member", "admin",
                List.of(new OrderItem(latte, 2)),
                new MemberDiscount(), 20.00);
        // subtotal = 10.00, discount = 1.50, taxable = 8.50, tax = 0.43, total = 8.93
        assertEquals(1.50, memberOrder.getDiscountAmount(), 0.001);
        assertEquals(0.43, memberOrder.getTaxAmount(), 0.001);
        assertEquals(8.93, memberOrder.getTotalAmount(), 0.001);
    }

    @Test
    void placeOrderRejectsEmptyCartAndInsufficientPayment() {
        assertThrows(IllegalArgumentException.class, () ->
                service.placeOrder("Guest", "admin", List.of(), new NoDiscount(), 10.00));

        MenuItem item = menuRepo.findByProductId("CF-102").orElseThrow();
        assertThrows(IllegalArgumentException.class, () ->
                service.placeOrder("Guest", "admin", List.of(new OrderItem(item, 2)), new NoDiscount(), 5.00));
    }

    @Test
    void placeOrderValidatesCombinedStockAcrossDuplicateLines() {
        MenuItem limited = new CoffeeBeverage("CF-999", "Single Origin", 6.00, 3, true, "Reserve");
        service.saveMenuItem(limited);

        List<OrderItem> duplicateLines = List.of(
                new OrderItem(limited, 2),
                new OrderItem(limited, 2));

        assertThrows(IllegalStateException.class, () ->
                service.placeOrder("Guest", "admin", duplicateLines, new NoDiscount(), 50.00));
        assertEquals(3, menuRepo.findByProductId("CF-999").orElseThrow().getStock());
    }

    @Test
    void dashboardMetricsAndReceiptExportWork(@TempDir Path tempDir) throws IOException {
        MenuItem croissant = menuRepo.findByProductId("BK-301").orElseThrow();
        Order order = service.placeOrder(
                "Tariq", "admin",
                List.of(new OrderItem(croissant, 3)),
                new NoDiscount(), 20.00);

        assertEquals(1, service.getTotalOrdersToday());
        assertEquals(3, service.getTotalUnitsSold());
        assertEquals(order.getTotalAmount(), service.getDailyIncome(), 0.001);
        assertEquals(order.getTotalAmount(), service.getTotalIncome(), 0.001);

        String receipt = ReceiptGenerator.formatReceipt(order);
        assertTrue(receipt.contains(order.getOrderCode()));
        assertTrue(receipt.contains("Butter Croissant"));

        Path saved = ReceiptGenerator.saveReceipt(order, tempDir);
        assertTrue(Files.exists(saved));
        assertTrue(Files.readString(saved).contains("BREW & BEAN CAFE"));
    }

    @Test
    void deleteMenuItemRemovesExistingProduct() {
        assertTrue(service.deleteMenuItem("BK-303"));
        assertFalse(service.deleteMenuItem("NON-EXISTENT"));
    }
}
