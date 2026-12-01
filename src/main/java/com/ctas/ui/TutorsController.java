package com.ctas.ui;

import com.ctas.model.Tutor;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class TutorsController {

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField subjectField;
    @FXML private ComboBox<Integer> maxBox;
    @FXML private TableView<Tutor> table;
    @FXML private TableColumn<Tutor, Integer> idCol;
    @FXML private TableColumn<Tutor, String> nameCol;
    @FXML private TableColumn<Tutor, String> subjectCol;
    @FXML private TableColumn<Tutor, Integer> maxCol;

    @FXML
    private void initialize() {
        maxBox.getItems().addAll(1, 2, 3, 4, 5);
        idCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        nameCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getName()));
        subjectCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getSubjectArea()));
        maxCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getMaxAppointmentsPerDay()));

        AppContext.onChange(this::refresh);
        refresh();
    }

    private void refresh() {
        Dialogs.guard(() -> table.getItems().setAll(AppContext.service().listTutors()));
    }

    @FXML
    private void onRegister() {
        Dialogs.guard(() -> {
            int id = Input.wholeNumber(idField.getText(), "Tutor ID");
            int max = Input.required(maxBox.getValue(), "Choose the max appointments per day");
            AppContext.service().registerTutor(id, nameField.getText(), subjectField.getText(), max);

            idField.clear();
            nameField.clear();
            subjectField.clear();
            maxBox.setValue(null);
            AppContext.fireChange();
        });
    }
}
