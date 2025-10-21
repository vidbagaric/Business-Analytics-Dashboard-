package org.project.exceptions;

import org.project.Main;

/**
 * Exception thrown when an incorrect file name is encountered.
 */
public class IncorrectFileNameException extends Exception{

    /**
     * Constructs a new IncorrectFileNameException with the specified error message.
     *
     * @param error the error message
     */
    public IncorrectFileNameException(String error){
        super(error);
        Main.getMainLogger().error(error);
    }
}
