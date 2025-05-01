package edu.virginia.sde.reviews;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    private final DatabaseManager db = DatabaseManager.getInstance();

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
            try {
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/edu/virginia/sde/reviews/courseSearch.fxml"));
                Parent root = fxmlLoader.load();

                CourseSearchController controller = fxmlLoader.getController();
                controller.setLoggedInUser(user);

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

    @FXML
    public void handleExit(ActionEvent event) {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        if (stage != null) {
            stage.close();
        } else {
            System.exit(0);
        }
    }
}
