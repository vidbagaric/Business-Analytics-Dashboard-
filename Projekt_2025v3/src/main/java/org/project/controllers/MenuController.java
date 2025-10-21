package org.project.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Controller class for handling menu actions.
 */
public class MenuController {

    /**
     * Shows the Create Dashboard window.
     */
    @FXML
    private void showCreateDashboard() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/create_dashboard.fxml")));
            Stage stage = new Stage();
            stage.setTitle("Create dashboard");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Shows the Choose Dashboard window.
     */
    @FXML
    private void showChooseDashboard() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/choose_dashboard.fxml")));
            Stage stage = new Stage();
            stage.setTitle("Choose dashboard");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Shows the View Reports window.
     */
    @FXML
    private void showViewReports() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/view_reports.fxml")));
            Stage stage = new Stage();
            stage.setTitle("View reports");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Shows the Create Reports window.
     */
    @FXML
    private void showCreateReports() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/create_reports.fxml")));
            Stage stage = new Stage();
            stage.setTitle("Create reports");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Shows the View KPIs window.
     */
    @FXML
    private void showViewKPIs() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/view_kpis.fxml")));
            Stage stage = new Stage();
            stage.setTitle("View KPIs");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Shows the Create KPIs window.
     */
    @FXML
    private void showCreateKPIs() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/create_kpis.fxml")));
            Stage stage = new Stage();
            stage.setTitle("Create KPIs");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Shows the Create Notifications window.
     */
    @FXML
    private void showCreateNotifications() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/create_notifications.fxml")));
            Stage stage = new Stage();
            stage.setTitle("Create Notifications");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Shows the View Notifications window.
     */
    @FXML
    private void showViewNotifications() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/view_notifications.fxml")));
            Stage stage = new Stage();
            stage.setTitle("View Notifications");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Shows the Changes window.
     */
    @FXML
    private void showChanges() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/changes_show.fxml")));
            Stage stage = new Stage();
            stage.setTitle("Create KPIs");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles the About action and shows an information alert.
     */
    @FXML
    private void handleAbout() {
        showAlert("About", "The Business Analytics and Insights Dashboard is designed to help businesses make data-driven decisions through real-time metrics, KPI tracking, and visual analytics. This platform provides deep insights into performance trends, helping organizations optimize operations and drive growth.");
    }

    /**
     * Shows an alert with the specified title and message.
     *
     * @param title the title of the alert
     * @param message the message of the alert
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}