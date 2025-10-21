package org.project.database;

import org.project.Main;
import org.project.entities.*;
import org.project.exceptions.DatabaseConnectionException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Database access class for managing notifications.
 */
public class NotificationDatabase {

    /**
     * Constructs a NotificationDatabase.
     */
    public NotificationDatabase() {
        //Prazan konstruktor
    }

    /**
     * Adds a new notification to the database.
     *
     * @param notification the notification to add
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public void addNotificationDatabase(Notification notification) throws SQLException, DatabaseConnectionException {
        String sql = "INSERT INTO NOTIFICATIONS (id, title, report_id, priority, notification_type, street_name, street_number) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, notification.getId());
            pstmt.setString(2, notification.getTitle());
            pstmt.setInt(3, notification.getReport().getId());
            pstmt.setString(4, notification.getPriority().getName());
            pstmt.setString(5, notification.getNotificationType().getName());
            pstmt.setString(6, (String) notification.getAddress().getStreetName());
            pstmt.setString(7, (String) notification.getAddress().getStreetNumber());
            pstmt.executeUpdate();
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Error adding notification: Failed to connect to the database", e);
        } catch (SQLException e) {
            Main.getMainLogger().error("Error adding notification", e);
        }
    }

    /**
     * Updates an existing notification in the database.
     *
     * @param notification the notification to update
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public static void updateNotification(Notification notification) throws SQLException, DatabaseConnectionException {
        String sql = "UPDATE NOTIFICATIONS SET id = ?, title = ?, report_id = ?, priority = ?, notification_type = ?, street_name = ?, street_number = ? WHERE id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, notification.getId());
            pstmt.setString(2, notification.getTitle());
            pstmt.setInt(3, notification.getReport().getId());
            pstmt.setString(4, notification.getPriority().getName());
            pstmt.setString(5, notification.getNotificationType().getName());
            pstmt.setString(6, (String) notification.getAddress().getStreetName());
            pstmt.setInt(7, (Integer) notification.getAddress().getStreetNumber());
            pstmt.setInt(8, notification.getId());
            pstmt.executeUpdate();
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Error updating notification: Failed to connect to the database", e);
        } catch (SQLException e) {
            Main.getMainLogger().error("Error updating notification", e);
        }
    }

    /**
     * Retrieves all notifications from the database.
     *
     * @return a list of all notifications
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public static List<Notification<String>> getAllNotifications() throws SQLException, DatabaseConnectionException {
        List<Notification<String>> notifications = new ArrayList<>();
        String sql = "SELECT n.*, r.id AS report_id, r.title AS report_title, r.creator AS report_creator, r.content AS report_content FROM Notifications n JOIN Reports r ON n.report_id = r.id";
        try (Connection connection = Database.connectToDatabase();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Report report = new Report(
                        rs.getInt("report_id"),
                        rs.getString("report_title"),
                        Creator.fromString(rs.getString("report_creator")),
                        rs.getString("report_content"),
                        null
                );

                Address<String, Integer> address = new Address<>(
                        rs.getString("street_name"),
                        rs.getInt("street_number")
                );

                notifications.add(new Notification<>(
                        rs.getInt("id"),
                        rs.getString("title"),
                        report,
                        Priority.fromString(rs.getString("priority")),
                        NotificationType.fromString(rs.getString("notification_type")),
                        address
                ));
            }
        }
        return notifications;
    }

    /**
     * Retrieves a notification by its ID.
     *
     * @param id the ID of the notification to retrieve
     * @return the notification, or null if not found
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public Notification<String> getNotificationById(int id) throws SQLException, DatabaseConnectionException {
        String sql = "SELECT n.id AS n_id, n.title AS n_title, n.report_id AS n_report_id, n.priority AS n_priority, " +
                "n.notification_type AS n_notification_type, n.street_name AS n_street_name, n.street_number AS n_street_number, " +
                "r.id AS r_id, r.title AS r_title, r.creator AS r_creator, r.content AS r_content " +
                "FROM Notifications n JOIN Reports r ON n.report_id = r.id WHERE n.id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Report report = new Report(
                        rs.getInt("r_id"),
                        rs.getString("r_title"),
                        Creator.fromString(rs.getString("r_creator")),
                        rs.getString("r_content"),
                        null
                );

                Address<String, Integer> address = new Address<>(
                        rs.getString("n_street_name"),
                        rs.getInt("n_street_number")
                );

                return new Notification<>(
                        rs.getInt("n_id"),
                        rs.getString("n_title"),
                        report,
                        Priority.fromString(rs.getString("n_priority")),
                        NotificationType.fromString(rs.getString("n_notification_type")),
                        address
                );
            }
        }
        return null;
    }

    /**
     * Deletes a notification from the database.
     *
     * @param id the ID of the notification to delete
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public void deleteNotification(int id) throws SQLException, DatabaseConnectionException {
        String sql = "DELETE FROM Notifications WHERE id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}