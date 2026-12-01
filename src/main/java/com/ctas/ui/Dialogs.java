package com.ctas.ui;

import com.ctas.exception.CtasException;
import com.ctas.exception.DataAccessException;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Where exceptions end up. Lower layers throw; controllers wrap their actions in guard(),
 * which shows the friendly message to the user and logs the technical detail.
 */
public final class Dialogs {

    private static final Logger LOG = Logger.getLogger(Dialogs.class.getName());

    private Dialogs() { }

    /** Runs a UI action; any CtasException becomes an error dialog instead of a crash. */
    public static void guard(Runnable action) {
        try {
            action.run();
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, e.getMessage(), e);   // full stack trace + SQL cause go to the log
            error(e.getMessage());
        } catch (CtasException e) {
            error(e.getMessage());                      // validation: just tell the user
        }
    }

    public static void error(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("That didn't work");
        alert.showAndWait();
    }

    public static void info(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
