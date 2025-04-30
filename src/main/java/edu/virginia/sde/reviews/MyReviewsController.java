package edu.virginia.sde.reviews;


import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;


import java.io.IOException;
import java.net.URL;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;


public class MyReviewsController implements Initializable {


    @FXML
    private TableView<UserReviewDisplay> myReviewsTableView;


    @FXML
    private TableColumn<UserReviewDisplay, String> courseCodeColumn;


    @FXML
    private TableColumn<UserReviewDisplay, String> courseNameColumn;


    @FXML
    private TableColumn<UserReviewDisplay, Integer> ratingColumn;


    @FXML
    private TableColumn<UserReviewDisplay, String> timestampColumn;


    @FXML
    private Label statusLabel;


    private final DatabaseManager db = DatabaseManager.getInstance();
    private String loggedInUser;

    public static class UserReviewDisplay {
        private final int reviewId;
        private final int courseId;
        private final SimpleStringProperty courseCode;
        private final SimpleStringProperty courseName;
        private final SimpleIntegerProperty rating;
        private final SimpleStringProperty timestamp;


        public UserReviewDisplay(int reviewId, int courseId, String courseCode, String courseName,
                                 int rating, Timestamp timestamp) {
            this.reviewId = reviewId;
            this.courseId = courseId;
            this.courseCode = new SimpleStringProperty(courseCode);
            this.courseName = new SimpleStringProperty(courseName);
            this.rating = new SimpleIntegerProperty(rating);
            this.timestamp = new SimpleStringProperty(timestamp.toString());
        }


        public int getReviewId() { return reviewId; }
        public int getCourseId() { return courseId; }
        public String getCourseCode() { return courseCode.get(); }
        public String getCourseName() { return courseName.get(); }
        public int getRating() { return rating.get(); }
        public String getTimestamp() { return timestamp.get(); }
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        courseCodeColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCourseCode()));
        courseNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCourseName()));
        ratingColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getRating()).asObject());
        timestampColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTimestamp()));
    }


    public void setLoggedInUser(String username) {
        this.loggedInUser = username;
    }


    public void loadUserReviews() {
        List<Review> reviews = db.getUserReviews(loggedInUser);
        List<UserReviewDisplay> displayList = new ArrayList<>();


        for (Review review : reviews) {
            Course course = db.getCourseById(review.getCourseId());
            if (course != null) {
                String courseCode = course.getDepartment() + " " + course.getCourseNumber();
                displayList.add(new UserReviewDisplay(
                        review.getId(),
                        course.getId(),
                        courseCode,
                        course.getCourseName(),
                        review.getRating(),
                        review.getTimestamp()
                ));
            }


            ObservableList<UserReviewDisplay> observableReviews = FXCollections.observableArrayList(displayList);
            myReviewsTableView.setItems(observableReviews);


            if (displayList.isEmpty()) {
                statusLabel.setText("You haven't written any reviews yet.");
            } else {
                statusLabel.setText("You have written " + displayList.size() + " review(s).");
            }
        }




        ObservableList<UserReviewDisplay> observableReviews = FXCollections.observableArrayList(displayList);
        myReviewsTableView.setItems(observableReviews);


        if (displayList.isEmpty()) {
            statusLabel.setText("You haven't written any reviews yet.");
        } else {
            statusLabel.setText("You have written " + displayList.size() + " review(s).");
        }
    }

    @FXML
    public void handleViewCourse(ActionEvent event) {
        UserReviewDisplay selectedReview = myReviewsTableView.getSelectionModel().getSelectedItem();


        if (selectedReview == null) {
            statusLabel.setText("Please select a review to view the course.");
            return;
        }


        try {
            Course course = db.getCourseById(selectedReview.getCourseId());


            if (course == null) {
                statusLabel.setText("Error: Course not found.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/virginia/sde/reviews/courseReviews.fxml"));
            Parent root = loader.load();


            CourseReviewController controller = loader.getController();
            controller.setCourse(course);
            controller.setLoggedInUser(loggedInUser);



            Stage stage = (Stage) myReviewsTableView.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Course Review - " + course.getCourseCode() + " " + course.getCourseName());
            stage.show();


        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error loading course review screen.");
        }
    }


    @FXML
    public void handleBackToSearch(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/virginia/sde/reviews/courseSearch.fxml"));
            Parent root = loader.load();


            CourseSearchController controller = loader.getController();
            controller.setLoggedInUser(loggedInUser);


            Stage stage = (Stage) myReviewsTableView.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Course Search");
            stage.show();


        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error returning to course search.");
        }
    }
}

