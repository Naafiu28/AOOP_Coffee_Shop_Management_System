package com.naafiu.cafeshop;

import javafx.application.Application;

/** Starting from a class that is not an Application lets the packaged app load JavaFX from ordinary jar files. */
public final class Launcher {
    private Launcher() {}

    public static void main(String[] args) {
        Application.launch(CafeShopApp.class, args);
    }
}
