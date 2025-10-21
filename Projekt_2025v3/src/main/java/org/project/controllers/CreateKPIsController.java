package org.project.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.project.Main;
import org.project.database.Database;
import org.project.database.KPIsDatabase;
import org.project.entities.Category;
import org.project.entities.KPI;
import org.project.entities.TargetValue;
import org.project.exceptions.DatabaseConnectionException;
import org.project.exceptions.InvalidKPIException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Controller class for creating and managing KPIs.
 */
public class CreateKPIsController {

    @FXML
    private TextField idField;

    @FXML
    private TextField kpiNameField;

    @FXML
    private TextField kpiDescriptionField;

    @FXML
    private Spinner<Double> kpiTargetField;

    @FXML
    private Spinner<Double> kpiCurrentField;

    @FXML
    private ComboBox<Category> kpiCategoryField;

    @FXML
    private DatePicker kpiCreationDateField;

    private static final String ERROR_KPI = "Error";

    private ObservableList<KPI> kpiList = FXCollections.observableArrayList();
    private Database database;

    /**
     * Constructs a CreateKPIsController and initializes the Database.
     */
    public CreateKPIsController() {
        this.database = new Database();
    }

    /**
     * Initializes the controller and sets up the combo box and spinner values.
     */
    @FXML
    public void initialize() {
        kpiCategoryField.getItems().setAll(Category.values());
        kpiTargetField.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0.0, 100.0, 50.0, 0.5));
        kpiCurrentField.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0.0, 100.0, 50.0, 0.5));
    }

    /**
     * Adds a new KPI to the database.
     */
    @FXML
    public void addKPI() {
        try {
            int id = Integer.parseInt(idField.getText());
            String name = kpiNameField.getText();
            String description = kpiDescriptionField.getText();
            double targetValue = kpiTargetField.getValue();
            double currentValue = kpiCurrentField.getValue();
            Category category = kpiCategoryField.getValue();
            LocalDate creationDate = kpiCreationDateField.getValue();

            if (name.isEmpty() || description.isEmpty() || category == null || creationDate == null) {
                throw new InvalidKPIException("All fields must be filled out.");
            }
            if (targetValue < currentValue) {
                throw new InvalidKPIException("Target value must be greater than or equal to current value.");
            }

            TargetValue targetValueObj = new TargetValue(targetValue);

            KPI kpi = new KPI.Builder()
                    .setId(id)
                    .setName(name)
                    .setDescription(description)
                    .setTargetValue(targetValueObj)
                    .setCurrentValue(currentValue)
                    .setCategory(category)
                    .setCreationDate(creationDate)
                    .build();

            KPIsDatabase kpisDatabase = new KPIsDatabase();
            kpisDatabase.addKPIDatabase(kpi);
            kpiList.add(kpi);
            Main.setLastChange("Added new KPI: " + kpi.getName());
            clearFields();
            showAlert("Success", "KPI added successfully.");
        } catch (IllegalArgumentException | SQLException e) {
            Main.getMainLogger().error("Error adding KPI: ", e);
            showAlert(ERROR_KPI, "Failed to add KPI: " + e.getMessage());
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Error connecting to the database: ", e);
            showAlert(ERROR_KPI, "Failed to connect to the database: " + e.getMessage());
        }
    }

    /**
     * Updates an existing KPI in the database.
     */
    @FXML
    public void updateKPI() {
        try {
            int id = Integer.parseInt(idField.getText());
            String name = kpiNameField.getText();
            String description = kpiDescriptionField.getText();
            double targetValue = kpiTargetField.getValue();
            double currentValue = kpiCurrentField.getValue();
            Category category = kpiCategoryField.getValue();
            LocalDate creationDate = kpiCreationDateField.getValue();

            if (name.isEmpty() || description.isEmpty() || category == null || creationDate == null) {
                throw new InvalidKPIException("All fields must be filled out.");
            }
            if (targetValue < currentValue) {
                throw new InvalidKPIException("Target value must be greater than or equal to current value.");
            }

            TargetValue targetValueObj = new TargetValue(targetValue);

            KPI kpi = new KPI.Builder()
                    .setId(id)
                    .setName(name)
                    .setDescription(description)
                    .setTargetValue(targetValueObj)
                    .setCurrentValue(currentValue)
                    .setCategory(category)
                    .setCreationDate(creationDate)
                    .build();

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation Dialog");
            alert.setHeaderText("Update KPI");
            alert.setContentText("Are you sure you want to update the KPI?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                KPIsDatabase.updateKPIDatabase(kpi);
                Main.setLastChange("Updated KPI: " + kpi.getName());
                clearFields();
                showAlert("Success", "KPI updated successfully.");
            }
        } catch (IllegalArgumentException | SQLException e) {
            Main.getMainLogger().error("Error updating KPI: ", e);
            showAlert(ERROR_KPI, "Failed to update KPI: " + e.getMessage());
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Error connecting to the database: ", e);
            showAlert(ERROR_KPI, "Failed to connect to the database: " + e.getMessage());
        }
    }

    /**
     * Clears the input fields.
     */
    private void clearFields() {
        idField.clear();
        kpiNameField.clear();
        kpiDescriptionField.clear();
        kpiTargetField.getValueFactory().setValue(0.0);
        kpiCurrentField.getValueFactory().setValue(0.0);
        kpiCategoryField.setValue(null);
        kpiCreationDateField.setValue(null);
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