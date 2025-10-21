package org.project.exceptions;

import org.project.Main;

/**
 * Exception thrown for custom error scenarios.
 */
public class CustomException extends Exception {

    /**
     * Constructs a new CustomException with the specified detail message.
     *
     * @param message the detail message
     */
    public CustomException(String message) {
        super(message);
        Main.getMainLogger().error(message);
    }
}