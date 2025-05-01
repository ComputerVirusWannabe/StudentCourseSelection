package edu.virginia.sde.reviews;


import java.sql.Timestamp;
import java.util.Objects;


public class Review {
    private int id;
    private String username;
    private int courseId;
    private int rating;
    private String comment;
    private Timestamp timestamp;


    // Constructor
    public Review(int id, String username, int courseId, int rating, String comment, Timestamp timestamp) {
        this.id = id;
        this.username = username;
        this.courseId = courseId;
        this.rating = rating;
        this.comment = comment;
        this.timestamp = timestamp;
    }


    public int getId() {
        return id;
    }


    public void setId(int id) {
        this.id = id;
    }


    public String getUsername() {
        return username;
    }


    public void setUsername(String username) {
        this.username = username;
    }


    public int getCourseId() {
        return courseId;
    }


    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }


    public int getRating() {
        return rating;
    }


    public void setRating(int rating) {
        this.rating = rating;
    }


    public String getComment() {
        return comment;
    }


    public void setComment(String comment) {
        this.comment = comment;
    }


    public Timestamp getTimestamp() {
        return timestamp;
    }


    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Review review = (Review) o;
        return id == review.id &&
                courseId == review.courseId &&
                rating == review.rating &&
                Objects.equals(username, review.username) &&
                Objects.equals(comment, review.comment) &&
                Objects.equals(timestamp, review.timestamp);
    }


    @Override
    public int hashCode() {
        return Objects.hash(id, username, courseId, rating, comment, timestamp);
    }


    @Override
    public String toString() {
        return "Review{" +
                "id=" + id +
                ", rating=" + rating +
                ", timestamp=" + timestamp +
                '}';
    }
}

