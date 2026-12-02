package com.infirmary.view.screens;

import java.util.List;
import java.util.Optional;

import com.infirmary.view.components.CustomButton;
import com.infirmary.view.components.Icons;
import com.infirmary.view.components.PersonFormDialog;
import com.infirmary.view.components.PersonTable;
import com.infirmary.view.gateway.ClinicException;
import com.infirmary.view.gateway.PersonRecord;

import javafx.scene.control.TextField;

/**
 * Everything a Patients page and a Doctors page have in common: the table, the search box,
 * the Add button, the edit and delete flows. The two subclasses only say where the data
 * comes from by implementing loadAll(), save() and remove().
 */
public abstract class PersonRecordsScreen extends BaseScreen {
    private final String noun;
    private final PersonTable table;
    private final TextField searchField = new TextField();

    /** noun is "Patient" or "Doctor". */
    protected PersonRecordsScreen(String noun) {
        super(noun + "s");
        this.noun = noun;
        table = new PersonTable(noun, this::onEdit, this::onDelete);

        searchField.setPromptText("Search " + noun.toLowerCase() + "s...");
        searchField.getStyleClass().add("search-field");
        searchField.setPrefWidth(230);
        searchField.textProperty().addListener((obs, oldText, newText) -> applyFilter(newText));

        CustomButton addButton = new CustomButton("Add " + noun, Icons.PLUS, CustomButton.Kind.PRIMARY);
        addButton.setOnAction(e -> onAdd());

        getToolbar().getChildren().addAll(keepSize(searchField), keepSize(addButton));
        setContent(table);
    }

    protected abstract List<PersonRecord> loadAll() throws ClinicException;

    protected abstract void save(PersonRecord record) throws ClinicException;

    protected abstract void remove(String id) throws ClinicException;

    @Override
    public void refresh() {
        try {
            table.setRecords(loadAll());
        } catch (ClinicException e) {
            showError(e.getMessage());
        }
    }

    private void applyFilter(String text) {
        String query = text == null ? "" : text.trim().toLowerCase();
        table.setFilter(p -> query.isEmpty()
                || p.getId().toLowerCase().contains(query)
                || p.getName().toLowerCase().contains(query)
                || p.getGender().toLowerCase().contains(query)
                || p.getAddress().toLowerCase().contains(query));
    }

    private void onAdd() {
        showForm(null);
    }

    private void onEdit(PersonRecord record) {
        showForm(record);
    }

    private void showForm(PersonRecord existing) {
        PersonFormDialog dialog = new PersonFormDialog(noun, existing);
        if (owner() != null) {
            dialog.initOwner(owner());
        }
        Optional<PersonRecord> result = dialog.showAndWait();
        result.ifPresent(this::saveRecord);
    }

    private void saveRecord(PersonRecord record) {
        boolean isNew = record.isNew();
        try {
            save(record);
            refresh();
            showNotice(noun + (isNew ? " added." : " updated."));
        } catch (ClinicException e) {
            showError(e.getMessage());
        }
    }

    private void onDelete(PersonRecord record) {
        if (!confirm("Delete " + table.describe(record) + "? This can't be undone.")) {
            return;
        }
        try {
            remove(record.getId());
            refresh();
            showNotice(noun + " deleted.");
        } catch (ClinicException e) {
            showError(e.getMessage());
        }
    }
}
