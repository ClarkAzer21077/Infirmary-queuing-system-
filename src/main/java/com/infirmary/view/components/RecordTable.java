package com.infirmary.view.components;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

/**
 * Base class for the three data tables. It owns the parts they all share:
 * search filtering, click-to-sort, column sizing, and the edit/delete buttons.
 * Subclasses only declare their columns and how to describe a row.
 */
public abstract class RecordTable<T> extends TableView<T> {
    private final ObservableList<T> source = FXCollections.observableArrayList();
    private final FilteredList<T> filtered = new FilteredList<>(source, row -> true);
    private final Consumer<T> onEdit;
    private final Consumer<T> onDelete;

    protected RecordTable(Consumer<T> onEdit, Consumer<T> onDelete) {
        this.onEdit = onEdit;
        this.onDelete = onDelete;
        SortedList<T> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(comparatorProperty());
        setItems(sorted);
        getStyleClass().add("record-table");
        setFocusTraversable(false);
    }

    /** Short text for confirmation messages, e.g. "patient Miguel Anselmo (P-001)". */
    public abstract String describe(T row);

    /** Replaces everything in the table. */
    public void setRecords(List<T> records) {
        source.setAll(records);
    }

    /** Shows only rows that pass the test. Use row -> true to show everything. */
    public void setFilter(Predicate<T> filter) {
        filtered.setPredicate(filter);
    }

    /** Adds a column and sizes it as a share of the table width (0.1 = 10%). */
    protected <V> TableColumn<T, V> place(TableColumn<T, V> column, double share, boolean centered) {
        column.prefWidthProperty().bind(widthProperty().multiply(share));
        column.setResizable(false);
        column.setReorderable(false);
        if (centered) {
            column.setStyle("-fx-alignment: CENTER; -fx-text-alignment: center;");
        } else {
            column.getStyleClass().add("left-column");
        }
        getColumns().add(column);
        return column;
    }

    protected TableColumn<T, String> addTextColumn(String title, double share, boolean centered,
                                                   Function<T, String> text) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(text.apply(cell.getValue())));
        return place(column, share, centered);
    }

    /** The last column: a green edit button and a red delete button for each row. */
    protected void addActionColumn(double share) {
        TableColumn<T, Void> column = new TableColumn<>("");
        column.setSortable(false);
        column.setCellFactory(col -> new TableCell<T, Void>() {
            private final CustomButton edit = new CustomButton(null, Icons.EDIT, CustomButton.Kind.EDIT);
            private final CustomButton delete = new CustomButton(null, Icons.DELETE, CustomButton.Kind.DELETE);
            private final HBox box = new HBox(6, edit, delete);

            {
                box.setAlignment(Pos.CENTER_LEFT);
                edit.setOnAction(e -> {
                    T row = rowItem();
                    if (row != null) {
                        onEdit.accept(row);
                    }
                });
                delete.setOnAction(e -> {
                    T row = rowItem();
                    if (row != null) {
                        onDelete.accept(row);
                    }
                });
            }

            private T rowItem() {
                return getTableRow() == null ? null : getTableRow().getItem();
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
        place(column, share, false);
    }

    protected void setEmptyMessage(String message) {
        setPlaceholder(new Label(message));
    }
}
