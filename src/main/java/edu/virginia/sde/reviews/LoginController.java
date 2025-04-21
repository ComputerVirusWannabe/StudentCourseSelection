package edu.virginia.sde.reviews;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.event.ActionEvent;  // Make sure to import ActionEvent

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    private final DatabaseManager db = DatabaseManager.getInstance();

    // Change MouseEvent to ActionEvent
    @FXML
    public void handleLogin(ActionEvent event) {
        String user = usernameField.getText().trim();
        String pass = passwordField.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Username and password are required.");
            return;
        }

        if (!db.userExists(user)) {
            errorLabel.setText("Username not found.");
            return;
        }

        if (db.validateUser(user, pass)) {
            errorLabel.setText("Login successful!");
            // Switch to Course Search Scene (see code below)
            try {
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/edu/virginia/sde/reviews/CourseSearch.fxml"));
                Parent root = fxmlLoader.load();
                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Course Search");
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
                errorLabel.setText("Error loading Course Search.");
            }

        } else {
            errorLabel.setText("Incorrect password.");
        }
    }

    // Change MouseEvent to ActionEvent
    @FXML
    public void handleCreateAccount(ActionEvent event) {
        String user = usernameField.getText().trim();
        String pass = passwordField.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Fill out all fields.");
        } else if (pass.length() < 8) {
            errorLabel.setText("Password must be at least 8 characters.");
        } else if (db.userExists(user)) {
            errorLabel.setText("Username already exists.");
        } else {
            db.createUser(user, pass);
            errorLabel.setText("Account created! Please log in.");
        }
    }

    // Change MouseEvent to ActionEvent
    @FXML
    public void handleExit(ActionEvent event) {
        // Ensure the stage is accessible via the event source, in case usernameField.getScene() is not set
        Stage stage = (Stage) usernameField.getScene().getWindow();
        if (stage != null) {
            stage.close();
        } else {
            // Handle the case where stage is not found (e.g., the window hasn't been created yet)
            System.exit(0); // Forcefully exit the application if the stage is not available
        }
    }
}
