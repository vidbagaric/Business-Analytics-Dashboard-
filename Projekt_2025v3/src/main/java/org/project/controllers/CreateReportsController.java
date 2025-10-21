package org.project.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.project.Main;
import org.project.database.Database;
import org.project.database.ReportDatabase;
import org.project.entities.Creator;
import org.project.entities.KPI;
import org.project.entities.Report;
import org.project.exceptions.DatabaseConnectionException;
import org.project.exceptions.InvalidReportException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Controller class for creating and managing reports.
 */
public class CreateReportsController {

    @FXML
    private TextField idField;

    @FXML
    private TextField titleField;

    @FXML
    private ComboBox<Creator> creatorField;

    @FXML
    private TextField contentField;

    @FXML
    private ComboBox<KPI> kpiField;

    private static final String ERROR_REPORT = "Error";
    private static final String ERROR_REPORT_DATABASE = "Error connecting to the database: ";
    private ObservableList<Report> reportList = FXCollections.observableArrayList();
    private ObservableList<KPI> kpiList = FXCollections.observableArrayList();
    private Database database;

    /**
     * Constructs a CreateReportsController and initializes the Database.
     */
    public CreateReportsController() {
        this.database = new Database();
    }

    /**
     * Initializes the controller and sets up the combo boxes and KPI list.
     */
    @FXML
    private void initialize() {
        creatorField.getItems().setAll(Creator.values());
        loadKPIs();
        kpiField.setItems(kpiList);
        kpiField.setCellFactory(param -> new ListCell<KPI>() {
            @Override
            protected void updateItem(KPI item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName());
                }
            }
        });
        kpiField.setButtonCell(new ListCell<KPI>() {
            @Override
            protected void updateItem(KPI item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName());
                }
            }
        });
    }

    /**
     * Loads the KPIs from the database.
     */
    private void loadKPIs() {
        String sql = "SELECT id, name FROM KPIS";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                KPI kpi = new KPI.Builder()
                        .setId(rs.getInt("id"))
                        .setName(rs.getString("name"))
                        .build();
                kpiList.add(kpi);
            }
        } catch (SQLException e) {
            Main.getMainLogger().error("Error loading KPIs: ", e);
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error(ERROR_REPORT_DATABASE, e);
        }
    }

    /**
     * Adds a new report to the database.
     */
    public void addReport() {
        try {
            int id = Integer.parseInt(idField.getText());
            String title = titleField.getText();
            Creator creator = creatorField.getValue();
            String content = contentField.getText();
            KPI kpi = kpiField.getValue();

            if (title.isEmpty() || creator == null || content.isEmpty() || kpi == null) {
                throw new InvalidReportException("All fields must be filled out.");
            }

            Report report = new Report(id, title, creator, content, kpi);

            ReportDatabase reportDatabase = new ReportDatabase();
            reportDatabase.addReportDatabase(report);
            reportList.add(report);
            Main.setLastChange("Added new Report: " + report.getTitle());
            clearFields();
            showAlert("Success", "Report added successfully.");
        } catch (IllegalArgumentException | SQLException e) {
            Main.getMainLogger().error("Error adding report: ", e);
            showAlert(ERROR_REPORT, "Failed to add report: " + e.getMessage());
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error(ERROR_REPORT_DATABASE, e);
            showAlert(ERROR_REPORT, "Failed to connect to the database: " + e.getMessage());
        }
    }

    /**
     * Updates an existing report in the database.
     */
    @FXML
    public void updateReport() {
        try {
            int id = Integer.parseInt(idField.getText());
            String title = titleField.getText();
            Creator creator = creatorField.getValue();
            String content = contentField.getText();
            KPI kpi = kpiField.getValue();

            if (title.isEmpty() || creator == null || content.isEmpty() || kpi == null) {
                throw new InvalidReportException("All fields must be filled out.");
            }

            Report report = new Report(id, title, creator, content, kpi);

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation Dialog");
            alert.setHeaderText("Update Report");
            alert.setContentText("Are you sure you want to update the report?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                updateReportDatabase(report);
                Main.setLastChange("Update new Report: " + report + " to " + idField.getText() +
                        " " + titleField.getText() + " " + creatorField.getValue() + " " + contentField.getText() + " " + kpiField.getValue());
                clearFields();
                showAlert("Success", "Report updated successfully.");
            }
        } catch (IllegalArgumentException | SQLException e) {
            Main.getMainLogger().error("Error updating report: ", e);
            showAlert(ERROR_REPORT, "Failed to update report: " + e.getMessage());
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error(ERROR_REPORT_DATABASE, e);
            showAlert(ERROR_REPORT, "Failed to connect to the database: " + e.getMessage());
        }
    }

    /**
     * Updates the report in the database.
     *
     * @param report the report to update
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    private void updateReportDatabase(Report report) throws SQLException, DatabaseConnectionException {
        String sql = "UPDATE REPORTS SET title = ?, creator = ?, content = ?, kpi_id = ? WHERE id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, report.getTitle());
            pstmt.setString(2, report.getCreator().name());
            pstmt.setString(3, report.getContent());
            pstmt.setInt(4, report.getKpi().getId());
            pstmt.setInt(5, report.getId());
            pstmt.executeUpdate();
        }
    }

    /**
     * Clears the input fields.
     */
    private void clearFields() {
        idField.clear();
        titleField.clear();
        creatorField.setValue(null);
        contentField.clear();
        kpiField.setValue(null);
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