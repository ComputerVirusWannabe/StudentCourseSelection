package edu.virginia.sde.reviews;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

public class CourseSearchController {

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Course> courseTable;

    @FXML
    private TableColumn<Course, String> subjectColumn;

    @FXML
    private TableColumn<Course, String> numberColumn;

    @FXML
    private TableColumn<Course, String> titleColumn;

    @FXML
    private TableColumn<Course, String> ratingColumn;

    private final DatabaseManager db = DatabaseManager.getInstance();
    private ObservableList<Course> courses = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Bind table columns to Course properties
        subjectColumn.setCellValueFactory(data -> data.getValue().subjectProperty());
        numberColumn.setCellValueFactory(data -> data.getValue().numberProperty());
        titleColumn.setCellValueFactory(data -> data.getValue().titleProperty());
        ratingColumn.setCellValueFactory(data -> data.getValue().ratingProperty());

        // Load courses from the database
        loadCourses();
    }

    private void loadCourses() {
        courses = FXCollections.observableArrayList(db.getAllCourses());
        courseTable.setItems(courses);
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            courseTable.setItems(courses);
        } else {
            ObservableList<Course> filteredCourses = FXCollections.observableArrayList();
            for (Course course : courses) {
                if (course.matchesSearch(query)) {
                    filteredCourses.add(course);
                }
            }
            courseTable.setItems(filteredCourses);
        }
    }

    @FXML
    private void handleMyReviews() {
        // Navigate to My Reviews screen
    }

    @FXML
    private void handleLogout() {
        // Log out and return to the login screen
    }

    @FXML
    private void handleCourseSelection(MouseEvent event) {
        if (event.getClickCount() == 2) { // Double-click to select a course
            Course selectedCourse = courseTable.getSelectionModel().getSelectedItem();
            if (selectedCourse != null) {
                // Navigate to the Course Review Screen for the selected course
            }
        }
    }
}