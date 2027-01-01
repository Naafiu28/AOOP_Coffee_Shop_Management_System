package com.naafiu.cafeshop.ui;

import com.naafiu.cafeshop.store.StoreException;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javafx.application.Platform;

/** Runs database and password work on one background thread, so the window never freezes and the store is never used twice at once. */
public final class Worker {
    private final ExecutorService thread = Executors.newSingleThreadExecutor(task -> {
        Thread t = new Thread(task, "cafe-worker");
        t.setDaemon(true);
        return t;
    });

    /** Both answers arrive on the JavaFX thread. */
    public <T> void run(Callable<T> work, Consumer<T> done, Consumer<String> problem) {
        thread.submit(() -> {
            try {
                T result = work.call();
                Platform.runLater(() -> done.accept(result));
            } catch (IllegalArgumentException | IllegalStateException | StoreException expected) {
                Platform.runLater(() -> problem.accept(expected.getMessage()));
            } catch (Exception bug) {
                bug.printStackTrace();
                Platform.runLater(() -> problem.accept("Something went wrong: " + bug));
            }
        });
    }

    public void stop() {
        thread.shutdown();
    }
}
