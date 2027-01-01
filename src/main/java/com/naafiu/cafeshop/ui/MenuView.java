package com.naafiu.cafeshop.ui;

import com.naafiu.cafeshop.model.Drink;
import com.naafiu.cafeshop.model.Layer;
import com.naafiu.cafeshop.model.MenuCategory;
import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Money;
import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.service.CafeService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Managers change prices, stock and recipes here. The cup redraws as the recipe changes. */
public final class MenuView extends HBox {
    private final CafeService cafe;
    private final Worker worker;
    private final User user;
    private final TableView<MenuItem> table = Tables.of(List.of(), "menu");
    private final Paper paper = new Paper();
    private final Label title = Kit.heading("");
    private final StackPane preview = new StackPane();
    private final TextField id = Kit.input("item-id", "CF-105");
    private final ComboBox<MenuCategory> category = new ComboBox<>();
    private final TextField name = Kit.input("item-name", "");
    private final TextField price = Kit.input("item-price", "4.50");
    private final TextField stock = Kit.input("item-stock", "20");
    private final TextField note = Kit.input("item-note", "");
    private final VBox recipe = new VBox(8);
    private final CheckBox onSale = new CheckBox("On sale");
    private final Label problem = Kit.problem();
    private final Button save = Kit.mainButton("Save item", this::save);
    private final Button delete = Kit.linkButton("Take it off the menu", this::delete);
    private final List<Layer> layers = new ArrayList<>();

    public MenuView(CafeService cafe, Worker worker, User user) {
        this.cafe = cafe;
        this.worker = worker;
        this.user = user;
        getStyleClass().add("split");
        Tables.add(table, "Code", 90, false, MenuItem::getId);
        Tables.add(table, "Item", 200, false, MenuItem::getName);
        Tables.add(table, "Shelf", 120, false, MenuItem::getCategory);
        Tables.add(table, "Price", 80, true, MenuItem::getPrice);
        Tables.add(table, "Stock", 70, true, MenuItem::getStock);
        Tables.add(table, "On sale", 90, false, i -> i.isOnSale() ? "Yes" : "No");
        table.getSelectionModel().selectedItemProperty().addListener((o, before, now) -> {
            if (now != null) {
                edit(now);
            }
        });
        VBox left = new VBox(14, Kit.row(12, Kit.heading("Menu"), Kit.spring(), Kit.secondButton("Add an item", this::startNew)), table);
        VBox.setVgrow(table, Priority.ALWAYS);
        HBox.setHgrow(left, Priority.ALWAYS);

        id.setPrefWidth(110);
        category.setMinWidth(160);
        category.getItems().addAll(MenuCategory.values());
        category.valueProperty().addListener((o, before, now) -> showRecipe());
        name.textProperty().addListener((o, before, now) -> draw());
        save.setId("save-item");
        save.setMaxWidth(Double.MAX_VALUE);
        paper.show(title, preview, Kit.row(12, Kit.field("Code", id), Kit.field("Shelf", category)), Kit.field("Name", name),
                Kit.row(12, Kit.field("Price", price), Kit.field("Stock", stock)), Kit.field("Note", note), recipe, onSale, problem, save, delete);
        ScrollPane right = Kit.scroll(paper);
        right.getStyleClass().add("paper-side");
        getChildren().addAll(left, right);
        reload("CF-104");
    }

    private void reload(String select) {
        worker.run(cafe::menu, menu -> {
            table.getItems().setAll(menu);
            menu.stream().filter(i -> i.getId().equals(select)).findFirst().or(() -> menu.stream().findFirst()).ifPresentOrElse(i -> table.getSelectionModel().select(i), this::startNew);
        }, problem::setText);
    }

    private void edit(MenuItem item) {
        fill(item.getName(), item.getId(), item.getCategory(), item.getName(), item.getPrice().toDecimal().toPlainString(), String.valueOf(item.getStock()), item.getNote(), item.isOnSale(),
                item instanceof Drink d ? d.getLayers() : List.of());
        id.setDisable(true);
        delete.setVisible(true);
    }

    private void startNew() {
        table.getSelectionModel().clearSelection();
        fill("New item", "", MenuCategory.HOT_COFFEE, "", "", "20", "", true, List.of(new Layer("espresso", 2), new Layer("milk", 4)));
        id.setDisable(false);
        delete.setVisible(false);
        id.requestFocus();
    }

    private void fill(String heading, String code, MenuCategory shelf, String itemName, String cost, String left, String text, boolean sell, List<Layer> cup) {
        title.setText(heading);
        layers.clear();
        layers.addAll(cup);
        id.setText(code);
        category.setValue(shelf);
        name.setText(itemName);
        price.setText(cost);
        stock.setText(left);
        note.setText(text);
        onSale.setSelected(sell);
        problem.setText("");
        save.setText("Save item");
        showRecipe();
    }

    private void draw() {
        preview.getChildren().setAll(new Drawing(category.getValue() == null ? MenuCategory.HOT_COFFEE : category.getValue(), name.getText(), layers, 150));
    }

    private void showRecipe() {
        draw();
        recipe.getChildren().clear();
        if (category.getValue() == MenuCategory.BAKERY) {
            return;
        }
        Label heading = new Label("In the cup, from the top down");
        heading.getStyleClass().add("field-name");
        List<Node> rows = new ArrayList<>();
        for (int i = 0; i < layers.size(); i++) {
            rows.add(layerRow(i));
        }
        Collections.reverse(rows);
        recipe.getChildren().add(heading);
        recipe.getChildren().addAll(rows);
        recipe.getChildren().add(Kit.secondButton("Add a layer on top", () -> {
            layers.add(new Layer("foam", 1));
            showRecipe();
        }));
    }

    private Node layerRow(int index) {
        Layer layer = layers.get(index);
        ComboBox<String> ingredient = new ComboBox<>();
        ingredient.getItems().addAll(Drawing.INGREDIENTS);
        ingredient.setValue(layer.ingredient());
        ingredient.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(ingredient, Priority.ALWAYS);
        ingredient.valueProperty().addListener((o, before, now) -> {
            layers.set(index, new Layer(now, layers.get(index).parts()));
            draw();
        });
        TextField parts = Kit.input("layer-" + index, "1");
        parts.setPrefWidth(74);
        parts.setText(layer.parts() == Math.rint(layer.parts()) ? String.valueOf((long) layer.parts()) : String.valueOf(layer.parts()));
        parts.setAccessibleText("Parts of " + layer.ingredient());
        parts.textProperty().addListener((o, before, now) -> {
            try {
                double amount = Double.parseDouble(Money.latinDigits(now));
                if (amount > 0 && amount <= 99) {
                    layers.set(index, new Layer(layers.get(index).ingredient(), amount));
                    draw();
                }
            } catch (NumberFormatException stillTyping) {
                // The cup keeps its last good shape until the number is complete.
            }
        });
        Button remove = new Button("×");
        remove.getStyleClass().setAll("quick");
        remove.setAccessibleText("Remove " + layer.ingredient());
        remove.setOnAction(e -> {
            layers.remove(index);
            showRecipe();
        });
        return Kit.row(8, ingredient, parts, remove);
    }

    private void save() {
        MenuItem item;
        try {
            if (!id.getText().trim().matches("[A-Za-z0-9-]{2,12}")) {
                throw new IllegalArgumentException("Give it a code such as CF-105.");
            }
            if (!id.isDisabled() && table.getItems().stream().anyMatch(i -> i.getId().equalsIgnoreCase(id.getText().trim()))) {
                throw new IllegalArgumentException(id.getText().trim().toUpperCase(java.util.Locale.ROOT) + " is already on the menu.");
            }
            item = MenuItem.create(category.getValue(), id.getText(), name.getText(), amount(), count(), onSale.isSelected(), note.getText(), Layer.write(layers));
        } catch (IllegalArgumentException e) {
            problem.setText(e.getMessage());
            return;
        }
        worker.run(() -> {
            cafe.saveItem(user, item);
            return item;
        }, saved -> {
            reload(saved.getId());
            javafx.application.Platform.runLater(() -> save.setText("Saved"));
        }, problem::setText);
    }

    private Money amount() {
        try {
            return Money.of(price.getText());
        } catch (ArithmeticException | NumberFormatException e) {
            throw new IllegalArgumentException("The price should look like 4.50.");
        }
    }

    private int count() {
        try {
            return Integer.parseInt(Money.latinDigits(stock.getText()).trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stock is a whole number, 0 or more.");
        }
    }

    private void delete() {
        String code = id.getText();
        worker.run(() -> {
            cafe.deleteItem(user, code);
            return code;
        }, gone -> reload(""), problem::setText);
    }
}
