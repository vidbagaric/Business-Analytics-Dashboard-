package org.project.controllers;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import org.project.Main;
import org.project.entities.Change;
import org.project.entities.Creator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.project.exceptions.ChangesDeserializationException;
import org.project.threads.DeserializeThread;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller class for displaying changes in a table view.
 */
public class ChangesShowController {
    @FXML
    private TableView<Change> changesTable;
    @FXML
    private TableColumn<Change, String> reportColumn;
    @FXML
    private TableColumn<Change, String> timeColumn;
    @FXML
    private TableColumn<Change, String> changeColumn;
    private static final String UNKNOWN_CHANGES = "Unknown";
    private static final Object lock = new Object();

    /**
     * Initializes the controller and sets up the table columns.
     */
    public void initialize() {
        try {
            Thread deserializeThread = new Thread(new DeserializeThread(Main.getChange(), lock, this));
            deserializeThread.setDaemon(true);
            deserializeThread.start();

            List<Change> changes = Main.getChange().deserialize();

            reportColumn.setCellValueFactory(t -> {
                Creator creator = t.getValue().getCreator();
                return new SimpleStringProperty(creator != null ? creator.toString() : UNKNOWN_CHANGES);
            });
            timeColumn.setCellValueFactory(t -> {
                LocalDateTime time = t.getValue().getTime();
                return new SimpleStringProperty(time != null ? time.toString() : UNKNOWN_CHANGES);
            });
            changeColumn.setCellValueFactory(t -> {
                String change = t.getValue().getChange();
                return new SimpleStringProperty(change != null ? change : UNKNOWN_CHANGES);
            });

            changesTable.setItems(FXCollections.observableList(changes));
        } catch (ChangesDeserializationException e) {
            Main.getMainLogger().error("Failed to deserialize changes", e);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Deserialization Error");
            alert.setContentText("Failed to load changes from the file. Please try again later.");
            alert.showAndWait();
        }
    }

    /**
     * Triggers the initialization from a separate thread.
     */
    public void triggerFromThread() {
        Platform.runLater(this::initialize);
    }
}