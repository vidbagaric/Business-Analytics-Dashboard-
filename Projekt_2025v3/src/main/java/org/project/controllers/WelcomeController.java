package org.project.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller class for the welcome screen.
 */
public class WelcomeController {

    @FXML
    private Label welcomeLabel;

    /**
     * Initializes the controller.
     * This method is intentionally left empty as the controller does not require initialization.
     */
    @FXML
    private void initialize() {
        // This method is intentionally left empty as the controller does not require initialization.
    }

    /**
     * Sets the welcome message with the specified username.
     *
     * @param username the username to include in the welcome message
     */
    public void setWelcomeMessage(String username) {
        welcomeLabel.setText("Hello, " + username + "!");
    }
}