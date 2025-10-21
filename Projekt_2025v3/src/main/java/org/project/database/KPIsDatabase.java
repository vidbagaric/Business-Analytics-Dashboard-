package org.project.database;

import org.project.Main;
import org.project.entities.Category;
import org.project.entities.KPI;
import org.project.entities.TargetValue;
import org.project.exceptions.DatabaseConnectionException;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Database access class for managing KPIs.
 */
public class KPIsDatabase {

    private static final String DESCRIPTION_COLUMN = "description";

    /**
     * Constructs a KPIsDatabase.
     */
    public KPIsDatabase() {
        // Prazan konstruktor
    }

    /**
     * Adds a new KPI to the database.
     *
     * @param kpi the KPI to add
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public void addKPIDatabase(KPI kpi) throws SQLException, DatabaseConnectionException {
        String sql = "INSERT INTO KPIS (ID, NAME, DESCRIPTION, CURRENT_VALUE, TARGET_VALUE, CATEGORY, CREATION_DATE) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, kpi.getId());
            pstmt.setString(2, kpi.getName());
            pstmt.setString(3, kpi.getDescription());
            pstmt.setDouble(4, kpi.getCurrentValue());
            pstmt.setDouble(5, kpi.getTargetValue().getValue());
            pstmt.setString(6, kpi.getCategory().name());
            pstmt.setDate(7, java.sql.Date.valueOf(kpi.getCreationDate()));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            Main.getMainLogger().error("Error adding KPI: {}", kpi.getId(), e);
            throw new SQLException(String.format("Error adding KPI with ID: %d", kpi.getId()));
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Database connection error while adding KPI: {}", kpi.getId(), e);
            throw new DatabaseConnectionException(String.format("Database connection error while adding KPI with ID: %d", kpi.getId()));
        }
    }

    /**
     * Updates an existing KPI in the database.
     *
     * @param kpi the KPI to update
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public static void updateKPIDatabase(KPI kpi) throws SQLException, DatabaseConnectionException {
        String sql = "UPDATE KPIS SET name = ?, description = ?, current_value = ?, target_value = ?, category = ?, creation_date = ? WHERE id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, kpi.getName());
            pstmt.setString(2, kpi.getDescription());
            pstmt.setDouble(3, kpi.getCurrentValue());
            pstmt.setDouble(4, kpi.getTargetValue().getValue());
            pstmt.setString(5, kpi.getCategory().name());
            pstmt.setDate(6, java.sql.Date.valueOf(kpi.getCreationDate()));
            pstmt.setInt(7, kpi.getId());
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating KPI failed, no rows affected.");
            }

            Main.getMainLogger().info("KPI updated successfully: {}", kpi.getId());

        } catch (SQLException e) {
            Main.getMainLogger().error("Error updating KPI: {}", kpi.getId(), e);
            throw new SQLException(String.format("Error updating KPI with ID: %d", kpi.getId()));
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Database connection error while updating KPI: {}", kpi.getId(), e);
            throw new DatabaseConnectionException(String.format("Database connection error while updating KPI with ID: %d", kpi.getId()));
        }
    }

    /**
     * Retrieves all KPIs from the database.
     *
     * @return a list of all KPIs
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public static List<KPI> getAllKPIs() throws SQLException, DatabaseConnectionException {
        List<KPI> kpis = new ArrayList<>();
        String sql = "SELECT id, name, " + DESCRIPTION_COLUMN + ", current_value, target_value, category, creation_date FROM KPIS";
        try (Connection connection = Database.connectToDatabase();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                kpis.add(new KPI.Builder()
                        .setId(rs.getInt("id"))
                        .setName(rs.getString("name"))
                        .setDescription(rs.getString(DESCRIPTION_COLUMN))
                        .setCurrentValue(rs.getDouble("current_value"))
                        .setTargetValue(new TargetValue(rs.getDouble("target_value")))
                        .setCategory(Category.valueOf(rs.getString("category").toUpperCase()))
                        .setCreationDate(rs.getObject("creation_date", LocalDate.class))
                        .build());
            }
        } catch (SQLException e) {
            Main.getMainLogger().error("Error getting all KPIs", e);
            throw new SQLException("Error getting all KPIs");
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Database connection error while getting all KPIs", e);
            throw new DatabaseConnectionException("Database connection error while getting all KPIs");
        }
        return kpis;
    }

    /**
     * Retrieves a KPI by its ID.
     *
     * @param kpiId the ID of the KPI to retrieve
     * @return the KPI, or null if not found
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public KPI getKpiById(int kpiId) throws SQLException, DatabaseConnectionException {
        String sql = "SELECT id, name, " + DESCRIPTION_COLUMN + ", current_value, target_value, category, creation_date FROM KPIS WHERE id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, kpiId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new KPI.Builder()
                        .setId(rs.getInt("id"))
                        .setName(rs.getString("name"))
                        .setDescription(rs.getString(DESCRIPTION_COLUMN))
                        .setCurrentValue(rs.getDouble("current_value"))
                        .setTargetValue(new TargetValue(rs.getDouble("target_value")))
                        .setCategory(Category.valueOf(rs.getString("category").toUpperCase()))
                        .setCreationDate(rs.getObject("creation_date", LocalDate.class))
                        .build();
            }
        } catch (SQLException e) {
            Main.getMainLogger().error("Error getting KPI by ID: {}", kpiId, e);
            throw new SQLException(String.format("Error getting KPI with ID: %d", kpiId));
        } catch (DatabaseConnectionException e) {
            Main.getMainLogger().error("Database connection error while getting KPI by ID: {}", kpiId, e);
            throw new DatabaseConnectionException(String.format("Database connection error while getting KPI with ID: %d", kpiId));
        }
        return null;
    }

    /**
     * Deletes a KPI from the database.
     *
     * @param id the ID of the KPI to delete
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public void deleteKPI(int id) throws SQLException, DatabaseConnectionException {
        String sql = "DELETE FROM KPIS WHERE id = ?";
        try (Connection connection = Database.connectToDatabase();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}