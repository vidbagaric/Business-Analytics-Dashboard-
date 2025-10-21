package org.project.controllers;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.project.Main;
import org.project.database.NotificationDatabase;
import org.project.entities.*;
import org.project.exceptions.DatabaseConnectionException;

import java.sql.SQLException;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller class for viewing and managing notifications.
 */
public class ViewNotificationsController {

    @FXML
    private TableView<Notification<String>> notificationsTable;
    @FXML
    private TableColumn<Notification<String>, Integer> notificationIdColumn;
    @FXML
    private TableColumn<Notification<String>, String> notificationTitleColumn;
    @FXML
    private TableColumn<Notification<String>, String> reportIdColumn;
    @FXML
    private TableColumn<Notification<String>, NotificationType> notificationTypeColumn;
    @FXML
    private TableColumn<Notification<String>, Priority> notificationPriorityColumn;
    @FXML
    private TableColumn<Notification<String>, String> streetNameColumn;
    @FXML
    private TableColumn<Notification<String>, Integer> streetNumberColumn;
    @FXML
    private TextField searchField;

    private static final String ERROR_NOTIFICATION = "Error";

    private ObservableList<Notification<String>> notificationList = FXCollections.observableArrayList();

    /**
     * Initializes the controller and sets up the table columns.
     */
    @FXML
    private void initialize() {
        notificationIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        notificationTitleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        reportIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getReport().getTitle()));
        notificationTypeColumn.setCellValueFactory(new PropertyValueFactory<>("notificationType"));
        notificationPriorityColumn.setCellValueFactory(new PropertyValueFactory<>("priority"));
        streetNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAddress().getStreetName()));
        streetNumberColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getAddress().getStreetNumber()).asObject());

        loadNotificationsFromDatabase();
    }

    /**
     * Loads the notifications from the database and populates the table.
     */
    private void loadNotificationsFromDatabase() {
        notificationList.clear();
        try {
            notificationList.addAll(NotificationDatabase.getAllNotifications());
            notificationsTable.setItems(notificationList);
        } catch (SQLException e) {
            Main.getMainLogger().error("Error loading notifications from database", e);
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Error connecting to the database: ", e);
            showAlert(ERROR_NOTIFICATION, "Failed to connect to the database: " + e.getMessage());
        }
    }

    /**
     * Refreshes the notifications by reloading them from the database.
     */
    @FXML
    public void refreshNotifications() {
        loadNotificationsFromDatabase();
    }

    /**
     * Deletes the selected notification.
     */
    @FXML
    public void deleteNotification() {
        Notification<String> selectedNotification = notificationsTable.getSelectionModel().getSelectedItem();
        if (selectedNotification != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation Dialog");
            alert.setHeaderText("Delete Notification");
            alert.setContentText("Are you sure you want to delete the selected notification?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    new NotificationDatabase().deleteNotification(selectedNotification.getId());
                    refreshNotifications();
                    showAlert("Success", "Notification deleted successfully.");
                    Main.setLastChange("Deleted Notification: " + selectedNotification);
                } catch (SQLException e) {
                    Main.getMainLogger().error("Error deleting notification", e);
                    showAlert(ERROR_NOTIFICATION, "Failed to delete notification.");
                } catch (DatabaseConnectionException e) {
                    Main.getMainLogger().error("Error connecting to the database: ", e);
                    showAlert(ERROR_NOTIFICATION, "Failed to connect to the database: " + e.getMessage());
                }
            }
        } else {
            showAlert(ERROR_NOTIFICATION, "No notification selected for deletion.");
        }
    }

    /**
     * Searches for notifications based on the search text and updates the table.
     */
    @FXML
    private void searchNotifications() {
        String searchText = searchField.getText().toLowerCase();
        if (searchText.isEmpty()) {
            notificationsTable.setItems(notificationList);
        } else {
            ObservableList<Notification<String>> filteredList = notificationList.stream()
                    .filter(notification -> String.valueOf(notification.getId()).toLowerCase().contains(searchText)
                            || notification.getTitle().toLowerCase().contains(searchText)
                            || notification.getNotificationType().getName().toLowerCase().contains(searchText)
                            || notification.getPriority().getName().toLowerCase().contains(searchText)
                            || notification.getAddress().toString().toLowerCase().contains(searchText))
                    .collect(Collectors.toCollection(FXCollections::observableArrayList));
            notificationsTable.setItems(filteredList);
        }
    }

    /**
     * Sets the notification ID and loads the corresponding notification.
     *
     * @param notificationId the ID of the notification to load
     */
    public void setNotificationId(int notificationId) {
        try {
            NotificationDatabase notificationDatabase = new NotificationDatabase();
            Notification notification = notificationDatabase.getNotificationById(notificationId);
            if (notification != null) {
                notificationList.clear();
                notificationList.add(notification);
                notificationsTable.setItems(notificationList);
            } else {
                showAlert(ERROR_NOTIFICATION, "Notification not found.");
            }
        } catch (SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Error loading notification", e);
            showAlert(ERROR_NOTIFICATION, "Failed to load notification: " + e.getMessage());
        }
    }

    /**
     * Shows an alert with the specified title and message.
     *
     * @param title the title of the alert
     * @param message the message of the alert
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}