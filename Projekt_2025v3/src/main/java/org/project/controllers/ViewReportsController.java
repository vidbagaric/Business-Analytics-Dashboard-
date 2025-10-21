package org.project.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.project.Main;
import org.project.database.ReportDatabase;
import org.project.entities.KPI;
import org.project.entities.Report;
import org.project.entities.Creator;
import org.project.exceptions.DatabaseConnectionException;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import org.project.exceptions.InvalidReportException;

import java.sql.SQLException;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller class for viewing and managing reports.
 */
public class ViewReportsController {

    @FXML
    private TableView<Report> reportsTable;
    @FXML
    private TableColumn<Report, Integer> reportIdColumn;
    @FXML
    private TableColumn<Report, String> reportTitleColumn;
    @FXML
    private TableColumn<Report, Creator> reportCreatorColumn;
    @FXML
    private TableColumn<Report, String> reportContentColumn;
    @FXML
    private TableColumn<Report, KPI> reportKpiColumn;
    @FXML
    private TextField searchField;
    private static final String ERROR_REPORT = "Error";

    private ObservableList<Report> reportList = FXCollections.observableArrayList();

    /**
     * Initializes the controller and sets up the table columns.
     */
    @FXML
    private void initialize() {
        reportIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        reportTitleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        reportCreatorColumn.setCellValueFactory(new PropertyValueFactory<>("creator"));
        reportContentColumn.setCellValueFactory(new PropertyValueFactory<>("content"));
        reportKpiColumn.setCellValueFactory(new PropertyValueFactory<>("kpi"));

        reportKpiColumn.setCellFactory(param -> new TableCell<Report, KPI>() {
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
        loadReportsFromDatabase();
    }

    /**
     * Loads the reports from the database and populates the table.
     */
    private void loadReportsFromDatabase() {
        reportList.clear();
        try {
            reportList.addAll(ReportDatabase.getAllReports());
            reportsTable.setItems(reportList);
        } catch (SQLException e) {
            Main.getMainLogger().error("Error loading reports from database", e);
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Error connecting to the database: ", e);
            showAlert(ERROR_REPORT, "Failed to connect to the database: " + e.getMessage());
        }
    }

    /**
     * Refreshes the reports by reloading them from the database.
     */
    @FXML
    public void refreshReports() {
        loadReportsFromDatabase();
    }

    /**
     * Deletes the selected report.
     */
    @FXML
    public void deleteReport() {
        try {
            Report selectedReport = reportsTable.getSelectionModel().getSelectedItem();
            if (selectedReport == null) {
                throw new InvalidReportException("No report selected for deletion.");
            }

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation Dialog");
            alert.setHeaderText("Delete Report");
            alert.setContentText("Are you sure you want to delete the selected report?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                deleteReportFromDatabase(selectedReport.getId());
            }
        } catch (InvalidReportException e) {
            Main.getMainLogger().error("Invalid report: ", e);
            showAlert(ERROR_REPORT, e.getMessage());
        }
    }

    /**
     * Deletes the report from the database.
     *
     * @param reportId the ID of the report to delete
     */
    private void deleteReportFromDatabase(int reportId) {
        try {
            new ReportDatabase().deleteReport(reportId);
            refreshReports();
            showAlert("Success", "Report deleted successfully.");
            Main.setLastChange("Deleted Report: " + reportId);
        } catch (SQLException e) {
            Main.getMainLogger().error("Error deleting report", e);
            showAlert(ERROR_REPORT, "Failed to delete report.");
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Error connecting to the database: ", e);
            showAlert(ERROR_REPORT, "Failed to connect to the database: " + e.getMessage());
        }
    }

    /**
     * Searches for reports based on the search text and updates the table.
     */
    @FXML
    private void searchReports() {
        String searchText = searchField.getText().toLowerCase();
        if (searchText.isEmpty()) {
            reportsTable.setItems(reportList);
        } else {
            ObservableList<Report> filteredList = reportList.stream()
                    .filter(report -> String.valueOf(report.getId()).toLowerCase().contains(searchText)
                            || report.getTitle().toLowerCase().contains(searchText)
                            || report.getCreator().name().toLowerCase().contains(searchText)
                            || report.getContent().toLowerCase().contains(searchText)
                            || String.valueOf(report.getKpi().getId()).contains(searchText))
                    .collect(Collectors.toCollection(FXCollections::observableArrayList));
            reportsTable.setItems(filteredList);
        }
    }

    /**
     * Sets the report ID and loads the corresponding report.
     *
     * @param reportId the ID of the report to load
     */
    public void setReportId(int reportId) {
        try {
            ReportDatabase reportDatabase = new ReportDatabase();
            Report report = reportDatabase.getReportById(reportId);
            if (report != null) {
                reportList.clear();
                reportList.add(report);
                reportsTable.setItems(reportList);
            } else {
                showAlert(ERROR_REPORT, "Report not found.");
            }
        } catch (SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Error loading report", e);
            showAlert(ERROR_REPORT, "Failed to load report: " + e.getMessage());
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