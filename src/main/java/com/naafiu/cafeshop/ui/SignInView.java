package com.naafiu.cafeshop.ui;

import com.naafiu.cafeshop.model.Drink;
import com.naafiu.cafeshop.model.Layer;
import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.service.AuthService;
import com.naafiu.cafeshop.store.Seed;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;

/** Signing in, making an account, and resetting a password. */
public final class SignInView extends HBox {
    private static final List<String> QUESTIONS = List.of("Which drink do you order most?", "What was your first pet called?", "Which street did you grow up on?");
    private final AuthService auth;
    private final Worker worker;
    private final String storeNote;
    private final Consumer<User> signedIn;
    private final VBox form = new VBox(16);

    public SignInView(AuthService auth, Worker worker, String storeNote, Consumer<User> signedIn) {
        this.auth = auth;
        this.worker = worker;
        this.storeNote = storeNote;
        this.signedIn = signedIn;
        getStyleClass().add("sign-in");
        VBox left = new VBox(Kit.label("Brew & Bean", "brand-large"), cutAway());
        left.setAlignment(Pos.CENTER);
        HBox.setHgrow(left, Priority.ALWAYS);
        form.getStyleClass().add("form");
        form.setMaxHeight(VBox.USE_PREF_SIZE);
        StackPane right = new StackPane(form);
        right.getStyleClass().add("sign-in-side");
        getChildren().addAll(left, right);
        signIn("");
    }

    /** The caramel macchiato from the menu, with its layers named. */
    private static Node cutAway() {
        double size = 460;
        double scale = size / Drawing.GRID;
        MenuItem item = Seed.menu().stream().filter(i -> i.getId().equals("CF-104")).findFirst().orElseThrow();
        Drawing cup = new Drawing(item, size);
        cup.setLayoutX(70);
        Pane pane = new Pane(cup);
        pane.setMinSize(560, size);
        pane.setMaxSize(560, size);
        List<Layer> layers = ((Drink) item).getLayers();
        double total = layers.stream().mapToDouble(Layer::parts).sum();
        double y = 106;
        for (Layer layer : layers) {
            double height = 66 * layer.parts() / total;
            double middle = (y - height / 2) * scale;
            y -= height;
            Label name = new Label(layer.ingredient());
            name.getStyleClass().add("layer-name");
            name.setLayoutX(0);
            name.setPrefWidth(104);
            name.setLayoutY(middle - 11);
            Line line = new Line(112, middle, 70 + 27 * scale, middle);
            line.getStyleClass().add("layer-line");
            pane.getChildren().addAll(line, name);
        }
        return pane;
    }

    private void show(Node... nodes) {
        form.getChildren().setAll(nodes);
    }

    private static Button wide(Button button) {
        button.setMaxWidth(Double.MAX_VALUE);
        button.setDefaultButton(true);
        return button;
    }

    private static PasswordField password(String id) {
        PasswordField field = new PasswordField();
        field.setId(id);
        return field;
    }

    private void signIn(String note) {
        TextField username = Kit.input("username", "");
        PasswordField password = password("password");
        Label problem = Kit.problem();
        Button go = wide(Kit.mainButton("Sign in", () -> {}));
        go.setId("sign-in");
        go.setOnAction(e -> {
            go.setDisable(true);
            worker.run(() -> auth.login(username.getText(), password.getText()), user -> {
                go.setDisable(false);
                user.ifPresentOrElse(signedIn, () -> {
                    problem.setText("That username and password do not match.");
                    password.requestFocus();
                    password.selectAll();
                });
            }, message -> {
                go.setDisable(false);
                problem.setText(message);
            });
        });
        show(Kit.heading(note.isEmpty() ? "Sign in" : note), Kit.field("Username", username), Kit.field("Password", password), problem, go,
                Kit.row(20, Kit.linkButton("Create an account", this::register), Kit.linkButton("Forgot your password?", this::askUsername)),
                Kit.text("To look around, sign in as admin with admin123, or as barista with barista123."), Kit.text(storeNote));
        username.requestFocus();
    }

    private void register() {
        TextField name = Kit.input("full-name", "");
        TextField username = Kit.input("username", "");
        PasswordField password = password("password");
        ComboBox<String> question = new ComboBox<>();
        question.getItems().addAll(QUESTIONS);
        question.getSelectionModel().selectFirst();
        TextField answer = Kit.input("answer", "");
        Label problem = Kit.problem();
        Button go = wide(Kit.mainButton("Create account", () -> {}));
        go.setOnAction(e -> worker.run(() -> auth.register(username.getText(), name.getText(), password.getText(), question.getValue(), answer.getText()),
                user -> signIn("Account ready, sign in"), problem::setText));
        show(Kit.heading("Create an account"), Kit.field("Your name", name), Kit.field("Username", username), Kit.field("Password, 6 characters or more", password),
                Kit.field("Question for resetting your password", question), Kit.field("Your answer", answer), problem, go, Kit.linkButton("Back to sign in", () -> signIn("")));
        name.requestFocus();
    }

    private void askUsername() {
        TextField username = Kit.input("username", "");
        Label problem = Kit.problem();
        Button go = wide(Kit.mainButton("Continue", () -> {}));
        go.setOnAction(e -> worker.run(() -> auth.questionFor(username.getText()), question ->
                question.ifPresentOrElse(q -> reset(username.getText(), q), () -> problem.setText("There is no account with that username.")), problem::setText));
        show(Kit.heading("Reset your password"), Kit.field("Username", username), problem, go, Kit.linkButton("Back to sign in", () -> signIn("")));
        username.requestFocus();
    }

    private void reset(String username, String question) {
        TextField answer = Kit.input("answer", "");
        PasswordField password = password("password");
        Label problem = Kit.problem();
        Button go = wide(Kit.mainButton("Save new password", () -> {}));
        go.setOnAction(e -> worker.run(() -> auth.resetPassword(username, answer.getText(), password.getText()), ok -> {
            if (ok) {
                signIn("Password saved, sign in");
            } else {
                problem.setText("That is not the answer we have.");
            }
        }, problem::setText));
        show(Kit.heading("Reset your password"), Kit.field(question, answer), Kit.field("New password, 6 characters or more", password), problem, go, Kit.linkButton("Back to sign in", () -> signIn("")));
        answer.requestFocus();
    }
}
