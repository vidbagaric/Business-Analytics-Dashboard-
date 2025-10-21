package org.project.exceptions;

/**
 * Exception thrown when there is an error during the deserialization of changes.
 */
public class ChangesDeserializationException extends Exception {

    /**
     * Constructs a new ChangesDeserializationException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public ChangesDeserializationException(String message, Throwable cause) {
        super(message, cause);
    }
}