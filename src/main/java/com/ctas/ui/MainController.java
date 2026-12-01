package com.ctas.ui;

import com.ctas.service.SampleData;
import javafx.application.Platform;
import javafx.fxml.FXML;

public class MainController {

    @FXML
    private void onLoadSample() {
        Dialogs.guard(() -> {
            int added = SampleData.load(AppContext.service());
            AppContext.fireChange();
            Dialogs.info(added == 0
                    ? "Sample data is already loaded."
                    : "Added " + added + " sample records.");
        });
    }

    @FXML
    private void onExit() {
        Platform.exit();
    }

    @FXML
    private void onAbout() {
        Dialogs.info("Campus Tutoring Appointment System\n\n"
                + "JavaFX + JDBC + SQLite\n"
                + "Data file: " + com.ctas.db.Database.defaultPath());
    }
}
