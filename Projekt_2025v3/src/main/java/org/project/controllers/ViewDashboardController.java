package org.project.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.project.Main;
import org.project.database.*;
import org.project.entities.Dashboard;
import org.project.entities.KPI;
import org.project.entities.Notification;
import org.project.entities.Report;
import org.project.exceptions.DatabaseConnectionException;
import org.project.threads.ThreadUpdateAndNotify;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Controller class for viewing and managing dashboards.
 */
public class ViewDashboardController {

    @FXML
    private Label dashboardIdLabel;

    @FXML
    private Label creatorLabel;

    @FXML
    private LineChart<String, Number> kpiChart;

    @FXML
    private Hyperlink reportLink;

    @FXML
    private Hyperlink notificationLink;

    private static final String ERROR_DASHBOARD = "Error";
    private DashboardDatabase dashboardDatabase;
    private Dashboard dashboard;

    /**
     * Initializes the controller with the specified dashboard ID.
     *
     * @param dashboardId the ID of the dashboard to initialize
     */
    public void initialize(int dashboardId) {
        try {
            KPIsDatabase kpisDatabase = new KPIsDatabase();
            ReportDatabase reportDatabase = new ReportDatabase();
            NotificationDatabase notificationDatabase = new NotificationDatabase();
            DashboardDatabase localDashboardDatabase = new DashboardDatabase(kpisDatabase, reportDatabase, notificationDatabase);
            this.dashboard = localDashboardDatabase.findById(dashboardId);
            populateDashboard();

            Thread threadUpdateAndNotify = new Thread(new ThreadUpdateAndNotify(this));
            threadUpdateAndNotify.setDaemon(true);
            threadUpdateAndNotify.start();

        } catch (SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Failed to load dashboard: ", e);
            showAlert(ERROR_DASHBOARD, "Failed to load dashboard: " + e.getMessage());
        }
    }

    /**
     * Populates the dashboard with data.
     */
    private void populateDashboard() {
        dashboardIdLabel.setText(String.valueOf(dashboard.getId()));
        creatorLabel.setText(dashboard.getCreator().name());

        KPI kpi = dashboard.getKpi();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(kpi.getName());
        series.getData().add(new XYChart.Data<>("Target Value", kpi.getTargetValue().getValue()));
        series.getData().add(new XYChart.Data<>("Current Value", kpi.getCurrentValue()));
        kpiChart.getData().add(series);

        Report report = dashboard.getReport();
        reportLink.setText(report.getTitle());
        reportLink.setOnAction(event -> openReport(report.getId()));

        Notification notification = dashboard.getNotification();
        notificationLink.setText(notification.getNotificationType().getName());
        notificationLink.setOnAction(event -> openNotification(notification.getId()));
    }

    /**
     * Refreshes the dashboard data.
     */
    @FXML
    public void refreshDashboard() {
        try {
            if (dashboardDatabase == null) {
                KPIsDatabase kpisDatabase = new KPIsDatabase();
                ReportDatabase reportDatabase = new ReportDatabase();
                NotificationDatabase notificationDatabase = new NotificationDatabase();
                dashboardDatabase = new DashboardDatabase(kpisDatabase, reportDatabase, notificationDatabase);
            }
            this.dashboard = dashboardDatabase.findById(dashboard.getId());
            kpiChart.getData().clear();
            populateDashboard();
        } catch (SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Failed to refresh dashboard: ", e);
            showAlert(ERROR_DASHBOARD, "Failed to refresh dashboard: " + e.getMessage());
        }
    }

    /**
     * Notifies teams about the dashboard.
     */
    public void notifyTeams() {
        Main.getMainLogger().info("Notifying teams about dashboard: {}", dashboard.getId());
    }

    /**
     * Checks if the dashboard data is up-to-date.
     *
     * @return true if the data is up-to-date, false otherwise
     */
    public boolean isDataUpToDate() {
        try {
            if (dashboardDatabase == null) {
                KPIsDatabase kpisDatabase = new KPIsDatabase();
                ReportDatabase reportDatabase = new ReportDatabase();
                NotificationDatabase notificationDatabase = new NotificationDatabase();
                dashboardDatabase = new DashboardDatabase(kpisDatabase, reportDatabase, notificationDatabase);
            }
            Dashboard latestDashboard = dashboardDatabase.findById(dashboard.getId());
            return dashboard.equals(latestDashboard);
        } catch (SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Failed to check if data is up to date: ", e);
            showAlert(ERROR_DASHBOARD, "Failed to check if data is up to date: " + e.getMessage());
            return false;
        }
    }

    /**
     * Triggers an update from a background thread.
     */
    public void triggerFromThread() {
        Platform.runLater(() -> {
            if (!isDataUpToDate()) {
                refreshDashboard();
                notifyTeams();
            }
        });
    }

    /**
     * Opens the report view for the specified report ID.
     *
     * @param reportId the ID of the report to open
     */
    private void openReport(int reportId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view_reports.fxml"));
            Parent root = loader.load();
            ViewReportsController controller = loader.getController();
            controller.setReportId(reportId);
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            Main.getMainLogger().error("Failed to open report view: ", e);
            showAlert(ERROR_DASHBOARD, "Failed to open report view: " + e.getMessage());
        }
    }

    /**
     * Opens the notification view for the specified notification ID.
     *
     * @param notificationId the ID of the notification to open
     */
    private void openNotification(int notificationId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view_notifications.fxml"));
            Parent root = loader.load();
            ViewNotificationsController controller = loader.getController();
            controller.setNotificationId(notificationId);
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            Main.getMainLogger().error("Failed to open notification view: ", e);
            showAlert(ERROR_DASHBOARD, "Failed to open notification view: " + e.getMessage());
        }
    }

    /**
     * Shows an alert with the specified title and message.
     *
     * @param title the title of the alert
     * @param message the message of the alert
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}