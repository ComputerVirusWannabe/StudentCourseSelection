package edu.virginia.sde.reviews;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Course {
    private final StringProperty subject;
    private final StringProperty number;
    private final StringProperty title;
    private final StringProperty rating;

    public Course(String subject, String number, String title, String rating) {
        this.subject = new SimpleStringProperty(subject);
        this.number = new SimpleStringProperty(number);
        this.title = new SimpleStringProperty(title);
        this.rating = new SimpleStringProperty(rating);
    }

    public StringProperty subjectProperty() {
        return subject;
    }

    public StringProperty numberProperty() {
        return number;
    }

    public StringProperty titleProperty() {
        return title;
    }

    public StringProperty ratingProperty() {
        return rating;
    }

    public String getSubject() {
        return subject.get();
    }

    public String getNumber() {
        return number.get();
    }

    public String getTitle() {
        return title.get();
    }

    public String getRating() {
        return rating.get();
    }

    public boolean matchesSearch(String query) {
        return getSubject().toLowerCase().contains(query) ||
                getNumber().toLowerCase().contains(query) ||
                getTitle().toLowerCase().contains(query);
    }
}