package edu.virginia.sde.reviews;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;


import java.util.regex.Pattern;


public class AddCourseController {


    @FXML
    private TextField departmentField;


    @FXML
    private TextField courseNumberField;


    @FXML
    private TextField courseNameField;


    @FXML
    private Label errorLabel;


    private final DatabaseManager db = DatabaseManager.getInstance();
    private CourseSearchController parentController;


    public void setParentController(CourseSearchController controller) {
        this.parentController = controller;
    }


    @FXML
    public void handleAddCourse(ActionEvent event) {
        String department = departmentField.getText().trim().toUpperCase();
        String courseNumber = courseNumberField.getText().trim();
        String courseName = courseNameField.getText().trim();


        if (!isValidDepartment(department)) {
            errorLabel.setText("Department must be 2-4 letters only.");
            return;
        }


        if (!isValidCourseNumber(courseNumber)) {
            errorLabel.setText("Course number must be exactly 4 digits.");
            return;
        }


        if (!isValidCourseName(courseName)) {
            errorLabel.setText("Course name must be 1-50 characters.");
            return;
        }


        if (db.courseExists(department, courseNumber, courseName)) {
            errorLabel.setText("This course already exists.");
            return;
        }


        boolean success = db.addCourse(department, courseNumber, courseName);


        if (success) {
            if (parentController != null) {
                parentController.refreshCourses();
            }


            Stage stage = (Stage) departmentField.getScene().getWindow();
            stage.close();
        } else {
            errorLabel.setText("Failed to add course. Please try again.");
        }
    }


    @FXML
    public void handleCancel(ActionEvent event) {
        Stage stage = (Stage) departmentField.getScene().getWindow();
        stage.close();
    }


    // Validation methods
    private boolean isValidDepartment(String department) {
        return department != null && Pattern.matches("^[A-Za-z]{2,4}$", department);
    }


    private boolean isValidCourseNumber(String courseNumber) {
        return courseNumber != null && Pattern.matches("^\\d{4}$", courseNumber);
    }


    private boolean isValidCourseName(String courseName) {
        return courseName != null && courseName.length() >= 1 && courseName.length() <= 50;
    }
}

