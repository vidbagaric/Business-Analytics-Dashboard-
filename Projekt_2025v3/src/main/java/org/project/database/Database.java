package org.project.database;

import org.project.Main;
import org.project.exceptions.DatabaseConnectionException;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Database utility class for managing database connections and executing queries.
 */
public class Database {

    /**
     * Connects to the database using the properties specified in the configuration file.
     *
     * @return a Connection object to the database
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public static Connection connectToDatabase() throws DatabaseConnectionException {
        Properties conf = new Properties();
        try (FileInputStream fis = new FileInputStream("dat/Database.properties")) {
            conf.load(fis);
            return DriverManager.getConnection(
                    conf.getProperty("DBUrl"),
                    conf.getProperty("UserName"),
                    conf.getProperty("Password"));
        } catch (Exception e) {
            Main.getMainLogger().error("Failed to connect to the database", e);
            throw new DatabaseConnectionException("Failed to connect to the database: " + e.getMessage());
        }
    }


    /**
     * Shuts down the database.
     *
     * @throws SQLException if a database access error occurs
     * @throws DatabaseConnectionException if a database connection error occurs
     */
    public void shutdown() throws SQLException, DatabaseConnectionException {
        try (Connection connection = connectToDatabase();
             Statement statement = connection.createStatement()) {
            statement.execute("SHUTDOWN");
        }
    }
}