package com.naafiu.cafeshop.ui;

import com.naafiu.cafeshop.model.MenuCategory;
import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.service.CafeService;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** The day's takings and what sold. */
public final class TodayView extends StackPane {
    private record Loaded(CafeService.Day day, List<MenuItem> menu) {}

    public TodayView(CafeService cafe, Worker worker) {
        getStyleClass().add("split");
        worker.run(() -> new Loaded(cafe.today(), cafe.menu()), loaded -> show(loaded.day(), loaded.menu()), message -> getChildren().setAll(Kit.label(message, "problem")));
    }

    private void show(CafeService.Day day, List<MenuItem> menu) {
        if (day.orders() == 0) {
            getChildren().setAll(new VBox(10, Kit.label("Nothing sold yet today", "takings"), Kit.text("Take an order and this page fills in.")));
            return;
        }
        VBox bars = new VBox(6);
        int most = day.best().get(0).units();
        for (CafeService.Sold sold : day.best()) {
            Node picture = menu.stream().filter(i -> i.getName().equals(sold.name())).findFirst().map(i -> new Drawing(i, 70))
                    .orElseGet(() -> new Drawing(MenuCategory.BAKERY, sold.name(), List.of(), 70));
            Region bar = new Region();
            bar.getStyleClass().add("bar");
            bar.setPrefWidth(620.0 * sold.units() / most);
            bar.setMaxWidth(Region.USE_PREF_SIZE);
            VBox right = new VBox(5, Kit.row(12, Kit.label(sold.name(), "item-name"), Kit.label(sold.units() + " sold, " + sold.takings(), "body")), bar);
            right.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            HBox.setHgrow(right, Priority.ALWAYS);
            bars.getChildren().add(new HBox(16, picture, right));
        }
        ScrollPane all = Kit.scroll(new VBox(26, Kit.label(day.takings() + " taken from\n" + day.orders() + (day.orders() == 1 ? " order" : " orders") + " today", "takings"), bars));
        getChildren().setAll(all);
    }
}
