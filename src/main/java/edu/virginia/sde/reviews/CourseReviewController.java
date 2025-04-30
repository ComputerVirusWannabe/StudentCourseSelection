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
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;


public class CourseReviewController implements Initializable {


    @FXML
    private Label courseHeaderLabel;


    @FXML
    private Label averageRatingLabel;


    @FXML
    private TableView<Review> reviewTableView;


    @FXML
    private TableColumn<Review, Integer> ratingColumn;


    @FXML
    private TableColumn<Review, Timestamp> timestampColumn;


    @FXML
    private TableColumn<Review, String> commentColumn;


    @FXML
    private TitledPane userReviewPane;


    @FXML
    private RadioButton rating1, rating2, rating3, rating4, rating5;


    @FXML
    private ToggleGroup ratingGroup;


    @FXML
    private TextArea commentArea;


    @FXML
    private Button submitButton, editButton, deleteButton;


    @FXML
    private Label statusLabel;


    private final DatabaseManager db = DatabaseManager.getInstance();
    private Course currentCourse;
    private String loggedInUser;
    private Review userReview;
    private boolean editMode = false;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));
        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));


        editButton.setVisible(false);
        deleteButton.setVisible(false);
    }


    public void setCourse(Course course) {
        this.currentCourse = course;
        courseHeaderLabel.setText(course.getDepartment() + " " + course.getCourseCode() + ": " + course.getCourseName());


        loadCourseReviews();


        updateAverageRating();
    }


    public void setLoggedInUser(String username) {
        this.loggedInUser = username;


        checkUserReview();
    }


    private void loadCourseReviews() {
        List<Review> reviews = db.getCourseReviews(currentCourse.getId());
        ObservableList<Review> observableReviews = FXCollections.observableArrayList(reviews);
        reviewTableView.setItems(observableReviews);
    }


    private void updateAverageRating() {
        Double avgRating = currentCourse.getAverageRating();
        if (avgRating != null) {
            DecimalFormat df = new DecimalFormat("0.00");
            averageRatingLabel.setText(df.format(avgRating));
        } else {
            averageRatingLabel.setText("No ratings yet");
        }
    }



    private void checkUserReview() {
        userReview = db.getUserReviewForCourse(loggedInUser, currentCourse.getId());


        if (userReview != null) {
            userReviewPane.setText("Your Review (submitted on " + userReview.getTimestamp() + ")");


            setRatingSelection(userReview.getRating());
            commentArea.setText(userReview.getComment());


            submitButton.setVisible(false);
            editButton.setVisible(true);
            deleteButton.setVisible(true);


            setInputFieldsEnabled(false);
        } else {
            userReviewPane.setText("Write Your Review");


            clearForm();


            submitButton.setVisible(true);
            editButton.setVisible(false);
            deleteButton.setVisible(false);


            setInputFieldsEnabled(true);
        }


        userReviewPane.setExpanded(userReview == null);
    }


    private void setRatingSelection(int rating) {
        switch (rating) {
            case 1: rating1.setSelected(true); break;
            case 2: rating2.setSelected(true); break;
            case 3: rating3.setSelected(true); break;
            case 4: rating4.setSelected(true); break;
            case 5: rating5.setSelected(true); break;
            default: ratingGroup.selectToggle(null);
        }
    }


    private int getSelectedRating() {
        Toggle selectedToggle = ratingGroup.getSelectedToggle();
        if (selectedToggle == rating1) return 1;
        if (selectedToggle == rating2) return 2;
        if (selectedToggle == rating3) return 3;
        if (selectedToggle == rating4) return 4;
        if (selectedToggle == rating5) return 5;
        return 0;
    }


    private void clearForm() {
        ratingGroup.selectToggle(null);
        commentArea.clear();
    }


    private void setInputFieldsEnabled(boolean enabled) {
        rating1.setDisable(!enabled);
        rating2.setDisable(!enabled);
        rating3.setDisable(!enabled);
        rating4.setDisable(!enabled);
        rating5.setDisable(!enabled);
        commentArea.setDisable(!enabled);
    }


    @FXML
    public void handleSubmitReview(ActionEvent event) {
        int rating = getSelectedRating();
        String comment = commentArea.getText().trim();


        if (rating == 0) {
            statusLabel.setText("Please select a rating (1-5)");
            return;
        }


        Timestamp timestamp = new Timestamp(System.currentTimeMillis());


        if (editMode && userReview != null) {
            boolean success = db.updateReview(userReview.getId(), rating, comment, timestamp);


            if (success) {
                statusLabel.setText("Review updated successfully");
                editMode = false;
                submitButton.setText("Submit Review");


                loadCourseReviews();
                updateAverageRating();
                checkUserReview();
            } else {
                statusLabel.setText("Failed to update review");
            }
        } else {
            boolean success = db.addReview(loggedInUser, currentCourse.getId(), rating, comment, timestamp);


            if (success) {
                statusLabel.setText("Review submitted successfully");


                loadCourseReviews();
                updateAverageRating();
                checkUserReview();
            } else {
                statusLabel.setText("Failed to submit review");
            }
        }
    }


    @FXML
    public void handleEditReview(ActionEvent event) {
        if (!editMode) {
            editMode = true;
            setInputFieldsEnabled(true);
            submitButton.setVisible(true);
            submitButton.setText("Save Changes");
            statusLabel.setText("Editing your review");
        } else {
            editMode = false;
            setInputFieldsEnabled(false);
            submitButton.setVisible(false);


            setRatingSelection(userReview.getRating());
            commentArea.setText(userReview.getComment());


            statusLabel.setText("Edit canceled");
        }
    }


    @FXML
    public void handleDeleteReview(ActionEvent event) {
        if (userReview == null) return;


        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Review");
        alert.setHeaderText("Are you sure you want to delete your review?");
        alert.setContentText("This action cannot be undone.");


        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = db.deleteReview(userReview.getId());


            if (success) {
                statusLabel.setText("Review deleted successfully");


                loadCourseReviews();
                updateAverageRating();
                checkUserReview();
            } else {
                statusLabel.setText("Failed to delete review");
            }
        }
    }


    @FXML
    public void handleBackToSearch(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/virginia/sde/reviews/courseSearch.fxml"));
            Parent root = loader.load();


            CourseSearchController controller = loader.getController();
            controller.setLoggedInUser(loggedInUser);


            Stage stage = (Stage) courseHeaderLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Course Search");
            stage.show();


        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error returning to course search.");
        }
    }


    public void showAddReviewPanel() {
        userReviewPane.setExpanded(true);
    }
}

