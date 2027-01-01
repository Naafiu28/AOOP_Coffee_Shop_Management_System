package com.naafiu.cafeshop.ui;

import java.util.List;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Tables whose columns are plain functions of the row. Sorting uses the real value, so $10.00 comes after $9.50. */
final class Tables {
    private Tables() {}

    static <R> TableView<R> of(List<R> rows, String id) {
        TableView<R> table = new TableView<>(FXCollections.observableArrayList(rows));
        table.setId(id);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        return table;
    }

    static <R, V> TableColumn<R, V> add(TableView<R> table, String title, double width, boolean number, Function<R, V> value) {
        TableColumn<R, V> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setMinWidth(width * 0.7);
        column.setReorderable(false);
        column.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(value.apply(row.getValue())));
        column.getStyleClass().add(number ? "number" : "words");
        table.getColumns().add(column);
        return column;
    }
}
