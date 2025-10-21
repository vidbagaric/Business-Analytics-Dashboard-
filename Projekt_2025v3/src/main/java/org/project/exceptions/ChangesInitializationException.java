package org.project.exceptions;

/**
 * Exception thrown when there is an error during the initialization of changes.
 */
public class ChangesInitializationException extends Exception {

    /**
     * Constructs a new ChangesInitializationException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public ChangesInitializationException(String message, Throwable cause) {
        super(message, cause);
    }
}