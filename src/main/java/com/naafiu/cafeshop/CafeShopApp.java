package com.naafiu.cafeshop;

import com.naafiu.cafeshop.model.BakeryItem;
import com.naafiu.cafeshop.model.CoffeeBeverage;
import com.naafiu.cafeshop.model.ColdDrink;
import com.naafiu.cafeshop.model.MenuCategory;
import com.naafiu.cafeshop.model.MenuItem;
import com.naafiu.cafeshop.model.Order;
import com.naafiu.cafeshop.model.OrderItem;
import com.naafiu.cafeshop.model.User;
import com.naafiu.cafeshop.repository.InMemoryMenuRepository;
import com.naafiu.cafeshop.repository.InMemoryOrderRepository;
import com.naafiu.cafeshop.repository.InMemoryUserRepository;
import com.naafiu.cafeshop.service.AuthService;
import com.naafiu.cafeshop.service.CafeService;
import com.naafiu.cafeshop.service.ReceiptGenerator;
import com.naafiu.cafeshop.strategy.DiscountStrategy;
import com.naafiu.cafeshop.strategy.MemberDiscount;
import com.naafiu.cafeshop.strategy.NoDiscount;
import com.naafiu.cafeshop.strategy.StudentDiscount;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * JavaFX Desktop Application entry point for the AOOP Coffee Shop Management System.
 *
 * <p>Runs immediately in offline in-memory mode with seeded menu items and a default
 * demo account (admin / admin123). MySQL JDBC persistence is provided by
 * {@code JdbcMenuRepository} and {@code sql/cafe_schema.sql}.
 */
public class CafeShopApp extends Application {
    private static final DateTimeFormatter ORDER_TIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AuthService authService;
    private final CafeService cafeService;
    private final ObservableList<MenuItem> menuData = FXCollections.observableArrayList();
    private final ObservableList<OrderItem> cartData = FXCollections.observableArrayList();
    private final ObservableList<Order> orderData = FXCollections.observableArrayList();

    private Stage primaryStage;
    private User currentUser;

    // Dashboard controls refreshed across tabs
    private Label ordersTodayLabel;
    private Label dailyIncomeLabel;
    private Label totalIncomeLabel;
    private Label unitsSoldLabel;
    private BarChart<String, Number> salesChart;

    // POS summary labels
    private Label subtotalLabel;
    private Label discountLabel;
    private Label taxLabel;
    private Label grandTotalLabel;
    private Label changeLabel;
    private ComboBox<DiscountStrategy> discountBox;
    private TextField amountPaidField;
    private TextField customerField;
    private TextArea receiptArea;
    private Order lastOrder;

    public CafeShopApp() {
        InMemoryUserRepository userRepo = new InMemoryUserRepository();
        userRepo.seedDefaultAdmin();
        InMemoryMenuRepository menuRepo = new InMemoryMenuRepository();
        menuRepo.seedDefaults();
        InMemoryOrderRepository orderRepo = new InMemoryOrderRepository();

        this.authService = new AuthService(userRepo);
        this.cafeService = new CafeService(menuRepo, orderRepo);
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("Brew & Bean — Coffee Shop Management System (AOOP)");
        stage.setMinWidth(1040);
        stage.setMinHeight(680);
        showAuthScene();
        stage.show();
    }

    private void applyStylesheet(Scene scene) {
        URL css = getClass().getResource("/styles/styles.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
    }

    private void showAuthScene() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("auth-root");

        VBox brandPane = new VBox(16);
        brandPane.getStyleClass().add("auth-brand");
        brandPane.setAlignment(Pos.CENTER_LEFT);
        brandPane.setPadding(new Insets(48));
        brandPane.setPrefWidth(420);

        Label emblem = new Label("BREW & BEAN");
        emblem.getStyleClass().add("brand-title");
        Label subtitle = new Label("Coffee Shop Management System");
        subtitle.getStyleClass().add("brand-subtitle");
        Label desc = new Label(
                "Advanced Object-Oriented Programming (AOOP)\n"
                        + "JavaFX POS • Strategy Discounts • Repository Pattern\n"
                        + "Inventory CRUD • Salted Auth • MySQL JDBC Ready");
        desc.getStyleClass().add("brand-copy");
        Label demoHint = new Label("Demo Admin:  admin  /  admin123\nSecurity Answer:  espresso");
        demoHint.getStyleClass().add("demo-pill");

        brandPane.getChildren().addAll(emblem, subtitle, desc, demoHint);

        StackPane formHolder = new StackPane();
        formHolder.setPadding(new Insets(40));
        formHolder.getChildren().add(buildLoginCard(formHolder));

        root.setLeft(brandPane);
        root.setCenter(formHolder);

        Scene scene = new Scene(root, 1080, 680);
        applyStylesheet(scene);
        primaryStage.setScene(scene);
    }

    private VBox buildLoginCard(StackPane host) {
        VBox card = new VBox(14);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(400);

        Label heading = new Label("Welcome Back");
        heading.getStyleClass().add("card-title");
        Label sub = new Label("Sign in to access the cafe POS & dashboard");
        sub.getStyleClass().add("muted-text");

        TextField userField = new TextField();
        userField.setPromptText("Username (e.g. admin)");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        Label feedback = new Label();
        feedback.getStyleClass().add("error-text");

        Button signInBtn = new Button("Sign In");
        signInBtn.getStyleClass().add("primary-btn");
        signInBtn.setMaxWidth(Double.MAX_VALUE);
        signInBtn.setOnAction(e -> {
            Optional<User> loggedIn = authService.login(userField.getText(), passField.getText());
            if (loggedIn.isPresent()) {
                currentUser = loggedIn.get();
                showMainWorkspace();
            } else {
                feedback.setText("Invalid username or password.");
            }
        });
        passField.setOnAction(e -> signInBtn.fire());

        HBox links = new HBox(16);
        links.setAlignment(Pos.CENTER);
        Button registerLink = new Button("Create Account");
        registerLink.getStyleClass().add("link-btn");
        registerLink.setOnAction(e -> {
            host.getChildren().setAll(buildRegisterCard(host));
        });

        Button forgotLink = new Button("Forgot Password?");
        forgotLink.getStyleClass().add("link-btn");
        forgotLink.setOnAction(e -> {
            host.getChildren().setAll(buildResetCard(host));
        });
        links.getChildren().addAll(registerLink, forgotLink);

        card.getChildren().addAll(heading, sub, new Label("Username"), userField,
                new Label("Password"), passField, feedback, signInBtn, links);
        return card;
    }

    private VBox buildRegisterCard(StackPane host) {
        VBox card = new VBox(10);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(400);

        Label heading = new Label("Register Staff Account");
        heading.getStyleClass().add("card-title");

        TextField userField = new TextField();
        userField.setPromptText("Username");
        TextField nameField = new TextField();
        nameField.setPromptText("Full name");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Password (min 6 chars)");
        TextField questionField = new TextField("What is your favorite coffee?");
        TextField answerField = new TextField();
        answerField.setPromptText("Security answer");
        Label feedback = new Label();
        feedback.getStyleClass().add("error-text");

        Button createBtn = new Button("Register");
        createBtn.getStyleClass().add("primary-btn");
        createBtn.setMaxWidth(Double.MAX_VALUE);
        createBtn.setOnAction(e -> {
            try {
                authService.register(
                        userField.getText(),
                        nameField.getText(),
                        passField.getText(),
                        questionField.getText(),
                        answerField.getText());
                showInfo("Account Created", "Staff account registered. You can sign in now.");
                host.getChildren().setAll(buildLoginCard(host));
            } catch (RuntimeException ex) {
                feedback.setText(ex.getMessage());
            }
        });

        Button backBtn = new Button("Back to Sign In");
        backBtn.getStyleClass().add("link-btn");
        backBtn.setOnAction(e -> host.getChildren().setAll(buildLoginCard(host)));

        card.getChildren().addAll(heading, userField, nameField, passField,
                questionField, answerField, feedback, createBtn, backBtn);
        return card;
    }

    private VBox buildResetCard(StackPane host) {
        VBox card = new VBox(12);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(400);

        Label heading = new Label("Reset Password");
        heading.getStyleClass().add("card-title");

        TextField userField = new TextField();
        userField.setPromptText("Username");
        TextField answerField = new TextField();
        answerField.setPromptText("Security answer");
        PasswordField newPassField = new PasswordField();
        newPassField.setPromptText("New password (min 6 chars)");
        Label feedback = new Label();
        feedback.getStyleClass().add("error-text");

        Button resetBtn = new Button("Update Password");
        resetBtn.getStyleClass().add("primary-btn");
        resetBtn.setMaxWidth(Double.MAX_VALUE);
        resetBtn.setOnAction(e -> {
            boolean ok = authService.resetPassword(
                    userField.getText(), answerField.getText(), newPassField.getText());
            if (ok) {
                showInfo("Password Reset", "Your password has been updated.");
                host.getChildren().setAll(buildLoginCard(host));
            } else {
                feedback.setText("Verification failed. Check username, answer, or length (6+).");
            }
        });

        Button backBtn = new Button("Back to Sign In");
        backBtn.getStyleClass().add("link-btn");
        backBtn.setOnAction(e -> host.getChildren().setAll(buildLoginCard(host)));

        card.getChildren().addAll(heading, userField, answerField, newPassField,
                feedback, resetBtn, backBtn);
        return card;
    }

    private void showMainWorkspace() {
        refreshData();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");

        StackPane contentPane = new StackPane();
        contentPane.setPadding(new Insets(20));

        Node dashboardView = buildDashboardView();
        Node inventoryView = buildInventoryView();
        Node posView = buildPosView();
        Node ordersView = buildOrdersView();
        contentPane.getChildren().setAll(dashboardView);

        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(22, 14, 18, 14));
        sidebar.setPrefWidth(220);

        Label logo = new Label("BREW & BEAN");
        logo.getStyleClass().add("sidebar-brand");
        Label userBadge = new Label(currentUser.getFullName() + "\n(" + currentUser.getRole() + ")");
        userBadge.getStyleClass().add("sidebar-user");

        Button dashBtn = createNavButton("Dashboard");
        Button invBtn = createNavButton("Inventory / Menu");
        Button posBtn = createNavButton("POS / New Order");
        Button ordBtn = createNavButton("Order History");

        dashBtn.setOnAction(e -> {
            refreshData();
            contentPane.getChildren().setAll(dashboardView);
        });
        invBtn.setOnAction(e -> {
            refreshData();
            contentPane.getChildren().setAll(inventoryView);
        });
        posBtn.setOnAction(e -> {
            refreshData();
            recalculateTotals();
            contentPane.getChildren().setAll(posView);
        });
        ordBtn.setOnAction(e -> {
            refreshData();
            contentPane.getChildren().setAll(ordersView);
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label modeTag = new Label("Mode: In-Memory\nJDBC: sql/cafe_schema.sql");
        modeTag.getStyleClass().add("sidebar-meta");

        Button signOutBtn = new Button("Sign Out");
        signOutBtn.getStyleClass().add("danger-btn");
        signOutBtn.setMaxWidth(Double.MAX_VALUE);
        signOutBtn.setOnAction(e -> {
            currentUser = null;
            cartData.clear();
            showAuthScene();
        });

        sidebar.getChildren().addAll(logo, userBadge, new Separator(),
                dashBtn, invBtn, posBtn, ordBtn, spacer, modeTag, signOutBtn);

        root.setLeft(sidebar);
        root.setCenter(contentPane);

        Scene scene = new Scene(root, 1200, 740);
        applyStylesheet(scene);
        primaryStage.setScene(scene);
    }

    private Button createNavButton(String label) {
        Button btn = new Button(label);
        btn.getStyleClass().add("nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        return btn;
    }

    private Node buildDashboardView() {
        VBox view = new VBox(18);
        Label header = new Label("Cafe Dashboard");
        header.getStyleClass().add("page-title");

        ordersTodayLabel = new Label("0");
        dailyIncomeLabel = new Label("$0.00");
        totalIncomeLabel = new Label("$0.00");
        unitsSoldLabel = new Label("0");

        HBox kpis = new HBox(16,
                createKpiCard("Orders Today", ordersTodayLabel),
                createKpiCard("Daily Income", dailyIncomeLabel),
                createKpiCard("Total Income", totalIncomeLabel),
                createKpiCard("Units Sold", unitsSoldLabel));
        for (Node n : kpis.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
        }

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Menu Category");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Units Sold");

        salesChart = new BarChart<>(xAxis, yAxis);
        salesChart.setTitle("Units Sold by Menu Category");
        salesChart.setLegendVisible(false);
        salesChart.setAnimated(false);
        VBox.setVgrow(salesChart, Priority.ALWAYS);

        refreshDashboardMetrics();
        view.getChildren().addAll(header, kpis, salesChart);
        return view;
    }

    private VBox createKpiCard(String title, Label valueLabel) {
        VBox card = new VBox(8);
        card.getStyleClass().add("kpi-card");
        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("kpi-title");
        valueLabel.getStyleClass().add("kpi-value");
        card.getChildren().addAll(titleLbl, valueLabel);
        return card;
    }

    private Node buildInventoryView() {
        VBox view = new VBox(16);
        Label header = new Label("Menu & Inventory Management");
        header.getStyleClass().add("page-title");

        TableView<MenuItem> table = createMenuTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        GridPane form = new GridPane();
        form.getStyleClass().add("panel-card");
        form.setHgap(12);
        form.setVgap(10);
        form.setPadding(new Insets(16));

        TextField idField = new TextField();
        idField.setPromptText("e.g. CF-105");
        TextField nameField = new TextField();
        nameField.setPromptText("Product name");
        ComboBox<MenuCategory> catBox = new ComboBox<>(
                FXCollections.observableArrayList(MenuCategory.values()));
        catBox.setValue(MenuCategory.HOT_COFFEE);
        TextField priceField = new TextField();
        priceField.setPromptText("4.50");
        TextField stockField = new TextField();
        stockField.setPromptText("25");
        TextField noteField = new TextField();
        noteField.setPromptText("Roast / Size / Freshness note");
        CheckBox availCheck = new CheckBox("Available");
        availCheck.setSelected(true);

        form.add(new Label("Product ID"), 0, 0);
        form.add(idField, 1, 0);
        form.add(new Label("Name"), 2, 0);
        form.add(nameField, 3, 0);
        form.add(new Label("Category"), 0, 1);
        form.add(catBox, 1, 1);
        form.add(new Label("Price ($)"), 2, 1);
        form.add(priceField, 3, 1);
        form.add(new Label("Stock"), 0, 2);
        form.add(stockField, 1, 2);
        form.add(new Label("Note"), 2, 2);
        form.add(noteField, 3, 2);
        form.add(availCheck, 1, 3);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, selected) -> {
            if (selected != null) {
                idField.setText(selected.getProductId());
                nameField.setText(selected.getName());
                catBox.setValue(selected.getCategory());
                priceField.setText(String.format("%.2f", selected.getPrice()));
                stockField.setText(String.valueOf(selected.getStock()));
                availCheck.setSelected(selected.isAvailable());
                if (selected instanceof CoffeeBeverage cb) noteField.setText(cb.getRoastNote());
                else if (selected instanceof ColdDrink cd) noteField.setText(cd.getSizeNote());
                else if (selected instanceof BakeryItem bi) noteField.setText(bi.getFreshnessNote());
            }
        });

        Button saveBtn = new Button("Add / Update");
        saveBtn.getStyleClass().add("primary-btn");
        saveBtn.setOnAction(e -> {
            try {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());
                int stock = Integer.parseInt(stockField.getText().trim());
                boolean available = availCheck.isSelected();
                String note = noteField.getText().trim();

                MenuItem item = switch (catBox.getValue()) {
                    case COLD_DRINK -> new ColdDrink(id, name, price, stock, available, note);
                    case BAKERY -> new BakeryItem(id, name, price, stock, available, note);
                    default -> new CoffeeBeverage(id, name, price, stock, available, note);
                };
                cafeService.saveMenuItem(item);
                refreshData();
            } catch (RuntimeException ex) {
                showError("Invalid Product", ex.getMessage());
            }
        });

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.getStyleClass().add("danger-btn");
        deleteBtn.setOnAction(e -> {
            MenuItem selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                cafeService.deleteMenuItem(selected.getProductId());
                refreshData();
            }
        });

        Button clearBtn = new Button("Clear");
        clearBtn.setOnAction(e -> {
            idField.clear();
            nameField.clear();
            priceField.clear();
            stockField.clear();
            noteField.clear();
            availCheck.setSelected(true);
        });

        HBox actions = new HBox(10, saveBtn, deleteBtn, clearBtn);
        form.add(actions, 2, 3, 2, 1);

        view.getChildren().addAll(header, table, form);
        return view;
    }

    private Node buildPosView() {
        HBox split = new HBox(16);

        // Left side: Menu selector
        VBox left = new VBox(12);
        HBox.setHgrow(left, Priority.ALWAYS);
        Label header = new Label("Point of Sale (POS)");
        header.getStyleClass().add("page-title");

        TableView<MenuItem> menuTable = createMenuTable();
        VBox.setVgrow(menuTable, Priority.ALWAYS);

        Spinner<Integer> qtySpinner = new Spinner<>(1, 50, 1);
        qtySpinner.setPrefWidth(80);
        Button addBtn = new Button("Add to Cart");
        addBtn.getStyleClass().add("primary-btn");
        addBtn.setOnAction(e -> {
            MenuItem selected = menuTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("No Selection", "Please select a menu item first.");
                return;
            }
            if (!selected.isAvailable()) {
                showError("Unavailable", selected.getName() + " is currently out of stock.");
                return;
            }
            cartData.add(new OrderItem(selected, qtySpinner.getValue()));
            recalculateTotals();
        });

        HBox addBar = new HBox(10, new Label("Quantity:"), qtySpinner, addBtn);
        addBar.setAlignment(Pos.CENTER_LEFT);
        left.getChildren().addAll(header, menuTable, addBar);

        // Right side: Cart, discount strategy, checkout, and receipt
        VBox right = new VBox(10);
        right.getStyleClass().add("panel-card");
        right.setPrefWidth(390);
        right.setPadding(new Insets(16));

        Label cartTitle = new Label("Current Order");
        cartTitle.getStyleClass().add("card-title");

        customerField = new TextField();
        customerField.setPromptText("Customer name (optional)");

        TableView<OrderItem> cartTable = new TableView<>(cartData);
        cartTable.setPrefHeight(180);
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        TableColumn<OrderItem, String> cItem = new TableColumn<>("Item");
        cItem.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getItemName()));
        TableColumn<OrderItem, String> cQty = new TableColumn<>("Qty");
        cQty.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getQuantity())));
        TableColumn<OrderItem, String> cTot = new TableColumn<>("Total");
        cTot.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("$%.2f", d.getValue().getLineTotal())));
        cartTable.getColumns().addAll(List.of(cItem, cQty, cTot));

        Button removeLineBtn = new Button("Remove Selected Line");
        removeLineBtn.setOnAction(e -> {
            OrderItem sel = cartTable.getSelectionModel().getSelectedItem();
            if (sel != null) {
                cartData.remove(sel);
                recalculateTotals();
            }
        });

        discountBox = new ComboBox<>(FXCollections.observableArrayList(
                new NoDiscount(), new StudentDiscount(), new MemberDiscount()));
        discountBox.setValue(discountBox.getItems().get(0));
        discountBox.setMaxWidth(Double.MAX_VALUE);
        discountBox.setOnAction(e -> recalculateTotals());

        subtotalLabel = new Label("$0.00");
        discountLabel = new Label("-$0.00");
        taxLabel = new Label("$0.00");
        grandTotalLabel = new Label("$0.00");
        grandTotalLabel.getStyleClass().add("grand-total");
        changeLabel = new Label("$0.00");

        GridPane summary = new GridPane();
        summary.setHgap(12);
        summary.setVgap(4);
        summary.addRow(0, new Label("Subtotal:"), subtotalLabel);
        summary.addRow(1, new Label("Discount:"), discountLabel);
        summary.addRow(2, new Label("Tax (5%):"), taxLabel);
        summary.addRow(3, new Label("Total:"), grandTotalLabel);
        summary.addRow(4, new Label("Change:"), changeLabel);

        amountPaidField = new TextField();
        amountPaidField.setPromptText("Amount tendered ($)");
        amountPaidField.textProperty().addListener((obs, oldV, newV) -> recalculateTotals());

        Button payBtn = new Button("Complete Payment");
        payBtn.getStyleClass().add("primary-btn");
        payBtn.setMaxWidth(Double.MAX_VALUE);
        payBtn.setOnAction(e -> handleCheckout());

        Button saveReceiptBtn = new Button("Save Receipt (.txt)");
        saveReceiptBtn.setMaxWidth(Double.MAX_VALUE);
        saveReceiptBtn.setOnAction(e -> handleSaveReceipt());

        receiptArea = new TextArea();
        receiptArea.setEditable(false);
        receiptArea.setPrefRowCount(8);
        receiptArea.getStyleClass().add("receipt-box");

        right.getChildren().addAll(
                cartTitle, customerField, cartTable, removeLineBtn,
                new Label("Discount Strategy"), discountBox,
                summary, amountPaidField, payBtn, saveReceiptBtn, receiptArea);

        split.getChildren().addAll(left, right);
        return split;
    }

    private Node buildOrdersView() {
        VBox view = new VBox(14);
        Label header = new Label("Completed Orders");
        header.getStyleClass().add("page-title");

        TableView<Order> table = new TableView<>(orderData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Order, String> colCode = new TableColumn<>("Order Code");
        colCode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOrderCode()));
        TableColumn<Order, String> colCust = new TableColumn<>("Customer");
        colCust.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustomerName()));
        TableColumn<Order, String> colDisc = new TableColumn<>("Discount");
        colDisc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDiscountLabel()));
        TableColumn<Order, String> colUnits = new TableColumn<>("Units");
        colUnits.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getTotalUnits())));
        TableColumn<Order, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("$%.2f", d.getValue().getTotalAmount())));
        TableColumn<Order, String> colBy = new TableColumn<>("Served By");
        colBy.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getServedBy()));
        TableColumn<Order, String> colTime = new TableColumn<>("Timestamp");
        colTime.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCreatedAt().format(ORDER_TIME_FMT)));

        table.getColumns().addAll(List.of(colCode, colCust, colDisc, colUnits, colTotal, colBy, colTime));
        view.getChildren().addAll(header, table);
        return view;
    }

    private TableView<MenuItem> createMenuTable() {
        TableView<MenuItem> table = new TableView<>(menuData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<MenuItem, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProductId()));
        TableColumn<MenuItem, String> colName = new TableColumn<>("Item");
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        TableColumn<MenuItem, String> colCat = new TableColumn<>("Category");
        colCat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategory().getDisplayName()));
        TableColumn<MenuItem, String> colPrice = new TableColumn<>("Price");
        colPrice.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("$%.2f", d.getValue().getPrice())));
        TableColumn<MenuItem, String> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getStock())));
        TableColumn<MenuItem, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().isAvailable() ? "Available" : "Unavailable"));

        table.getColumns().addAll(List.of(colId, colName, colCat, colPrice, colStock, colStatus));
        return table;
    }

    private void recalculateTotals() {
        if (subtotalLabel == null || discountBox == null) return;
        double subtotal = round2(cartData.stream().mapToDouble(OrderItem::getLineTotal).sum());
        DiscountStrategy strategy = discountBox.getValue() == null ? new NoDiscount() : discountBox.getValue();
        double discount = round2(strategy.computeDiscount(subtotal));
        double taxable = Math.max(0.0, subtotal - discount);
        double tax = round2(taxable * CafeService.TAX_RATE);
        double total = round2(taxable + tax);

        subtotalLabel.setText(String.format("$%.2f", subtotal));
        discountLabel.setText(String.format("-$%.2f", discount));
        taxLabel.setText(String.format("$%.2f", tax));
        grandTotalLabel.setText(String.format("$%.2f", total));

        try {
            double paid = Double.parseDouble(amountPaidField.getText().trim());
            changeLabel.setText(String.format("$%.2f", Math.max(0.0, paid - total)));
        } catch (NumberFormatException ignored) {
            changeLabel.setText("$0.00");
        }
    }

    private void handleCheckout() {
        try {
            double paid = Double.parseDouble(amountPaidField.getText().trim());
            Order order = cafeService.placeOrder(
                    customerField.getText(),
                    currentUser.getUsername(),
                    new ArrayList<>(cartData),
                    discountBox.getValue(),
                    paid);
            lastOrder = order;
            receiptArea.setText(ReceiptGenerator.formatReceipt(order));
            cartData.clear();
            amountPaidField.clear();
            customerField.clear();
            refreshData();
            recalculateTotals();
            showInfo("Order Complete", "Order " + order.getOrderCode() + " recorded.");
        } catch (NumberFormatException ex) {
            showError("Invalid Amount", "Enter a valid numeric amount paid.");
        } catch (RuntimeException ex) {
            showError("Checkout Failed", ex.getMessage());
        }
    }

    private void handleSaveReceipt() {
        if (lastOrder == null) {
            showError("No Receipt", "Complete an order before saving a receipt.");
            return;
        }
        try {
            Path saved = ReceiptGenerator.saveReceipt(lastOrder, Path.of("receipts"));
            showInfo("Receipt Saved", "Saved receipt to " + saved.toAbsolutePath());
        } catch (IOException ex) {
            showError("Save Failed", ex.getMessage());
        }
    }

    private void refreshData() {
        menuData.setAll(cafeService.listMenu());
        orderData.setAll(cafeService.listOrders());
        refreshDashboardMetrics();
    }

    private void refreshDashboardMetrics() {
        if (ordersTodayLabel == null) return;
        ordersTodayLabel.setText(String.valueOf(cafeService.getTotalOrdersToday()));
        dailyIncomeLabel.setText(String.format("$%.2f", cafeService.getDailyIncome()));
        totalIncomeLabel.setText(String.format("$%.2f", cafeService.getTotalIncome()));
        unitsSoldLabel.setText(String.valueOf(cafeService.getTotalUnitsSold()));

        Map<String, Integer> byCategory = new LinkedHashMap<>();
        for (MenuCategory cat : MenuCategory.values()) {
            byCategory.put(cat.getDisplayName(), 0);
        }
        for (Order order : cafeService.listOrders()) {
            for (OrderItem line : order.getItems()) {
                byCategory.merge(line.getItem().getCategory().getDisplayName(), line.getQuantity(), Integer::sum);
            }
        }
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<String, Integer> entry : byCategory.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        salesChart.getData().setAll(List.of(series));
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
