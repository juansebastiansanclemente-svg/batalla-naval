package com.battleship.view;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;

/**
 * Small helper for consistent confirmation and error dialogs.
 *
 * @author Batalla Naval team
 */
public final class Alerts {

    private static final String STYLESHEET = "/com/battleship/view/game.css";

    private Alerts() {
        // Utility class.
    }

    /**
     * Shows a confirmation dialog.
     *
     * @param title   window title
     * @param header  short header
     * @param message explanation
     * @return {@code true} if the user accepted
     */
    public static boolean confirm(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        style(alert.getDialogPane());
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Shows an information dialog.
     *
     * @param header  short header
     * @param message explanation
     */
    public static void info(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Batalla Naval");
        alert.setHeaderText(header);
        alert.setContentText(message);
        style(alert.getDialogPane());
        alert.showAndWait();
    }

    /**
     * Shows an error dialog.
     *
     * @param header  short header
     * @param message explanation
     */
    public static void error(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Batalla Naval");
        alert.setHeaderText(header);
        alert.setContentText(message);
        style(alert.getDialogPane());
        alert.showAndWait();
    }

    private static void style(DialogPane pane) {
        if (Alerts.class.getResource(STYLESHEET) != null) {
            pane.getStylesheets().add(Alerts.class.getResource(STYLESHEET).toExternalForm());
            pane.getStyleClass().add("app-dialog");
        }
    }
}
