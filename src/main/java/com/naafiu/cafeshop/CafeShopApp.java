package com.naafiu.cafeshop;

import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.service.AuthService;
import com.naafiu.cafeshop.service.CafeService;
import com.naafiu.cafeshop.store.MemoryStore;
import com.naafiu.cafeshop.store.Seed;
import com.naafiu.cafeshop.store.Store;
import com.naafiu.cafeshop.store.Stores;
import com.naafiu.cafeshop.ui.Kit;
import com.naafiu.cafeshop.ui.ShopView;
import com.naafiu.cafeshop.ui.SignInView;
import com.naafiu.cafeshop.ui.Worker;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** Opens the window, connects to the store, and moves between signing in and the shop. */
public class CafeShopApp extends Application {
    private final Worker worker = new Worker();
    private Scene scene;
    private Store store;

    @Override
    public void start(Stage stage) {
        Kit.loadFonts();
        scene = new Scene(new StackPane(), 1280, 820);
        scene.getStylesheets().add(getClass().getResource("/styles/styles.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Brew & Bean");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/icon.png")));
        stage.setMinWidth(1060);
        stage.setMinHeight(680);
        stage.show();
        connect();
    }

    private void connect() {
        show(new StackPane(new Label("Opening the shop")));
        worker.run(Stores::fromSettings, this::opened, this::cannotConnect);
    }

    private void opened(Store opened) {
        store = opened;
        showSignIn();
    }

    private void cannotConnect(String problem) {
        show(Kit.column(16, Kit.heading("The shop's database is not answering"), Kit.text(problem),
                Kit.text("Check that MySQL is running and that cafe.properties has the right address, user and password."),
                Kit.row(12, Kit.mainButton("Try again", this::connect), Kit.secondButton("Practise without it", () -> worker.run(() -> {
                    Store practice = new MemoryStore();
                    Seed.into(practice);
                    return practice;
                }, this::opened, this::cannotConnect)))));
    }

    private void showSignIn() {
        show(new SignInView(new AuthService(store), worker, store.describe(), this::showShop));
    }

    private void showShop(User user) {
        show(new ShopView(new CafeService(store), worker, user, store.describe(), this::showSignIn));
    }

    private void show(Parent view) {
        scene.setRoot(view);
    }

    @Override
    public void stop() {
        worker.stop();
        if (store != null) {
            store.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
