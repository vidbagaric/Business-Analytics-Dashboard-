package org.project.controllers;

import org.project.Main;
import org.project.entities.Creator;
import org.project.entities.Credentials;
import org.project.exceptions.CredentialsException;
import org.project.exceptions.IncorrectFileNameException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import org.mindrot.jbcrypt.BCrypt;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * Controller class for handling user login.
 */
public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private javafx.scene.control.PasswordField passwordField;

    private List<Credentials> credentials;
    private final List<String> passwords = new ArrayList<>();

    /**
     * Initializes the controller and loads the credentials.
     *
     * @throws IncorrectFileNameException if the file name is incorrect
     */
    public void initialize() throws IncorrectFileNameException {
        credentials = getCredentials();
    }

    /**
     * Handles the login process.
     *
     * @throws CredentialsException if the credentials are invalid
     */
    public void login() throws CredentialsException {
        boolean loggedIn = false;

        String username = usernameField.getText();
        String password = passwordField.getText();

        for (Credentials creds : credentials) {
            if (creds.username().equals(username) && passcheck(password)) {
                loggedIn = true;
                try {
                    Creator creator = Creator.valueOf(username.toUpperCase());
                    Main.setCurrentUser(creator);
                } catch (IllegalArgumentException e) {
                    Main.getMainLogger().error("Invalid username for Creator enum", e);
                    throw new CredentialsException("Invalid username for Creator enum");
                }
                break;
            }
        }

        if (loggedIn) {
            try {
                GridPane root = FXMLLoader.load(Objects.requireNonNull(Main.class.getResource("/welcome.fxml")));
                Main.setMainPage(root);
            } catch (IOException e) {
                Main.getMainLogger().error("Exception with finding file, ", e);
                e.printStackTrace();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Login failed");
            alert.setHeaderText("Wrong username or password");
            alert.setContentText("Username does not match with password!");
            alert.showAndWait();
            throw new CredentialsException("Wrong username or password");
        }
    }

    /**
     * Checks if the provided password matches any stored hashed passwords.
     *
     * @param pass the password to check
     * @return true if the password matches, false otherwise
     */
    private boolean passcheck(String pass) {
        for (String hashed : passwords) {
            if (BCrypt.checkpw(pass, hashed)) return true;
        }
        return false;
    }

    /**
     * Loads the credentials from the file.
     *
     * @return a list of credentials
     * @throws IncorrectFileNameException if the file name is incorrect
     */
    private List<Credentials> getCredentials() throws IncorrectFileNameException {
        List<Credentials> loadedCredentials = new ArrayList<>();
        String username;
        String password;

        File file = new File("dat/users");

        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine()) {
                username = reader.nextLine();
                password = reader.nextLine();
                hashPassword(password);
                loadedCredentials.add(new Credentials(username, password));
            }
        } catch (FileNotFoundException e) {
            Main.getMainLogger().error("FileNotFoundException ", e);
            if (!file.getName().equals("users")) throw new IncorrectFileNameException("Incorrect filename");
        }

        return loadedCredentials;
    }

    /**
     * Hashes the provided password and stores it in the list of hashed passwords.
     *
     * @param pass the password to hash
     */
    private void hashPassword(String pass) {
        String hash = BCrypt.hashpw(pass, BCrypt.gensalt());
        passwords.add(hash);
    }
}