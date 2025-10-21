package org.project.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.project.Main;
import org.project.database.KPIsDatabase;
import org.project.entities.Category;
import org.project.entities.KPI;
import org.project.exceptions.DatabaseConnectionException;
import org.project.exceptions.InvalidKPIException;


import java.sql.SQLException;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller class for viewing and managing KPIs.
 */
public class ViewKPIsController {

    @FXML
    private TableView<KPI> kpisTable;
    @FXML
    private TableColumn<KPI, String> kpiIdColumn;
    @FXML
    private TableColumn<KPI, String> kpiNameColumn;
    @FXML
    private TableColumn<KPI, String> kpiDescriptionColumn;
    @FXML
    private TableColumn<KPI, Category> kpiCategoryColumn;
    @FXML
    private TableColumn<KPI, String> kpiTargetColumn;
    @FXML
    private TableColumn<KPI, String> kpiCurrentColumn;
    @FXML
    private TableColumn<KPI, String> kpiCreationColumn;
    @FXML
    private TextField searchField;

    private ObservableList<KPI> kpiList = FXCollections.observableArrayList();

    /**
     * Initializes the controller and sets up the table columns.
     */
    @FXML
    private void initialize() {
        kpiIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        kpiNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        kpiDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        kpiCategoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        kpiTargetColumn.setCellValueFactory(new PropertyValueFactory<>("targetValue"));
        kpiCurrentColumn.setCellValueFactory(new PropertyValueFactory<>("currentValue"));
        kpiCreationColumn.setCellValueFactory(new PropertyValueFactory<>("creationDate"));

        loadKPIsFromDatabase();
    }

    /**
     * Loads the KPIs from the database and populates the table.
     */
    private void loadKPIsFromDatabase() {
        kpiList.clear();
        try {
            kpiList.addAll(KPIsDatabase.getAllKPIs());
            kpisTable.setItems(kpiList);
        } catch (SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Error loading KPIs from database", e);
        }
    }

    /**
     * Refreshes the KPIs by reloading them from the database.
     */
    @FXML
    public void refreshKPIs() {
        loadKPIsFromDatabase();
    }

    /**
     * Performs the deletion of the specified KPI.
     *
     * @param selectedKPI the KPI to delete
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    private void performKPIDeletion(KPI selectedKPI) throws SQLException, DatabaseConnectionException {
        new KPIsDatabase().deleteKPI(selectedKPI.getId());
        refreshKPIs();
        showAlert("Success", "KPI deleted successfully.");
        Main.setLastChange("Deleted KPI: " + selectedKPI);
    }

    /**
     * Confirms and deletes the specified KPI.
     *
     * @param selectedKPI the KPI to delete
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    private void confirmAndDeleteKPI(KPI selectedKPI) throws SQLException, DatabaseConnectionException {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation Dialog");
        alert.setHeaderText("Delete KPI");
        alert.setContentText("Are you sure you want to delete the selected KPI?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            performKPIDeletion(selectedKPI);
        }
    }

    /**
     * Handles the deletion of the selected KPI.
     *
     * @param selectedKPI the KPI to delete
     */
    private void handleKPIDeletion(KPI selectedKPI) {
        try {
            confirmAndDeleteKPI(selectedKPI);
        } catch (SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Error deleting KPI", e);
            showAlert("Error", "Failed to delete KPI.");
        }
    }

    /**
     * Deletes the selected KPI.
     */
    @FXML
    public void deleteKPI() {
        try {
            KPI selectedKPI = kpisTable.getSelectionModel().getSelectedItem();
            if (selectedKPI == null) {
                throw new InvalidKPIException("No KPI selected for deletion.");
            }
            handleKPIDeletion(selectedKPI);
        } catch (InvalidKPIException e) {
            Main.getMainLogger().error("Invalid KPI: ", e);
            showAlert("Error", e.getMessage());
        }
    }

    /**
     * Searches for KPIs based on the search text and updates the table.
     */
    @FXML
    public void searchKPIs() {
        String searchText = searchField.getText().toLowerCase();
        if (searchText.isEmpty()) {
            kpisTable.setItems(kpiList);
        } else {
            ObservableList<KPI> filteredList = kpiList.stream()
                    .filter(kpi -> String.valueOf(kpi.getId()).toLowerCase().contains(searchText)
                            || kpi.getName().toLowerCase().contains(searchText)
                            || kpi.getDescription().toLowerCase().contains(searchText)
                            || (kpi.getCategory() != null && kpi.getCategory().name().toLowerCase().contains(searchText))
                            || String.valueOf(kpi.getTargetValue()).contains(searchText)
                            || String.valueOf(kpi.getCurrentValue()).contains(searchText)
                            || (kpi.getCreationDate() != null && kpi.getCreationDate().toString().contains(searchText)))
                    .collect(Collectors.toCollection(FXCollections::observableArrayList));
            kpisTable.setItems(filteredList);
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