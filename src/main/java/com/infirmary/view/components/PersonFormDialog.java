package com.infirmary.view.components;

import java.util.regex.Pattern;

import com.infirmary.view.gateway.PersonRecord;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

/**
 * Add / Edit form for a patient or a doctor. Returns the filled-in record,
 * or nothing if the user cancels. Bad input keeps the form open and shows why.
 */
public class PersonFormDialog extends Dialog<PersonRecord> {
    private static final Pattern NAME_PATTERN = Pattern.compile("[\\p{L} .,'-]+");

    private final String existingId;
    private final TextField nameField = new TextField();
    private final TextField ageField = new TextField();
    private final ToggleGroup genderGroup = new ToggleGroup();
    private final RadioButton male = new RadioButton("Male");
    private final RadioButton female = new RadioButton("Female");
    private final RadioButton other = new RadioButton("Other");
    private final TextField addressField = new TextField();
    private final Label errorLabel = new Label();

    /** noun is "Patient" or "Doctor". Pass null as existing to add a new one. */
    public PersonFormDialog(String noun, PersonRecord existing) {
        existingId = existing == null ? null : existing.getId();
        setTitle((existing == null ? "Add " : "Edit ") + noun);
        setHeaderText(null);

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        male.setToggleGroup(genderGroup);
        female.setToggleGroup(genderGroup);
        other.setToggleGroup(genderGroup);
        ageField.setTextFormatter(new TextFormatter<String>(c -> c.getControlNewText().matches("\\d{0,3}") ? c : null));
        nameField.setPromptText("Full name");
        ageField.setPromptText("0 - 120");
        addressField.setPromptText("Municipality, Province");
        errorLabel.getStyleClass().add("form-error");
        errorLabel.setMaxWidth(340);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 8, 0, 8));
        int row = 0;
        if (existing != null) {
            Label idLabel = new Label(existing.getId());
            idLabel.getStyleClass().add("form-id");
            grid.addRow(row++, new Label(noun + " ID"), idLabel);
        }
        grid.addRow(row++, new Label("Name"), nameField);
        grid.addRow(row++, new Label("Age"), ageField);
        grid.addRow(row++, new Label("Gender"), new HBox(14, male, female, other));
        grid.addRow(row++, new Label("Address"), addressField);
        grid.add(errorLabel, 0, row, 2, 1);
        nameField.setPrefWidth(260);
        getDialogPane().setContent(grid);
        getDialogPane().getStylesheets().add(Theme.stylesheet());

        if (existing != null) {
            nameField.setText(existing.getName());
            ageField.setText(String.valueOf(existing.getAge()));
            addressField.setText(existing.getAddress());
            for (RadioButton option : new RadioButton[] {male, female, other}) {
                if (option.getText().equals(existing.getGender())) {
                    option.setSelected(true);
                }
            }
        }

        // Validate before the dialog closes. Consuming the event keeps it open.
        Node saveButton = getDialogPane().lookupButton(saveType);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            String problem = validate();
            if (problem != null) {
                errorLabel.setText(problem);
                event.consume();
            }
        });
        setResultConverter(button -> button == saveType ? build() : null);
        Platform.runLater(nameField::requestFocus);
    }

    /** Returns a message describing the first problem, or null if the form is fine. */
    private String validate() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            return "Name is required.";
        }
        if (name.length() > 60 || !NAME_PATTERN.matcher(name).matches()) {
            return "Name can only have letters, spaces and . , ' - (60 characters max).";
        }
        String ageText = ageField.getText().trim();
        if (ageText.isEmpty()) {
            return "Age is required.";
        }
        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            return "Age must be a whole number.";
        }
        if (age < 0 || age > 120) {
            return "Age must be between 0 and 120.";
        }
        if (genderGroup.getSelectedToggle() == null) {
            return "Please select a gender.";
        }
        String address = addressField.getText().trim();
        if (address.isEmpty()) {
            return "Address is required.";
        }
        if (address.length() > 100) {
            return "Address is too long (100 characters max).";
        }
        return null;
    }

    private PersonRecord build() {
        RadioButton chosen = (RadioButton) genderGroup.getSelectedToggle();
        return new PersonRecord(existingId, nameField.getText().trim(),
                Integer.parseInt(ageField.getText().trim()), chosen.getText(), addressField.getText().trim());
    }
}
