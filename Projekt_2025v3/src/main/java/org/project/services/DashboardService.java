package org.project.services;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.project.Main;
import org.project.database.Database;
import org.project.entities.*;
import org.project.exceptions.DatabaseConnectionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Service class for managing dashboard data.
 */
public class DashboardService {

    private Database database;

    /**
     * Constructs a new DashboardService.
     */
    public DashboardService() {
        this.database = new Database();
    }

    /**
     * Loads all KPIs from the database.
     *
     * @return an observable list of KPIs
     */
    public ObservableList<KPI> loadKPIs() {
        ObservableList<KPI> kpiList = FXCollections.observableArrayList();
        String sql = "SELECT id, name, current_value, target_value FROM KPIS";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                KPI kpi = new KPI.Builder()
                        .setId(rs.getInt("id"))
                        .setName(rs.getString("name"))
                        .setCurrentValue(rs.getDouble("current_value"))
                        .setTargetValue(new TargetValue(rs.getDouble("target_value")))
                        .build();
                kpiList.add(kpi);
            }
        } catch (SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Error loading KPIs: ", e);
        }
        return kpiList;
    }

    /**
     * Loads all reports from the database.
     *
     * @return an observable list of reports
     */
    public ObservableList<Report> loadReports() {
        ObservableList<Report> reportList = FXCollections.observableArrayList();
        String sql = "SELECT id, title FROM REPORTS";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Report report = new Report(rs.getInt("id"), rs.getString("title"));
                reportList.add(report);
            }
        } catch (SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Error loading reports: ", e);
        }
        return reportList;
    }

    /**
     * Loads all notifications from the database.
     *
     * @return an observable list of notifications
     */
    public ObservableList<Notification> loadNotifications() {
        ObservableList<Notification> notificationList = FXCollections.observableArrayList();
        String sql = "SELECT id, notification_type FROM NOTIFICATIONS";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Notification notification = new Notification(rs.getInt("id"), rs.getString("notification_type"));
                notificationList.add(notification);
            }
        } catch (SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Error loading notifications: ", e);
        }
        return notificationList;
    }
}