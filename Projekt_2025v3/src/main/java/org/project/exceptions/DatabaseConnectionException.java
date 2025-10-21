package org.project.exceptions;

import org.project.Main;

/**
 * Exception thrown when there is an error connecting to the database.
 */
public class DatabaseConnectionException extends CustomException {

    /**
     * Constructs a new DatabaseConnectionException with the specified detail message.
     *
     * @param message the detail message
     */
    public DatabaseConnectionException(String message) {
        super(message);
        Main.getMainLogger().error(message);
    }
}
