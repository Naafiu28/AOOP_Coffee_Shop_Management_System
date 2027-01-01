package com.naafiu.cafeshop.ui;

import com.naafiu.cafeshop.model.Drink;
import com.naafiu.cafeshop.model.Layer;
import com.naafiu.cafeshop.model.MenuCategory;
import com.naafiu.cafeshop.model.MenuItem;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.transform.Scale;

/** Draws an item from drawings.txt. Drinks are cut open, so the layers come straight from the recipe. */
public final class Drawing extends Pane {
    public static final double GRID = 120;
    private static final Map<String, Color> COLOURS = Map.ofEntries(
            Map.entry("cobalt", Color.web("#1b3ea6")), Map.entry("enamel", Color.WHITE), Map.entry("ice", Color.web("#ffffffb0")), Map.entry("crust", Color.web("#e3a04c")),
            Map.entry("paper", Color.web("#dfe7f8")), Map.entry("cocoa", Color.web("#6b3a22")), Map.entry("milkDrop", Color.web("#fbf3e6")), Map.entry("cream", Color.web("#fbeecb")),
            Map.entry("berry", Color.web("#5a4a9c")), Map.entry("berryDark", Color.web("#35296f")), Map.entry("espresso", Color.web("#3b1d11")), Map.entry("milk", Color.web("#f3e3cc")),
            Map.entry("foam", Color.web("#fffaf0")), Map.entry("vanilla", Color.web("#f5d989")), Map.entry("caramel", Color.web("#cf7f2e")), Map.entry("chocolate", Color.web("#6b3a22")),
            Map.entry("water", Color.web("#bfe0ea")), Map.entry("matcha", Color.web("#86a23f")), Map.entry("coldbrew", Color.web("#2a150d")), Map.entry("tonic", Color.web("#d5edf0")));
    public static final List<String> INGREDIENTS = List.of("espresso", "milk", "foam", "water", "vanilla", "caramel", "chocolate", "matcha", "coldbrew", "tonic");

    private record Part(String role, String fill, double width, String path) {}

    private static final Map<String, List<Part>> PARTS = load();

    public Drawing(MenuItem item, double size) {
        this(item.getCategory(), item.getName(), item instanceof Drink d ? d.getLayers() : List.of(), size);
    }

    public Drawing(MenuCategory category, String name, List<Layer> layers, double size) {
        Group group = new Group();
        for (Part part : PARTS.get(shapeFor(category, name))) {
            SVGPath shape = path(part);
            group.getChildren().add(shape);
            if (part.role().startsWith("inside")) {
                String[] r = part.role().split(" ");
                group.getChildren().add(liquid(part, layers, Double.parseDouble(r[1]), Double.parseDouble(r[2])));
            }
        }
        group.getTransforms().add(new Scale(size / GRID, size / GRID, 0, 0));
        getChildren().add(group);
        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(size, size);
        setMouseTransparent(true);
    }

    static String shapeFor(MenuCategory category, String name) {
        String n = name == null ? "" : name.toLowerCase(Locale.ROOT);
        return switch (category) {
            case HOT_COFFEE -> "mug";
            case COLD_DRINK -> "glass";
            case BAKERY -> n.contains("croissant") ? "croissant" : n.contains("muffin") || n.contains("cupcake") ? "muffin" : n.contains("cake") ? "cake" : "bun";
        };
    }

    private static SVGPath path(Part part) {
        SVGPath shape = new SVGPath();
        shape.setContent(part.path());
        shape.setFill("none".equals(part.fill()) ? null : COLOURS.get("milk".equals(part.fill()) ? "milkDrop" : part.fill()));
        if (part.width() > 0) {
            shape.setStroke(COLOURS.get("cobalt"));
            shape.setStrokeWidth(part.width());
            shape.setStrokeLineCap(StrokeLineCap.ROUND);
            shape.setStrokeLineJoin(StrokeLineJoin.ROUND);
        }
        return shape;
    }

    private static Group liquid(Part cup, List<Layer> layers, double top, double bottom) {
        Group liquid = new Group();
        double total = layers.stream().mapToDouble(Layer::parts).sum();
        double y = bottom;
        for (Layer layer : layers) {
            double height = total == 0 ? 0 : (bottom - top) * layer.parts() / total;
            y -= height;
            Rectangle band = new Rectangle(0, y, GRID, height + 0.6);
            band.setFill(COLOURS.getOrDefault(layer.ingredient(), Color.web("#c9b8a8")));
            liquid.getChildren().add(band);
        }
        SVGPath clip = new SVGPath();
        clip.setContent(cup.path());
        liquid.setClip(clip);
        return liquid;
    }

    private static Map<String, List<Part>> load() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(Drawing.class.getResourceAsStream("/drawings.txt"), StandardCharsets.UTF_8))) {
            return in.lines().filter(l -> !l.isBlank() && !l.startsWith("#")).map(l -> l.split("\\|", 5))
                    .collect(Collectors.groupingBy(f -> f[0], Collectors.mapping(f -> new Part(f[1], f[2], Double.parseDouble(f[3]), f[4]), Collectors.toList())));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
