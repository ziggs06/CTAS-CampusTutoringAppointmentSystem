package com.ctas.ui;

import com.ctas.model.Appointment;
import com.ctas.model.AppointmentView;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.Locale;

public class AppointmentsController {

    private static final String ALL = "All";

    @FXML private ComboBox<String> statusFilter;
    @FXML private TextField searchField;
    @FXML private Label countLabel;
    @FXML private TableView<AppointmentView> table;
    @FXML private TableColumn<AppointmentView, Integer> idCol;
    @FXML private TableColumn<AppointmentView, LocalDate> dateCol;
    @FXML private TableColumn<AppointmentView, String> timeCol;
    @FXML private TableColumn<AppointmentView, String> studentCol;
    @FXML private TableColumn<AppointmentView, String> tutorCol;
    @FXML private TableColumn<AppointmentView, String> subjectCol;
    @FXML private TableColumn<AppointmentView, String> statusCol;
    @FXML private Button completeBtn;
    @FXML private Button missedBtn;
    @FXML private Button cancelBtn;

    private final ObservableList<AppointmentView> rows = FXCollections.observableArrayList();
    private FilteredList<AppointmentView> filtered;

    @FXML
    private void initialize() {
        statusFilter.getItems().add(ALL);
        statusFilter.getItems().addAll(Appointment.STATUSES);
        statusFilter.setValue(ALL);

        idCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));
        dateCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().date()));
        timeCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().timeSlot()));
        studentCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                c.getValue().studentName() + " (" + c.getValue().studentNumber() + ")"));
        tutorCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().tutorName()));
        subjectCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().subject()));
        statusCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().status()));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                getStyleClass().removeIf(s -> s.startsWith("status-"));
                setText(empty ? null : status);
                if (!empty && status != null) {
                    getStyleClass().add("status-" + status.toLowerCase(Locale.ROOT));
                }
            }
        });

        filtered = new FilteredList<>(rows, v -> true);
        SortedList<AppointmentView> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        statusFilter.valueProperty().addListener((o, a, b) -> applyFilter());
        searchField.textProperty().addListener((o, a, b) -> applyFilter());
        table.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> updateButtons());

        AppContext.onChange(this::refresh);
        refresh();
    }

    private void refresh() {
        Dialogs.guard(() -> {
            rows.setAll(AppContext.service().listAppointments());
            applyFilter();
            updateButtons();
        });
    }

    private void applyFilter() {
        String status = statusFilter.getValue();
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        filtered.setPredicate(v -> {
            boolean statusOk = status == null || ALL.equals(status) || status.equals(v.status());
            boolean textOk = query.isEmpty() || (v.id() + " " + v.studentName() + " " + v.studentNumber() + " "
                    + v.tutorName() + " " + v.subject()).toLowerCase(Locale.ROOT).contains(query);
            return statusOk && textOk;
        });
        countLabel.setText(filtered.size() + " of " + rows.size() + " appointments");
    }

    private void updateButtons() {
        AppointmentView selected = table.getSelectionModel().getSelectedItem();
        boolean canChange = selected != null && "Booked".equals(selected.status());   // other statuses are final
        completeBtn.setDisable(!canChange);
        missedBtn.setDisable(!canChange);
        cancelBtn.setDisable(!canChange);
    }

    @FXML private void onComplete() { changeStatus("Completed"); }
    @FXML private void onMissed()   { changeStatus("Missed"); }
    @FXML private void onCancel()   { changeStatus("Cancelled"); }

    private void changeStatus(String newStatus) {
        AppointmentView selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        if (!Dialogs.confirm("Mark appointment #" + selected.id() + " (" + selected.studentName()
                + ") as " + newStatus + "?\nThis can't be changed afterwards.")) {
            return;
        }
        Dialogs.guard(() -> {
            AppContext.service().updateAppointmentStatus(selected.id(), newStatus);
            AppContext.fireChange();
        });
    }
}
