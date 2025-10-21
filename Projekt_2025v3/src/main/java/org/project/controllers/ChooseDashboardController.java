package org.project.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.project.Main;
import org.project.database.Database;
import org.project.database.DashboardDatabase;
import org.project.database.KPIsDatabase;
import org.project.database.ReportDatabase;
import org.project.database.NotificationDatabase;
import org.project.exceptions.DatabaseConnectionException;

/**
 * Controller class for choosing and managing dashboards.
 */
public class ChooseDashboardController {

    @FXML
    private ListView<Integer> dashboardListView;
    private static final String ERROR_DASHBOARD = "Error";
    private ObservableList<Integer> dashboardIds = FXCollections.observableArrayList();
    private DashboardDatabase dashboardDatabase;

    /**
     * Initializes the controller and loads the dashboard IDs.
     */
    @FXML
    public void initialize() {
        dashboardDatabase = new DashboardDatabase(new KPIsDatabase(), new ReportDatabase(), new NotificationDatabase());
        loadDashboardIds();
        dashboardListView.setItems(dashboardIds);
        dashboardListView.setOnMouseClicked(this::handleDashboardClick);
    }

    /**
     * Loads the dashboard IDs from the database.
     */
    private void loadDashboardIds() {
        String sql = "SELECT id FROM DASHBOARD";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                dashboardIds.add(rs.getInt("id"));
            }
        } catch (SQLException e) {
            Main.getMainLogger().error("Failed to load dashboard IDs: ", e);
            showAlert(ERROR_DASHBOARD, "Failed to load dashboard IDs: " + e.getMessage());
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Failed to connect to the database: ", e);
            showAlert(ERROR_DASHBOARD, "Failed to connect to the database: " + e.getMessage());
        }
    }

    /**
     * Handles the event when a dashboard is clicked.
     *
     * @param event the mouse event
     */
    private void handleDashboardClick(MouseEvent event) {
        if (event.getClickCount() == 2) {
            Integer selectedId = dashboardListView.getSelectionModel().getSelectedItem();
            if (selectedId != null) {
                openDashboardView(selectedId);
            }
        }
    }

    /**
     * Opens the view for the selected dashboard.
     *
     * @param dashboardId the ID of the selected dashboard
     */
    private void openDashboardView(int dashboardId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view_dashboard.fxml"));
            Parent root = loader.load();
            ViewDashboardController controller = loader.getController();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            controller.initialize(dashboardId);
            stage.show();
        } catch (IOException e) {
            Main.getMainLogger().error("Failed to open dashboard view: ", e);
            showAlert(ERROR_DASHBOARD, "Failed to open dashboard view: " + e.getMessage());
        }
    }

    /**
     * Refreshes the list of dashboards.
     */
    @FXML
    private void refreshDashboard() {
        dashboardIds.clear();
        loadDashboardIds();
    }

    /**
     * Deletes the selected dashboard.
     */
    @FXML
    private void deleteDashboard() {
        Integer selectedId = dashboardListView.getSelectionModel().getSelectedItem();
        if (selectedId != null) {
            try {
                dashboardDatabase.deleteDashboard(selectedId);
                dashboardIds.remove(selectedId);
                Main.setLastChange("Deleted Dashboard: " + selectedId);
                showAlert("Success", "Dashboard deleted successfully.");
            } catch (SQLException | DatabaseConnectionException e) {
                Main.getMainLogger().error("Failed to delete dashboard: ", e);
                showAlert(ERROR_DASHBOARD, "Failed to delete dashboard: " + e.getMessage());
            }
        } else {
            showAlert("Warning", "Please select a dashboard to delete.");
        }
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