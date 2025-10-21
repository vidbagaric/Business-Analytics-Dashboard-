package org.project;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.project.threads.SerializeThread;
import org.project.database.Database;
import org.project.entities.Change;
import org.project.entities.Creator;
import org.project.exceptions.DatabaseConnectionException;
import org.project.threads.AutoSaveThread;
import org.project.threads.ClockThread;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Main class for the Business Analytics and Insights Dashboard application.
 * Initializes and starts the application.
 */
public class Main extends Application {

    private static Stage mainStage;
    private static Creator currentUser;
    private static final Change change = new Change();
    private static String lastChange = "No changes recorded.";
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    private static final Database database = new Database();
    private static final Object lock = new Object();

    /**
     * Main method to launch the application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                database.shutdown();
                getMainLogger().info("Database shut down successfully.");
            } catch (SQLException e) {
                getMainLogger().error("Failed to shut down the database.", e);
            } catch (DatabaseConnectionException e) {
                getMainLogger().error("Failed to connect to the database during shutdown.", e);
            }
        }));

        launch(args);
    }

    /**
     * Starts the JavaFX application.
     *
     * @param primaryStage the primary stage for this application
     * @throws Exception if an error occurs during startup
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        mainStage = primaryStage;
        mainStage.setTitle("Business Analytics and Insights Dashboard");
        change.initialize();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
        Parent root = loader.load();
        setMainPage(root);

        Timeline showClock = new Timeline(new KeyFrame(Duration.seconds(1), actionEvent -> Platform.runLater(new ClockThread())));
        showClock.setCycleCount(Animation.INDEFINITE);
        showClock.play();

        AutoSaveThread autoSaveThread = new AutoSaveThread(database,true);
        Thread autoSave = new Thread(autoSaveThread);
        autoSave.setDaemon(true);
        autoSave.start();

        Thread serializeThread = new Thread(new SerializeThread(change, lock, currentUser));
        serializeThread.setDaemon(true);
        serializeThread.start();

        initializeDatabase();

    }

    /**
     * Sets the main page of the application.
     *
     * @param root the root node of the scene graph
     */
    public static void setMainPage(Parent root) {
        Scene scene = new Scene(root, 800, 600);
        mainStage.setScene(scene);
        mainStage.show();
    }

    /**
     * Gets the database instance.
     *
     * @return the database instance
     */
    public static Database getDatabase() {
        return database;
    }

    /**
     * Gets the main stage of the application.
     *
     * @return the main stage
     */
    public static Stage getMainStage() {
        return mainStage;
    }

    /**
     * Gets the main logger of the application.
     *
     * @return the main logger
     */
    public static Logger getMainLogger() {
        return logger;
    }

    /**
     * Sets the current user of the application.
     *
     * @param user the current user
     */
    public static void setCurrentUser(Creator user) {
        currentUser = user;
    }

    /**
     * Gets the current user of the application.
     *
     * @return the current user
     */
    public static Creator getCurrentUser() {
        return currentUser;
    }

    /**
     * Initializes the database connection.
     */
    private void initializeDatabase() {
        try (Connection connection = Database.connectToDatabase();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT 1")) {

            if (resultSet.next()) {
                getMainLogger().info("Database connection established successfully.");
            }

        } catch (SQLException | DatabaseConnectionException e) {
            getMainLogger().error("Failed to connect to the database.", e);
        }
    }

    /**
     * Gets the change entity.
     *
     * @return the change entity
     */
    public static Change getChange() {
        return change;
    }

    /**
     * Sets the last change description.
     *
     * @param lastChange the last change description
     */
    public static void setLastChange(String lastChange) {
        Main.lastChange = lastChange;
    }

    /**
     * Gets the last change description.
     *
     * @return the last change description
     */
    public static String getLastChange() {
        return lastChange;
    }
}