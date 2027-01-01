package com.naafiu.cafeshop.ui;

import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.service.CafeService;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Every paid order, with its receipt. */
public final class OrdersView extends HBox {
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);

    public OrdersView(CafeService cafe, Worker worker) {
        getStyleClass().add("split");
        worker.run(cafe::orders, this::show, message -> getChildren().setAll(Kit.label(message, "problem")));
    }

    private void show(List<Order> orders) {
        if (orders.isEmpty()) {
            getChildren().setAll(new VBox(10, Kit.heading("No orders yet"), Kit.text("Orders appear here as soon as they are paid.")));
            return;
        }
        TableView<Order> table = Tables.of(orders, "orders");
        Tables.add(table, "Order", 90, false, Order::code);
        Tables.add(table, "Name", 150, false, Order::customer);
        Tables.add(table, "Items", 70, true, Order::units);
        Tables.add(table, "Total", 90, true, o -> o.bill().total());
        Tables.add(table, "Paid", 170, false, o -> o.paidAt().format(WHEN));
        Tables.add(table, "Served by", 140, false, Order::servedBy);
        Paper paper = new Paper();
        table.getSelectionModel().selectedItemProperty().addListener((o, before, now) -> {
            if (now != null) {
                paper.show(Paper.receipt(now));
            }
        });
        table.getSelectionModel().selectFirst();
        VBox left = new VBox(14, Kit.heading("Orders"), table);
        VBox.setVgrow(table, Priority.ALWAYS);
        HBox.setHgrow(left, Priority.ALWAYS);
        ScrollPane right = Kit.scroll(paper);
        right.getStyleClass().add("paper-side");
        getChildren().setAll(left, right);
    }
}
