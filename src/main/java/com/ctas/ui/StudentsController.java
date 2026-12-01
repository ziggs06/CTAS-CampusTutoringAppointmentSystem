package com.ctas.ui;

import com.ctas.model.Student;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class StudentsController {

    @FXML private TextField numberField;
    @FXML private TextField nameField;
    @FXML private TextField programmeField;
    @FXML private ComboBox<Integer> yearBox;
    @FXML private TableView<Student> table;
    @FXML private TableColumn<Student, Integer> numberCol;
    @FXML private TableColumn<Student, String> nameCol;
    @FXML private TableColumn<Student, String> programmeCol;
    @FXML private TableColumn<Student, Integer> yearCol;

    @FXML
    private void initialize() {
        yearBox.getItems().addAll(1, 2, 3, 4);
        numberCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getStudentNumber()));
        nameCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getName()));
        programmeCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getProgramme()));
        yearCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getYearOfStudy()));

        AppContext.onChange(this::refresh);
        refresh();
    }

    private void refresh() {
        Dialogs.guard(() -> table.getItems().setAll(AppContext.service().listStudents()));
    }

    @FXML
    private void onRegister() {
        Dialogs.guard(() -> {
            int number = Input.wholeNumber(numberField.getText(), "Student number");
            int year = Input.required(yearBox.getValue(), "Choose a year of study");
            AppContext.service().registerStudent(number, nameField.getText(), programmeField.getText(), year);

            numberField.clear();
            nameField.clear();
            programmeField.clear();
            yearBox.setValue(null);
            AppContext.fireChange();
        });
    }
}
