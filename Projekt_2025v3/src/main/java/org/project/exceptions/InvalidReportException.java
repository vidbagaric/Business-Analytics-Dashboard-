package org.project.exceptions;

import org.project.Main;

/**
 * Exception thrown when an invalid report is encountered.
 */
public class InvalidReportException extends RuntimeException {

    /**
     * Constructs a new InvalidReportException with the specified detail message.
     *
     * @param message the detail message
     */
    public InvalidReportException(String message) {
        super(message);
        Main.getMainLogger().error(message);
    }
}