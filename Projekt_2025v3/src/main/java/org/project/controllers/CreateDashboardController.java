package org.project.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.project.Main;
import org.project.database.Database;
import org.project.entities.*;
import org.project.exceptions.DatabaseConnectionException;
import org.project.services.DashboardService;
import org.project.utils.Alerting;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;
import java.util.function.Function;

/**
 * Controller class for creating and managing dashboards.
 */
public class CreateDashboardController {

    @FXML
    private TextField idField;

    @FXML
    private ComboBox<Creator> creatorField;

    @FXML
    private ComboBox<KPI> kpiField;

    @FXML
    private ComboBox<Report> reportField;

    @FXML
    private ComboBox<Notification> notificationField;

    private DashboardService dashboardService;
    private static final String ERROR_DASHBOARD = "Error";

    /**
     * Constructs a CreateDashboardController and initializes the DashboardService.
     */
    public CreateDashboardController() {
        this.dashboardService = new DashboardService();
    }

    /**
     * Initializes the controller and sets up the combo boxes.
     */
    @FXML
    private void initialize() {
        initializeComboBoxes();
        setComboBoxCellFactories();
    }

    /**
     * Initializes the combo boxes with values.
     */
    private void initializeComboBoxes() {
        creatorField.getItems().setAll(Creator.values());
        kpiField.setItems(dashboardService.loadKPIs());
        reportField.setItems(dashboardService.loadReports());
        notificationField.setItems(dashboardService.loadNotifications());
    }

    /**
     * Sets the cell factories for the combo boxes.
     */
    private void setComboBoxCellFactories() {
        setComboBoxCellFactory(kpiField, KPI::getName);
        setComboBoxCellFactory(reportField, Report::getTitle);
        setComboBoxCellFactory(notificationField, Notification::getTitle);
    }

    /**
     * Sets the cell factory for a combo box.
     *
     * @param comboBox the combo box
     * @param toStringFunction the function to convert the item to a string
     * @param <T> the type of the items in the combo box
     */
    private <T> void setComboBoxCellFactory(ComboBox<T> comboBox, Function<T, String> toStringFunction) {
        comboBox.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : toStringFunction.apply(item));
            }
        });
        comboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : toStringFunction.apply(item));
            }
        });
    }

    /**
     * Adds a new dashboard to the database.
     */
    public void addDashboard() {
        try {
            int id = Integer.parseInt(idField.getText());
            Creator creator = creatorField.getValue();
            KPI kpi = kpiField.getValue();
            Report report = reportField.getValue();
            Notification notification = notificationField.getValue();

            if (creator == null || kpi == null || report == null || notification == null) {
                throw new IllegalArgumentException("All fields must be filled out.");
            }

            Dashboard dashboard = new Dashboard(id, creator, kpi, report, notification);

            String sql = "INSERT INTO DASHBOARD (id, creator, kpi_id, report_id, notification_id) VALUES (?, ?, ?, ?, ?)";
            try (Connection connection = Database.connectToDatabase();
                 PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, dashboard.getId());
                pstmt.setString(2, dashboard.getCreator().name());
                pstmt.setInt(3, dashboard.getKpi().getId());
                pstmt.setInt(4, dashboard.getReport().getId());
                pstmt.setInt(5, dashboard.getNotification().getId());
                pstmt.executeUpdate();
            }

            Main.setLastChange("Added new Dashboard: " + dashboard.getId());
            clearFields();
            Alerting.showAlert("Success", "Dashboard added successfully.");
        } catch (IllegalArgumentException | SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Error adding dashboard: ", e);
            Alerting.showAlert(ERROR_DASHBOARD, "Failed to add dashboard: " + e.getMessage());
        }
    }

    /**
     * Updates an existing dashboard in the database.
     */
    @FXML
    public void updateDashboard() {
        try {
            int id = Integer.parseInt(idField.getText());
            Creator creator = creatorField.getValue();
            KPI kpi = kpiField.getValue();
            Report report = reportField.getValue();
            Notification notification = notificationField.getValue();

            if (creator == null || kpi == null || report == null || notification == null) {
                throw new IllegalArgumentException("All fields must be filled out.");
            }

            Dashboard dashboard = new Dashboard(id, creator, kpi, report, notification);

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation Dialog");
            alert.setHeaderText("Update Dashboard");
            alert.setContentText("Are you sure you want to update the dashboard?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                String sql = "UPDATE DASHBOARD SET creator = ?, kpi_id = ?, report_id = ?, notification_id = ? WHERE id = ?";
                try (Connection connection = Database.connectToDatabase();
                     PreparedStatement pstmt = connection.prepareStatement(sql)) {
                    pstmt.setString(1, dashboard.getCreator().name());
                    pstmt.setInt(2, dashboard.getKpi().getId());
                    pstmt.setInt(3, dashboard.getReport().getId());
                    pstmt.setInt(4, dashboard.getNotification().getId());
                    pstmt.setInt(5, dashboard.getId());
                    int rowsAffected = pstmt.executeUpdate();
                    if (rowsAffected > 0) {
                        Main.setLastChange("Updated Dashboard: " + dashboard.getId());
                        clearFields();
                        Alerting.showAlert("Success", "Dashboard updated successfully.");
                    } else {
                        Alerting.showAlert(ERROR_DASHBOARD, "Failed to update dashboard: No matching dashboard found.");
                    }
                }
            }
        } catch (IllegalArgumentException | SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Error updating dashboard: ", e);
            Alerting.showAlert(ERROR_DASHBOARD, "Failed to update dashboard: " + e.getMessage());
        }
    }

    /**
     * Clears the input fields.
     */
    private void clearFields() {
        idField.clear();
        creatorField.setValue(null);
        kpiField.setValue(null);
        reportField.setValue(null);
        notificationField.setValue(null);
    }
}