package com.ctas.ui;

import com.ctas.model.Appointment;
import com.ctas.model.Student;
import com.ctas.model.TimeSlots;
import com.ctas.model.Tutor;
import com.ctas.service.CtasService;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.time.LocalDate;

public class BookingController {

    @FXML private ComboBox<Student> studentBox;
    @FXML private ComboBox<Tutor> tutorBox;
    @FXML private TextField subjectField;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<String> slotBox;
    @FXML private Label tutorInfo;

    @FXML
    private void initialize() {
        studentBox.setConverter(new StringConverter<>() {
            @Override public String toString(Student s) { return s == null ? "" : s.getStudentNumber() + " – " + s.getName(); }
            @Override public Student fromString(String text) { return null; }
        });
        tutorBox.setConverter(new StringConverter<>() {
            @Override public String toString(Tutor t) { return t == null ? "" : t.getName() + " (" + t.getSubjectArea() + ")"; }
            @Override public Tutor fromString(String text) { return null; }
        });
        tutorBox.valueProperty().addListener((o, a, t) -> tutorInfo.setText(t == null ? "" :
                "Tutor ID " + t.getId() + " · max " + t.getMaxAppointmentsPerDay() + " sessions per day"));

        slotBox.getItems().addAll(TimeSlots.ALL);

        // Make the "no past dates" rule impossible to break from the UI (the service still enforces it).
        datePicker.setEditable(false);
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        AppContext.onChange(this::refresh);
        refresh();
    }

    private void refresh() {
        Dialogs.guard(() -> {
            CtasService service = AppContext.service();
            Integer studentId = studentBox.getValue() == null ? null : studentBox.getValue().getStudentNumber();
            Integer tutorId = tutorBox.getValue() == null ? null : tutorBox.getValue().getId();

            studentBox.getItems().setAll(service.listStudents());
            tutorBox.getItems().setAll(service.listTutors());

            // keep the user's selection across reloads
            studentBox.getItems().stream().filter(s -> studentId != null && s.getStudentNumber() == studentId)
                    .findFirst().ifPresent(studentBox::setValue);
            tutorBox.getItems().stream().filter(t -> tutorId != null && t.getId() == tutorId)
                    .findFirst().ifPresent(tutorBox::setValue);
        });
    }

    @FXML
    private void onBook() {
        Dialogs.guard(() -> {
            Student student = Input.required(studentBox.getValue(), "Choose a student");
            Tutor tutor = Input.required(tutorBox.getValue(), "Choose a tutor");

            Appointment booked = AppContext.service().book(tutor.getId(), student.getStudentNumber(),
                    subjectField.getText(), datePicker.getValue(), slotBox.getValue());

            onClear();
            AppContext.fireChange();
            Dialogs.info("Appointment " + booked.getId() + " booked for " + student.getName()
                    + " with " + tutor.getName() + " on " + booked.getDate() + " at " + booked.getTimeSlot() + ".");
        });
    }

    @FXML
    private void onClear() {
        subjectField.clear();
        datePicker.setValue(null);
        slotBox.setValue(null);
    }
}
