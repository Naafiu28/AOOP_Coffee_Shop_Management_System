package com.naafiu.cafeshop.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

/** The few building blocks every screen shares. Colours and sizes live in styles.css. */
public final class Kit {
    private Kit() {}

    public static void loadFonts() {
        for (String file : new String[] {"gabarito-text", "gabarito-strong", "red-hat-mono"}) {
            Font.loadFont(Kit.class.getResourceAsStream("/fonts/" + file + ".ttf"), 16);
        }
    }

    public static Label heading(String text) {
        return label(text, "heading");
    }

    public static Label text(String text) {
        return label(text, "body");
    }

    public static Label label(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }

    public static Button mainButton(String text, Runnable action) {
        return button(text, "main-button", action);
    }

    public static Button secondButton(String text, Runnable action) {
        return button(text, "second-button", action);
    }

    public static Button linkButton(String text, Runnable action) {
        return button(text, "link-button", action);
    }

    private static Button button(String text, String styleClass, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().setAll(styleClass);
        button.setOnAction(e -> action.run());
        return button;
    }

    public static VBox field(String name, Region control) {
        Label label = new Label(name);
        label.getStyleClass().add("field-name");
        label.setLabelFor(control);
        control.setMaxWidth(Double.MAX_VALUE);
        VBox box = new VBox(5, label, control);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    public static TextField input(String id, String prompt) {
        TextField field = new TextField();
        field.setId(id);
        field.setPromptText(prompt);
        return field;
    }

    public static VBox column(double gap, Node... children) {
        VBox box = new VBox(gap, children);
        box.getStyleClass().add("column");
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public static HBox row(double gap, Node... children) {
        HBox box = new HBox(gap, children);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public static Region spring() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }

    public static ScrollPane scroll(Region content) {
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true);
        pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return pane;
    }

    /** Red text that takes no room while there is nothing to say. */
    public static Label problem() {
        Label label = label("", "problem");
        label.managedProperty().bind(label.textProperty().isNotEmpty());
        return label;
    }
}
