package com.naafiu.cafeshop.ui;

import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.service.CafeService;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** The window after signing in. Baristas see the counter and the orders; managers also see the takings and the menu. */
public final class ShopView extends BorderPane {
    public ShopView(CafeService cafe, Worker worker, User user, String storeNote, Runnable signOut) {
        getStyleClass().add("shop");
        Map<String, Supplier<Node>> screens = new LinkedHashMap<>();
        CounterView counter = new CounterView(cafe, worker, user);
        screens.put("Counter", counter::open);
        screens.put("Orders", () -> new OrdersView(cafe, worker));
        if (user.role().canManage()) {
            screens.put("Today", () -> new TodayView(cafe, worker));
            screens.put("Menu", () -> new MenuView(cafe, worker, user));
        }
        HBox tabs = new HBox(6);
        tabs.setAlignment(Pos.CENTER_LEFT);
        ToggleGroup group = new ToggleGroup();
        screens.forEach((name, screen) -> {
            ToggleButton tab = new ToggleButton(name);
            tab.setId("tab-" + name.toLowerCase(java.util.Locale.ROOT));
            tab.getStyleClass().setAll("tab-button");
            tab.setToggleGroup(group);
            tab.setUserData(screen);
            tabs.getChildren().add(tab);
        });
        group.selectedToggleProperty().addListener((o, before, now) -> {
            if (now == null) {
                group.selectToggle(before); // clicking the open tab keeps it open
            } else if (before != now) {
                @SuppressWarnings("unchecked")
                Supplier<Node> screen = (Supplier<Node>) now.getUserData();
                setCenter(screen.get());
            }
        });
        Label name = new Label(user.fullName() + ", " + user.role().toString().toLowerCase(java.util.Locale.ROOT));
        name.getStyleClass().add("who");
        Label note = new Label(storeNote);
        note.getStyleClass().add("store-note");
        VBox who = new VBox(name, note);
        who.setAlignment(Pos.CENTER_RIGHT);
        Label brand = new Label("Brew & Bean");
        brand.getStyleClass().add("brand");
        HBox top = new HBox(28, brand, tabs, Kit.spring(), who, Kit.secondButton("Sign out", signOut));
        top.getStyleClass().add("top");
        setTop(top);
        group.selectToggle(group.getToggles().get(0));
    }
}
