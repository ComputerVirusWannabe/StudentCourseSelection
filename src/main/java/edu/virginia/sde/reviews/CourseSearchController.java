package edu.virginia.sde.reviews;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;


import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;


public class CourseSearchController implements Initializable {


    @FXML
    private TextField searchField;


    @FXML
    private ComboBox<String> filterComboBox;


    @FXML
    private TableView<Course> courseTableView;


    @FXML
    private TableColumn<Course, String> courseCodeColumn;


    @FXML
    private TableColumn<Course, String> courseNameColumn;


    @FXML
    private TableColumn<Course, String> departmentColumn;


    @FXML
    private TableColumn<Course, Double> ratingColumn;


    @FXML
    private Label statusLabel;


    private final DatabaseManager db = DatabaseManager.getInstance();
    private ObservableList<Course> allCourses;
    private ObservableList<Course> filteredCourses;
    private String loggedInUser;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        courseCodeColumn.setCellValueFactory(new PropertyValueFactory<>("courseCode"));
        courseNameColumn.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        departmentColumn.setCellValueFactory(new PropertyValueFactory<>("department"));
        ratingColumn.setCellValueFactory(new PropertyValueFactory<>("averageRating"));


        loadCourses();
        loadDepartments();
    }


    public void setLoggedInUser(String username) {
        this.loggedInUser = username;
        statusLabel.setText("Logged in as: " + username);
    }


    private void loadCourses() {
        List<Course> courses = db.getAllCourses();
        allCourses = FXCollections.observableArrayList(courses);
        filteredCourses = FXCollections.observableArrayList(courses);
        courseTableView.setItems(allCourses);
    }


    private void loadDepartments() {
        List<String> departments = db.getAllDepartments();
        filterComboBox.getItems().clear();
        filterComboBox.getItems().addAll(departments);
    }


    @FXML
    public void handleSearch(ActionEvent event) {
        String searchText = searchField.getText().toLowerCase().trim();


        if (searchText.isEmpty()) {
            courseTableView.setItems(allCourses);
            return;
        }


        filteredCourses = allCourses.stream()
                .filter(course ->
                        course.getDepartment().toLowerCase().contains(searchText) ||
                                course.getCourseCode().toLowerCase().contains(searchText) ||
                                course.getCourseName().toLowerCase().contains(searchText))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));


        courseTableView.setItems(filteredCourses);


        if (filteredCourses.isEmpty()) {
            statusLabel.setText("No courses found matching: " + searchText);
        } else {
            statusLabel.setText("Found " + filteredCourses.size() + " course(s) matching: " + searchText);
        }
    }


    @FXML
    public void handleFilter(ActionEvent event) {
        String selectedDepartment = filterComboBox.getValue();


        if (selectedDepartment == null || selectedDepartment.isEmpty()) {
            statusLabel.setText("Please select a mnemonic to filter");
            return;
        }


        filteredCourses = allCourses.stream()
                .filter(course -> course.getDepartment().equals(selectedDepartment))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));


        courseTableView.setItems(filteredCourses);
        statusLabel.setText("Filtered by mnemonic: " + selectedDepartment);
    }


    @FXML
    public void handleClearFilter(ActionEvent event) {
        filterComboBox.setValue(null);
        searchField.clear();
        courseTableView.setItems(allCourses);
        statusLabel.setText("Filters cleared");

        // Ensure the button keeps its label
        Button clearButton = (Button) event.getSource();
        if (clearButton.getText() == null || clearButton.getText().isEmpty()) {
            clearButton.setText("Clear Filter"); // Set back to default text if it's empty
        }
    }


    @FXML
    public void handleViewCourse(ActionEvent event) {
        Course selectedCourse = courseTableView.getSelectionModel().getSelectedItem();


        if (selectedCourse == null) {
            statusLabel.setText("Please select a course to view");
            return;
        }


        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/virginia/sde/reviews/courseReviews.fxml"));
            Parent root = loader.load();


            CourseReviewController controller = loader.getController();
            controller.setCourse(selectedCourse);
            controller.setLoggedInUser(loggedInUser);


            Stage stage = (Stage) courseTableView.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Course Review - " + selectedCourse.getCourseCode() + " " + selectedCourse.getCourseName());
            stage.show();


        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error loading course review screen.");
        }
    }


    @FXML
    public void handleWriteReview(ActionEvent event) {
        Course selectedCourse = courseTableView.getSelectionModel().getSelectedItem();


        if (selectedCourse == null) {
            statusLabel.setText("Please select a course to review");
            return;
        }

        Review existingReview = db.getUserReviewForCourse(loggedInUser, selectedCourse.getId());
        if (existingReview != null) {
            statusLabel.setText("You have already reviewed this course. You can edit your review from the course view.");
            return;
        }


        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/virginia/sde/reviews/courseReviews.fxml"));
            Parent root = loader.load();


            CourseReviewController controller = loader.getController();
            controller.setCourse(selectedCourse);
            controller.setLoggedInUser(loggedInUser);
            controller.showAddReviewPanel();


            Stage stage = (Stage) courseTableView.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Write Review - " + selectedCourse.getCourseCode() + " " + selectedCourse.getCourseName());
            stage.show();


        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error loading review form.");
        }
    }


    @FXML
    public void handleBackToLogin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/virginia/sde/reviews/login.fxml"));
            Parent root = loader.load();


            Stage stage = (Stage) courseTableView.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Login to Course Review App");
            stage.show();


        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error returning to login screen.");
        }
    }


    @FXML
    public void handleMyReviews(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/virginia/sde/reviews/myReviews.fxml"));
            Parent root = loader.load();


            MyReviewsController controller = loader.getController();
            controller.setLoggedInUser(loggedInUser);
            controller.loadUserReviews();


            Stage stage = (Stage) courseTableView.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("My Reviews");
            stage.show();


        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error loading my reviews screen.");
        }
    }

    @FXML
    public void handleAddCourse(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/virginia/sde/reviews/addCourses.fxml"));
            Parent root = loader.load();


            AddCourseController controller = loader.getController();
            controller.setParentController(this);


            Stage addCourseStage = new Stage();
            addCourseStage.setScene(new Scene(root));
            addCourseStage.setTitle("Add New Course");
            addCourseStage.showAndWait();


            loadCourses();


        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error opening add course form.");
        }
    }

    public void refreshCourses() {
        loadCourses();
    }

}

