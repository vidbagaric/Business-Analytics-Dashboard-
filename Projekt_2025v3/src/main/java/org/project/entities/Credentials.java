package org.project.entities;

/**
 * Represents user credentials with a username and password.
 *
 * @param username the username of the user
 * @param password the password of the user
 */
public record Credentials(String username, String password) {
}