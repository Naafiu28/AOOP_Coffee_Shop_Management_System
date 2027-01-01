package com.naafiu.cafeshop.model;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** One ingredient in a drink, from the bottom of the cup upwards, e.g. "espresso 2". */
public record Layer(String ingredient, double parts) {
    public static List<Layer> parse(String recipe) {
        if (recipe == null || recipe.isBlank()) {
            return List.of();
        }
        return Arrays.stream(recipe.split("\\|")).map(String::trim).map(part -> {
            int space = part.lastIndexOf(' ');
            return new Layer(part.substring(0, space), Double.parseDouble(part.substring(space + 1)));
        }).toList();
    }

    public static String write(List<Layer> layers) {
        return layers.stream().map(l -> l.ingredient() + " " + (l.parts() == Math.rint(l.parts()) ? String.valueOf((long) l.parts()) : String.valueOf(l.parts())))
                .collect(Collectors.joining("|"));
    }
}
