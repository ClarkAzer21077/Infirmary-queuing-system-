package com.infirmary.view.components;

import java.util.function.Consumer;

import com.infirmary.view.gateway.PersonRecord;

import javafx.scene.control.TableColumn;

/** Table for patients or doctors. Both have the same columns, so one class serves both. */
public class PersonTable extends RecordTable<PersonRecord> {
    private final String noun;

    /** noun is "Patient" or "Doctor". */
    public PersonTable(String noun, Consumer<PersonRecord> onEdit, Consumer<PersonRecord> onDelete) {
        super(onEdit, onDelete);
        this.noun = noun.toLowerCase();

        addTextColumn("ID", 0.11, true, PersonRecord::getId);
        addTextColumn("Name", 0.28, false, PersonRecord::getName);
        TableColumn<PersonRecord, String> age = addTextColumn("Age", 0.08, true, p -> String.valueOf(p.getAge()));
        age.setComparator((a, b) -> Integer.compare(Integer.parseInt(a), Integer.parseInt(b)));
        addTextColumn("Gender", 0.11, true, PersonRecord::getGender);
        addTextColumn("Address", 0.27, false, PersonRecord::getAddress);
        addActionColumn(0.11);
        setEmptyMessage("No " + this.noun + "s found.");
    }

    @Override
    public String describe(PersonRecord row) {
        return noun + " " + row.getName() + " (" + row.getId() + ")";
    }
}
