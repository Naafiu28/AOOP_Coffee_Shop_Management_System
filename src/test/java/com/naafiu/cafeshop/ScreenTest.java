package com.naafiu.cafeshop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Labeled;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Opens the real window and works through a morning at the till. Needs a screen; CAFE_SCREENS says where to put the pictures. */
@EnabledIfEnvironmentVariable(named = "CAFE_SCREENS", matches = ".+")
class ScreenTest {
    private static Stage stage;

    private static <T> T onFx(Callable<T> work) throws Exception {
        FutureTask<T> task = new FutureTask<>(work);
        Platform.runLater(task);
        return task.get(20, TimeUnit.SECONDS);
    }

    private static Node find(String selector) throws Exception {
        for (int i = 0; i < 200; i++) {
            Node node = onFx(() -> stage.getScene().getRoot().lookup(selector));
            if (node != null) {
                return node;
            }
            Thread.sleep(50);
        }
        picture("failed");
        throw new AssertionError("Not on the screen: " + selector);
    }

    private static List<String> texts() throws Exception {
        return onFx(() -> stage.getScene().getRoot().lookupAll("*").stream().filter(n -> n instanceof Labeled).map(n -> ((Labeled) n).getText()).filter(t -> t != null && !t.isBlank()).toList());
    }

    private static void waitFor(String text) throws Exception {
        for (int i = 0; i < 200; i++) {
            if (texts().stream().anyMatch(t -> t.contains(text))) {
                return;
            }
            Thread.sleep(50);
        }
        picture("failed");
        throw new AssertionError("Never appeared: " + text + ". On the screen: " + texts());
    }

    private static void press(String selector) throws Exception {
        ButtonBase button = (ButtonBase) find(selector);
        onFx(() -> {
            button.fire();
            return null;
        });
    }

    private static void type(String selector, String text) throws Exception {
        TextInputControl field = (TextInputControl) find(selector);
        onFx(() -> {
            field.setText(text);
            return null;
        });
    }

    private static void picture(String name) throws Exception {
        Thread.sleep(300);
        BufferedImage picture = onFx(() -> {
            WritableImage image = stage.getScene().snapshot(null);
            BufferedImage out = new BufferedImage((int) image.getWidth(), (int) image.getHeight(), BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < out.getHeight(); y++) {
                for (int x = 0; x < out.getWidth(); x++) {
                    out.setRGB(x, y, image.getPixelReader().getArgb(x, y));
                }
            }
            return out;
        });
        Path folder = Files.createDirectories(Path.of(System.getenv("CAFE_SCREENS")));
        ImageIO.write(picture, "png", folder.resolve(name + ".png").toFile());
    }

    private static void signIn(String user, String password) throws Exception {
        waitFor("Forgot your password?");
        type("#username", user);
        type("#password", password);
        press("#sign-in");
    }

    @Test
    void aMorningAtTheTill() throws Exception {
        CountDownLatch ready = new CountDownLatch(1);
        Platform.startup(ready::countDown);
        assertTrue(ready.await(30, TimeUnit.SECONDS));
        Platform.setImplicitExit(false);
        CafeShopApp app = new CafeShopApp();
        onFx(() -> {
            stage = new Stage();
            app.start(stage);
            return null;
        });

        waitFor("Forgot your password?");
        picture("sign-in");
        signIn("admin", "wrong-password");
        waitFor("do not match");
        signIn("admin", "admin123");

        for (String id : List.of("CF-102", "CF-102", "BK-301", "CD-202")) {
            press("#item-" + id);
        }
        type("#customer", "Tania");
        type("#cash", "৫");
        press("#pay");
        waitFor("still owes $13.64");
        type("#cash", "20");
        waitFor("$1.36");
        picture("counter");
        press("#pay");
        waitFor("Paid, $1.36 change");
        waitFor("Served by Nadia Karim");
        picture("receipt");
        press("#next");
        press("#item-CF-104");
        press("#item-BK-303");
        type("#cash", "20");
        press("#pay");
        waitFor("Paid, $8.97 change");

        press("#tab-orders");
        assertEquals(2, ((TableView<?>) find("#orders")).getItems().size());
        picture("orders");
        press("#tab-today");
        waitFor("$29.67 taken from");
        picture("today");

        press("#tab-menu");
        waitFor("Caramel Macchiato");
        type("#item-price", "5.5");
        picture("menu");
        press("#save-item");
        waitFor("$5.50");
        press("#tab-counter");
        waitFor("$5.50");

        onFx(() -> {
            stage.getScene().getRoot().lookupAll(".top .second-button").forEach(b -> ((ButtonBase) b).fire());
            return null;
        });
        signIn("barista", "barista123");
        waitFor("Rafi Hasan");
        assertFalse(texts().contains("Menu"), "baristas must not see the menu editor");
        onFx(() -> {
            stage.close();
            app.stop();
            return null;
        });
    }
}
