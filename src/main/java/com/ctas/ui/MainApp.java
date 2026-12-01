package com.ctas.ui;

import com.ctas.db.Database;
import com.ctas.exception.CtasException;
import com.ctas.service.CtasService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.logging.Level;
import java.util.logging.Logger;

public class MainApp extends Application {

    private static final Logger LOG = Logger.getLogger(MainApp.class.getName());

    @Override
    public void start(Stage stage) throws Exception {
        // Last line of defence: anything unexpected becomes a dialog + log entry, not a silent failure.
        Thread.setDefaultUncaughtExceptionHandler((thread, e) -> {
            LOG.log(Level.SEVERE, "Unexpected error", e);
            Platform.runLater(() -> Dialogs.error("Unexpected error: " + e));
        });

        try {
            AppContext.init(new CtasService(new Database(Database.defaultPath())));
        } catch (CtasException e) {
            LOG.log(Level.SEVERE, "Could not open the database", e);
            Dialogs.error("Could not open the database:\n" + e.getMessage());
            Platform.exit();
            return;
        }

        Parent root = FXMLLoader.load(MainApp.class.getResource("main.fxml"));
        Scene scene = new Scene(root, 1000, 640);
        scene.getStylesheets().add(MainApp.class.getResource("style.css").toExternalForm());

        stage.setTitle("Campus Tutoring Appointment System (CTAS)");
        stage.setMinWidth(860);
        stage.setMinHeight(520);
        stage.setScene(scene);
        stage.show();
    }
}
