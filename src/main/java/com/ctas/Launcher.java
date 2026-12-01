package com.ctas;

import com.ctas.ui.MainApp;
import javafx.application.Application;

/**
 * Entry point for the runnable fat jar. JavaFX refuses to start from a main class that extends
 * Application when it is not on the module path, so the jar's Main-Class is this plain class.
 */
public final class Launcher {
    private Launcher() { }

    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
