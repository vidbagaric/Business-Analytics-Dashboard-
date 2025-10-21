package org.project.entities;

/**
 * Enum representing different types of creators.
 */
public enum Creator {
    /**
     * Represents an admin creator.
     */
    ADMIN,

    /**
     * Represents a user creator.
     */
    USER,

    /**
     * Represents a manager creator.
     */
    MANAGER,

    /**
     * Represents a creator with role A.
     */
    A;

    /**
     * Converts a string to a Creator enum.
     *
     * @param role the role as a string
     * @return the corresponding Creator enum
     */
    public static Creator fromString(String role) {
        return Creator.valueOf(role.toUpperCase());
    }
}