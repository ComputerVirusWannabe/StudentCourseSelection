package edu.virginia.sde.reviews;


import java.util.Objects;


public class Course {
    private int id;
    private String department;
    private String courseNumber;
    private String courseName;
    private Double averageRating;


    public Course(int id, String department, String courseNumber, String courseName, Double averageRating) {
        this.id = id;
        this.department = department;
        this.courseNumber = courseNumber;
        this.courseName = courseName;
        this.averageRating = averageRating;
    }


    public int getId() {
        return id;
    }


    public void setId(int id) {
        this.id = id;
    }


    public String getDepartment() {
        return department;
    }


    public void setDepartment(String department) {
        this.department = department;
    }


    public String getCourseNumber() {
        return courseNumber;
    }


    public void setCourseNumber(String courseNumber) {
        this.courseNumber = courseNumber;
    }


    public String getCourseName() {
        return courseName;
    }


    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }


    public Double getAverageRating() {
        return averageRating;
    }


    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }


    public String getCourseCode() {
        return department + " " + courseNumber;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Course course = (Course) o;
        return id == course.id &&
                Objects.equals(department, course.department) &&
                Objects.equals(courseNumber, course.courseNumber) &&
                Objects.equals(courseName, course.courseName);
    }


    @Override
    public int hashCode() {
        return Objects.hash(id, department, courseNumber, courseName);
    }


    @Override
    public String toString() {
        return department + " " + courseNumber + ": " + courseName;
    }
}

