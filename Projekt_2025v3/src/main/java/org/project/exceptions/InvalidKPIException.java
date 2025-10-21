package org.project.exceptions;

import org.project.Main;

/**
 * Exception thrown when an invalid KPI is encountered.
 */
public class InvalidKPIException extends RuntimeException{

    /**
     * Constructs a new InvalidKPIException with the specified detail message.
     *
     * @param message the detail message
     */
    public InvalidKPIException(String message) {
        super(message);
        Main.getMainLogger().error(message);
    }
}
