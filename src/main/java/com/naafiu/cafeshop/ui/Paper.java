package com.naafiu.cafeshop.ui;

import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.service.Receipt;
import com.naafiu.cafeshop.store.Stores;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Polygon;

/** A strip of till paper with a torn bottom edge. */
public final class Paper extends VBox {
    private final VBox sheet = new VBox(14);

    public Paper(Node... content) {
        sheet.getStyleClass().add("sheet");
        getChildren().addAll(sheet, new TornEdge());
        show(content);
    }

    public void show(Node... content) {
        sheet.getChildren().setAll(content);
    }

    /** A printed receipt with a button that keeps it as a text file. */
    public static Node receipt(Order order) {
        Label print = new Label(Receipt.print(order));
        print.getStyleClass().add("receipt");
        print.setMinHeight(Region.USE_PREF_SIZE);
        Label saved = Kit.text("");
        saved.managedProperty().bind(saved.textProperty().isNotEmpty());
        return new VBox(12, print, Kit.secondButton("Save receipt", () -> {
            try {
                Path file = Receipt.save(order, Stores.HOME.resolve("receipts"));
                saved.setText("Saved as " + file);
            } catch (IOException e) {
                saved.setText("The receipt could not be saved: " + e.getMessage());
            }
        }), saved);
    }

    private static final class TornEdge extends Region {
        private static final double DEPTH = 9;
        private final Polygon teeth = new Polygon();

        TornEdge() {
            teeth.getStyleClass().add("torn");
            teeth.setManaged(false);
            getChildren().add(teeth);
            setMinHeight(DEPTH);
            setPrefHeight(DEPTH);
        }

        @Override
        protected void layoutChildren() {
            int count = Math.max(1, (int) Math.round(getWidth() / (2 * DEPTH)));
            double step = getWidth() / count;
            List<Double> points = new ArrayList<>(List.of(0.0, 0.0));
            for (int i = 0; i < count; i++) {
                points.addAll(List.of((i + 0.5) * step, DEPTH, (i + 1) * step, 0.0));
            }
            teeth.getPoints().setAll(points);
        }
    }
}
