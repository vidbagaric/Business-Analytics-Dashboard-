package org.project.utils;

import javafx.scene.control.Alert;

/**
 * Utility class for displaying alert messages in the application.
 */
public class Alerting {

    /**
     * Displays an information alert with the specified title and message.
     *
     * @param title the title of the alert
     * @param message the message content of the alert
     */
    public static void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}