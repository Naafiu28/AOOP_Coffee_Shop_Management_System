package com.naafiu.cafeshop.ui;

import com.naafiu.cafeshop.model.MenuCategory;
import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Money;
import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.model.OrderItem;
import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.pricing.Bill;
import com.naafiu.cafeshop.pricing.Discount;
import com.naafiu.cafeshop.service.CafeService;
import com.naafiu.cafeshop.service.Cart;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

/** Where orders are taken: the shelves on the left, the order on till paper on the right. */
public final class CounterView extends HBox {
    private final CafeService cafe;
    private final Worker worker;
    private final User user;
    private final Cart cart = new Cart();
    private final Map<String, Tile> tiles = new HashMap<>();
    private final VBox shelves = new VBox(26);
    private final Paper paper = new Paper();
    private final VBox lines = new VBox();
    private final GridPane sums = new GridPane();
    private final HBox quick = new HBox(8);
    private final TextField customer = Kit.input("customer", "Walk-in");
    private final TextField cash = Kit.input("cash", "0.00");
    private final ToggleGroup discounts = new ToggleGroup();
    private final HBox discountRow = new HBox();
    private final Label problem = Kit.problem();
    private final Button pay = Kit.mainButton("Take payment", this::pay);

    public CounterView(CafeService cafe, Worker worker, User user) {
        this.cafe = cafe;
        this.worker = worker;
        this.user = user;
        getStyleClass().add("split");
        ScrollPane left = Kit.scroll(shelves);
        ScrollPane right = Kit.scroll(paper);
        right.getStyleClass().add("paper-side");
        HBox.setHgrow(left, Priority.ALWAYS);
        getChildren().addAll(left, right);

        pay.setId("pay");
        pay.setMaxWidth(Double.MAX_VALUE);
        cash.setOnAction(e -> pay());
        cash.textProperty().addListener((o, a, b) -> {
            problem.setText("");
            sum();
        });
        for (Discount d : List.of(Discount.NONE, Discount.STUDENT, Discount.MEMBER)) {
            ToggleButton choice = new ToggleButton(d.label().replace(", ", "\n").replace("No discount", "None\nFull price"));
            choice.getStyleClass().setAll("choice");
            choice.setUserData(d);
            choice.setToggleGroup(discounts);
            choice.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(choice, Priority.ALWAYS);
            discountRow.getChildren().add(choice);
        }
        discounts.selectToggle(discounts.getToggles().get(0));
        discounts.selectedToggleProperty().addListener((o, before, now) -> {
            if (now == null) {
                discounts.selectToggle(before);
            } else {
                sum();
            }
        });
        ColumnConstraints grow = new ColumnConstraints();
        grow.setHgrow(Priority.ALWAYS);
        ColumnConstraints amounts = new ColumnConstraints();
        amounts.setHalignment(HPos.RIGHT);
        sums.getColumnConstraints().addAll(grow, amounts);
        sums.setVgap(3);
        showOrder();
    }

    /** Called each time the tab is opened, because the menu may have changed. */
    public Node open() {
        worker.run(cafe::menu, this::stock, problem::setText);
        return this;
    }

    private void stock(List<MenuItem> menu) {
        shelves.getChildren().clear();
        tiles.clear();
        for (MenuCategory category : MenuCategory.values()) {
            List<MenuItem> items = menu.stream().filter(i -> i.getCategory() == category).toList();
            if (!items.isEmpty()) {
                TilePane shelf = new TilePane(0, 14);
                shelf.setPrefColumns(4);
                items.forEach(i -> {
                    Tile tile = new Tile(i);
                    tiles.put(i.getId(), tile);
                    shelf.getChildren().add(tile);
                });
                shelves.getChildren().add(new VBox(6, Kit.heading(category.getLabel()), shelf));
            }
        }
        menu.forEach(i -> { // an edited price or a smaller stock also reaches an order that is still open
            if (cart.count(i.getId()) > 0) {
                cart.set(i, i.isAvailable() ? Math.min(cart.count(i.getId()), i.getStock()) : 0);
            }
        });
        showOrder();
    }

    private void change(MenuItem item, int by) {
        try {
            cart.add(item, by);
            problem.setText("");
        } catch (IllegalStateException e) {
            problem.setText(e.getMessage());
        }
        showOrder();
    }

    private void showOrder() {
        tiles.values().forEach(t -> t.count(cart.count(t.item.getId())));
        if (cart.isEmpty()) {
            paper.show(Kit.heading("New order"), Kit.text("Press a drink or a pastry to add it."));
            return;
        }
        lines.getChildren().setAll(cart.lines().stream().map(this::line).toList());
        if (lines.getParent() == null) {
            paper.show(Kit.heading("New order"), lines, Kit.field("Name for the cup", customer), Kit.field("Discount", discountRow), sums, Kit.field("Cash received", cash), quick, problem, pay);
        }
        sum();
    }

    private Node line(OrderItem line) {
        MenuItem item = cart.item(line.productId());
        Label name = Kit.label(line.name(), "line-name");
        HBox.setHgrow(name, Priority.ALWAYS);
        name.setMaxWidth(Double.MAX_VALUE);
        Label count = new Label(String.valueOf(line.quantity()));
        count.getStyleClass().add("line-count");
        Label total = new Label(line.lineTotal().toString());
        total.getStyleClass().add("line-total");
        HBox row = Kit.row(6, name, step("−", "One " + line.name() + " fewer", item, -1), count, step("+", "One more " + line.name(), item, 1), total);
        row.getStyleClass().add("line");
        return row;
    }

    private Button step(String sign, String spoken, MenuItem item, int by) {
        Button button = new Button(sign);
        button.getStyleClass().setAll("step");
        button.setAccessibleText(spoken);
        button.setOnAction(e -> change(item, by));
        return button;
    }

    private Discount discount() {
        return (Discount) discounts.getSelectedToggle().getUserData();
    }

    private Money cashReceived() {
        try {
            Money amount = Money.of(cash.getText());
            return amount.isNegative() ? null : amount;
        } catch (ArithmeticException | NumberFormatException e) {
            return null;
        }
    }

    private void sum() {
        Money paid = cashReceived();
        Bill bill = cart.bill(discount(), paid == null ? Money.ZERO : paid);
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] {"Subtotal", bill.subtotal().toString()});
        if (bill.discount().cents() > 0) {
            rows.add(new String[] {bill.discountLabel(), Money.ZERO.minus(bill.discount()).toString()});
        }
        rows.add(new String[] {"Tax 5%", bill.tax().toString()});
        rows.add(new String[] {"Total", bill.total().toString()});
        if (paid != null && bill.isCovered()) {
            rows.add(new String[] {"Change", bill.change().toString()});
        }
        sums.getChildren().clear();
        for (int i = 0; i < rows.size(); i++) {
            for (int column = 0; column < 2; column++) {
                Label cell = new Label(rows.get(i)[column]);
                cell.getStyleClass().add(rows.get(i)[0].equals("Total") ? "sum-total" : "sum");
                sums.add(cell, column, i);
            }
        }
        quick.getChildren().setAll(Stream.concat(Stream.of(quick("Exact", bill.total())),
                Stream.of(5, 10, 20, 50, 100).map(n -> new Money(n * 100L)).filter(m -> m.compareTo(bill.total()) > 0).limit(3).map(m -> quick("$" + m.cents() / 100, m))).toList());
    }

    private Button quick(String text, Money amount) {
        Button button = new Button(text);
        button.getStyleClass().setAll("quick");
        button.setOnAction(e -> cash.setText(amount.toDecimal().toPlainString()));
        return button;
    }

    private void pay() {
        Money paid = cashReceived();
        if (paid == null) {
            problem.setText("Type how much cash you were given.");
            cash.requestFocus();
            return;
        }
        setDisable(true);
        worker.run(() -> cafe.checkout(cart, discount(), paid, customer.getText(), user), this::paid, message -> {
            setDisable(false);
            problem.setText(message);
        });
    }

    private void paid(Order order) {
        setDisable(false);
        cart.clear();
        customer.clear();
        cash.clear();
        discounts.selectToggle(discounts.getToggles().get(0));
        worker.run(cafe::menu, menu -> {
            stock(menu);
            Button next = Kit.mainButton("Next customer", this::showOrder);
            next.setId("next");
            next.setMaxWidth(Double.MAX_VALUE);
            paper.show(Kit.heading("Paid, " + order.bill().change() + " change"), Paper.receipt(order), next);
            next.requestFocus();
        }, problem::setText);
    }

    /** One item standing on the shelf. */
    private final class Tile extends Button {
        private final MenuItem item;
        private final Label badge = new Label();

        Tile(MenuItem item) {
            this.item = item;
            getStyleClass().setAll("item");
            setId("item-" + item.getId());
            Drawing picture = new Drawing(item, 128);
            picture.setTranslateY(13); // the grid leaves room under the cup, and the cup should stand on the shelf
            badge.getStyleClass().add("badge");
            StackPane stand = new StackPane(picture, badge);
            StackPane.setAlignment(badge, Pos.TOP_RIGHT);
            stand.getStyleClass().add("stand");
            Region shelf = new Region();
            shelf.getStyleClass().add("shelf-line");
            Label name = Kit.label(item.getName(), "item-name");
            HBox.setHgrow(name, Priority.ALWAYS);
            name.setMaxWidth(Double.MAX_VALUE);
            Label price = new Label(item.getPrice().toString());
            price.getStyleClass().add("item-name");
            price.setMinWidth(Region.USE_PREF_SIZE);
            HBox tag = new HBox(8, name, price);
            tag.getStyleClass().add("tag");
            Label note = new Label(!item.isOnSale() ? "Not on sale" : item.getStock() == 0 ? "Sold out" : item.getStock() <= 10 ? "Only " + item.getStock() + " left" : item.getNote());
            note.getStyleClass().add("item-note");
            setGraphic(new VBox(stand, shelf, tag, note));
            setDisable(!item.isAvailable());
            setOnAction(e -> change(item, 1));
            count(0);
        }

        void count(int count) {
            badge.setText(String.valueOf(count));
            badge.setVisible(count > 0);
            setAccessibleText("Add " + item.getName() + ", " + item.getPrice() + (count > 0 ? ", " + count + " in the order" : ""));
        }
    }
}
