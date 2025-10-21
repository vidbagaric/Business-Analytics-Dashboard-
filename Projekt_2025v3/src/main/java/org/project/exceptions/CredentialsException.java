package org.project.exceptions;

import org.project.Main;

/**
 * Exception thrown when there is an error related to credentials.
 */
public class CredentialsException extends Exception{

    /**
     * Constructs a new CredentialsException with the specified detail message.
     *
     * @param message the detail message
     */
    public CredentialsException(String message) {
        super(message);
        Main.getMainLogger().error(message);
    }
}
