package org.project.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.project.Main;
import org.project.database.Database;
import org.project.database.NotificationDatabase;
import org.project.entities.*;
import org.project.exceptions.DatabaseConnectionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Controller class for creating and managing notifications.
 */
public class CreateNotificationsController {

    @FXML
    private TextField idField;

    @FXML
    private TextField titleField;

    @FXML
    private ComboBox<Report> reportField;

    @FXML
    private ComboBox<Priority> priorityField;

    @FXML
    private ComboBox<NotificationType> notificationTypeField;

    @FXML
    private TextField streetNameField;

    @FXML
    private TextField streetNumberField;

    private static final String ERROR_NOTIFICATION = "Error";
    private static final String ERROR_NOTIFICATION_DATA = "Error connecting to the database: ";
    private ObservableList<Report> reportList = FXCollections.observableArrayList();
    private Database database;

    /**
     * Constructs a CreateNotificationsController and initializes the Database.
     */
    public CreateNotificationsController() {
        this.database = new Database();
    }

    /**
     * Initializes the controller and sets up the combo boxes and report list.
     */
    @FXML
    private void initialize() {
        priorityField.setItems(Priority.getPriorityNames());
        notificationTypeField.setItems(NotificationType.getNotificationTypeNames());
        loadReports();
        reportField.setItems(reportList);
        reportField.setCellFactory(param -> new ListCell<Report>() {
            @Override
            protected void updateItem(Report item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getTitle());
                }
            }
        });
        reportField.setButtonCell(new ListCell<Report>() {
            @Override
            protected void updateItem(Report item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getTitle());
                }
            }
        });
    }

    /**
     * Loads the reports from the database.
     */
    private void loadReports() {
        String sql = "SELECT id, title FROM REPORTS";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Report report = new Report(rs.getInt("id"), rs.getString("title"), null, null, null);
                reportList.add(report);
            }
        } catch (SQLException e) {
            Main.getMainLogger().error("Error loading reports: ", e);
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error(ERROR_NOTIFICATION_DATA , e);
        }
    }

    /**
     * Adds a new notification to the database.
     */
    public void addNotification() {
        try {
            int id = Integer.parseInt(idField.getText());
            String title = titleField.getText();
            Report report = reportField.getValue();
            Priority priority = priorityField.getValue();
            NotificationType notificationType = notificationTypeField.getValue();
            String streetName = streetNameField.getText();
            String streetNumber = streetNumberField.getText();

            if (title.isEmpty() || report == null || priority == null || notificationType == null || streetName.isEmpty() || streetNumber.isEmpty()) {
                throw new IllegalArgumentException("All fields must be filled out.");
            }

            Address address = new Address(streetName, streetNumber);
            Notification notification = new Notification(id, title, report, priority, notificationType, address);

            NotificationDatabase notificationDatabase = new NotificationDatabase();
            notificationDatabase.addNotificationDatabase(notification);
            Main.setLastChange("Added new Notification: " + notification.getTitle());
            clearFields();
            showAlert("Success", "Notification added successfully.");
        } catch (IllegalArgumentException | SQLException e) {
            Main.getMainLogger().error("Error adding notification: ", e);
            showAlert(ERROR_NOTIFICATION, "Failed to add notification: " + e.getMessage());
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error(ERROR_NOTIFICATION_DATA, e);
            showAlert(ERROR_NOTIFICATION, "Failed to connect to the database: " + e.getMessage());
        }
    }

    /**
     * Updates an existing notification in the database.
     */
    @FXML
    public void updateNotification() {
        try {
            int id = Integer.parseInt(idField.getText());
            String title = titleField.getText();
            Report report = reportField.getValue();
            Priority priority = priorityField.getValue();
            NotificationType notificationType = notificationTypeField.getValue();
            String streetName = streetNameField.getText();
            String streetNumber = streetNumberField.getText();

            if (title.isEmpty() || report == null || priority == null || notificationType == null || streetName.isEmpty() || streetNumber.isEmpty()) {
                throw new IllegalArgumentException("All fields must be filled out.");
            }

            Address address = new Address(streetName, streetNumber);
            Notification notification = new Notification(id, title, report, priority, notificationType, address);

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation Dialog");
            alert.setHeaderText("Update Notification");
            alert.setContentText("Are you sure you want to update the notification?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                updateNotificationDatabase(notification);
                Main.setLastChange("Updated Notification: " + notification.getTitle());
                clearFields();
                showAlert("Success", "Notification updated successfully.");
            }
        } catch (IllegalArgumentException | SQLException e) {
            Main.getMainLogger().error("Error updating notification: ", e);
            showAlert(ERROR_NOTIFICATION, "Failed to update notification: " + e.getMessage());
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error(ERROR_NOTIFICATION_DATA, e);
            showAlert(ERROR_NOTIFICATION, "Failed to connect to the database: " + e.getMessage());
        }
    }

    /**
     * Updates the notification in the database.
     *
     * @param notification the notification to update
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    private void updateNotificationDatabase(Notification notification) throws SQLException, DatabaseConnectionException {
        String sql = "UPDATE NOTIFICATIONS SET id = ?, title = ?, report_id = ?, priority = ?, notification_type = ?, street_name = ?, street_number = ? WHERE id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, notification.getId());
            pstmt.setString(2, notification.getTitle());
            pstmt.setInt(3, notification.getReport().getId());
            pstmt.setString(4, notification.getPriority().getName());
            pstmt.setString(5, notification.getNotificationType().getName());
            pstmt.setString(6, (String) notification.getAddress().getStreetName());
            pstmt.setString(7, (String) notification.getAddress().getStreetNumber());
            pstmt.setInt(8, notification.getId());
            pstmt.executeUpdate();
        }
    }

    /**
     * Clears the input fields.
     */
    private void clearFields() {
        idField.clear();
        titleField.clear();
        reportField.setValue(null);
        priorityField.setValue(null);
        notificationTypeField.setValue(null);
        streetNameField.clear();
        streetNumberField.clear();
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