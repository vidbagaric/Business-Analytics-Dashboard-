package org.project.database;

import org.project.Main;
import org.project.entities.*;
import org.project.exceptions.DatabaseConnectionException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Database access class for managing reports.
 */
public class ReportDatabase {

    /**
     * Constructs a ReportDatabase.
     */
    public ReportDatabase() {
        //Prazan konstruktor
    }

    /**
     * Adds a new report to the database.
     *
     * @param report the report to add
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public void addReportDatabase(Report report) throws SQLException, DatabaseConnectionException {
        String sql = "INSERT INTO REPORTS (ID, TITLE, CREATOR, CONTENT, KPI_ID) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, report.getId());
            pstmt.setString(2, report.getTitle());
            pstmt.setString(3, report.getCreator().name());
            pstmt.setString(4, report.getContent());
            pstmt.setInt(5, report.getKpi().getId());
            pstmt.executeUpdate();
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Error getting spaces: Failed to connect to the database", e);
        } catch (SQLException e) {
            Main.getMainLogger().error("Error getting spaces", e);
        }
    }

    /**
     * Retrieves all reports from the database.
     *
     * @return a list of all reports
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public static List<Report> getAllReports() throws SQLException, DatabaseConnectionException {
        List<Report> reports = new ArrayList<>();
        String sql = "SELECT r.*, k.* FROM Reports r JOIN KPIs k ON r.KPI_ID = k.ID";
        try (Connection connection = Database.connectToDatabase();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                KPI kpi = new KPI.Builder()
                        .setId(rs.getInt("ID"))
                        .setName(rs.getString("NAME"))
                        .setCreationDate(rs.getDate("CREATION_DATE").toLocalDate())
                        .setDescription(rs.getString("DESCRIPTION"))
                        .setTargetValue(new TargetValue(rs.getDouble("TARGET_VALUE")))
                        .setCurrentValue(rs.getDouble("CURRENT_VALUE"))
                        .setCategory(Category.valueOf(rs.getString("CATEGORY").toUpperCase()))
                        .build();

                reports.add(new Report(
                        rs.getInt("ID"),
                        rs.getString("TITLE"),
                        Creator.fromString(rs.getString("CREATOR")),
                        rs.getString("CONTENT"),
                        kpi
                ));
            }
        }
        return reports;
    }

    /**
     * Updates an existing report in the database.
     *
     * @param report the report to update
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public static void updateReport(Report report) throws SQLException, DatabaseConnectionException {
        String checkKpiSql = "SELECT COUNT(*) FROM KPIS WHERE ID = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement checkStmt = connection.prepareStatement(checkKpiSql)) {
            checkStmt.setInt(1, report.getKpi().getId());
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                throw new SQLException("KPI_ID " + report.getKpi().getId() + " does not exist in KPIS table.");
            }
        } catch (SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Error checking KPI existence", e);
            throw e;
        }

        String sql = "UPDATE Reports SET title = ?, creator = ?, content = ?, KPI_ID = ? WHERE id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, report.getTitle());
            pstmt.setString(2, report.getCreator().name());
            pstmt.setString(3, report.getContent());
            pstmt.setInt(4, report.getKpi().getId());
            pstmt.setInt(5, report.getId());
            pstmt.executeUpdate();
        } catch (SQLException | DatabaseConnectionException e) {
            Main.getMainLogger().error("Error updating report", e);
            throw e;
        }
    }

    /**
     * Retrieves a report by its ID.
     *
     * @param id the ID of the report to retrieve
     * @return the report, or null if not found
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public Report getReportById(int id) throws SQLException, DatabaseConnectionException {
        String sql = "SELECT r.id AS r_id, r.title AS r_title, r.creator AS r_creator, r.content AS r_content, " +
                "k.id AS k_id, k.name AS k_name, k.creation_date AS k_creationDate, " +
                "k.description AS k_description, k.target_value AS k_targetValue, " +
                "k.current_value AS k_currentValue, k.category AS k_category " +
                "FROM Reports r JOIN KPIS k ON r.KPI_ID = k.id WHERE r.id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                KPI kpi = new KPI.Builder()
                        .setId(rs.getInt("k_id"))
                        .setName(rs.getString("k_name"))
                        .setCreationDate(rs.getDate("k_creationDate").toLocalDate())
                        .setDescription(rs.getString("k_description"))
                        .setTargetValue(new TargetValue(rs.getDouble("k_targetValue")))
                        .setCurrentValue(rs.getDouble("k_currentValue"))
                        .setCategory(Category.valueOf(rs.getString("k_category").toUpperCase()))
                        .build();

                return new Report(
                        rs.getInt("r_id"),
                        rs.getString("r_title"),
                        Creator.fromString(rs.getString("r_creator")),
                        rs.getString("r_content"),
                        kpi
                );
            }
        }
        return null;
    }

    /**
     * Deletes a report from the database.
     *
     * @param id the ID of the report to delete
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public void deleteReport(int id) throws SQLException,DatabaseConnectionException {
        String sql = "DELETE FROM Reports WHERE id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}