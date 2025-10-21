package org.project.database;

import org.project.Main;
import org.project.entities.*;
import org.project.exceptions.DatabaseConnectionException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Database access class for managing dashboards.
 */
public class DashboardDatabase {
    private final KPIsDatabase kpisDatabase;
    private final ReportDatabase reportDatabase;
    private final NotificationDatabase notificationDatabase;

    private static final String KPI_ID = "kpi_id";
    private static final String NOTIFICATION_ID = "notification_id";
    private static final String REPORT_ID = "report_id";
    private static final String CREATOR = "creator";

    /**
     * Constructs a DashboardDatabase with the specified dependencies.
     *
     * @param kpisDatabase the KPIs database
     * @param reportDatabase the report database
     * @param notificationDatabase the notification database
     */
    public DashboardDatabase(KPIsDatabase kpisDatabase, ReportDatabase reportDatabase, NotificationDatabase notificationDatabase) {
        this.kpisDatabase = kpisDatabase;
        this.reportDatabase = reportDatabase;
        this.notificationDatabase = notificationDatabase;
    }

    /**
     * Adds a new dashboard to the database.
     *
     * @param dashboard the dashboard to add
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public void addDashboardDatabase(Dashboard dashboard) throws SQLException, DatabaseConnectionException {
        String sql = "INSERT INTO Dashboard (id, creator, kpi_id, report_id, notification_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, dashboard.getId());
            pstmt.setString(2, dashboard.getCreator().name());
            pstmt.setInt(3, dashboard.getKpi().getId());
            pstmt.setInt(4, dashboard.getReport().getId());
            pstmt.setInt(5, dashboard.getNotification().getId());
            pstmt.executeUpdate();
        }
    }

    /**
     * Retrieves all dashboards from the database.
     *
     * @return a list of all dashboards
     */
    public List<Dashboard> getAllDashboards() {
        List<Dashboard> dashboards = new ArrayList<>();
        String sql = "SELECT id, creator, kpi_id, report_id, notification_id FROM Dashboard";
        try (Connection connection = Database.connectToDatabase();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                dashboards.add(new Dashboard(
                        rs.getInt("id"),
                        Creator.valueOf(rs.getString(CREATOR)),
                        kpisDatabase.getKpiById(rs.getInt(KPI_ID)),
                        reportDatabase.getReportById(rs.getInt(REPORT_ID)),
                        notificationDatabase.getNotificationById(rs.getInt(NOTIFICATION_ID))
                ));
            }
        } catch (SQLException e) {
            Main.getMainLogger().error("Error getting dashboards", e);
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Error connecting to the database", e);
        }
        return dashboards;
    }

    /**
     * Retrieves a dashboard from the result set.
     *
     * @param rs the result set
     * @return the dashboard
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    private Dashboard getDashboardFromResultSet(ResultSet rs) throws SQLException, DatabaseConnectionException {
        return new Dashboard(
                rs.getInt("id"),
                Creator.valueOf(rs.getString(CREATOR)),
                kpisDatabase.getKpiById(rs.getInt(KPI_ID)),
                reportDatabase.getReportById(rs.getInt(REPORT_ID)),
                notificationDatabase.getNotificationById(rs.getInt(NOTIFICATION_ID))
        );
    }

    /**
     * Finds a dashboard by its ID.
     *
     * @param id the ID of the dashboard
     * @return the dashboard, or null if not found
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public Dashboard findById(int id) throws SQLException, DatabaseConnectionException {
        String sql = "SELECT id, creator, kpi_id, report_id, notification_id FROM Dashboard WHERE id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return getDashboardFromResultSet(rs);
            }
        }
        return null;
    }

    /**
     * Deletes a dashboard from the database.
     *
     * @param id the ID of the dashboard to delete
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public void deleteDashboard(int id) throws SQLException, DatabaseConnectionException {
        String sql = "DELETE FROM Dashboard WHERE id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}