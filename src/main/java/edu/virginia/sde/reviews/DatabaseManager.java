package edu.virginia.sde.reviews;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:coursereviews.db";
    private static DatabaseManager instance;


    private DatabaseManager() {
        initializeDatabase();
    }


    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }




    private void initializeDatabase1() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            // Create users table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "username TEXT PRIMARY KEY, " +
                            "password TEXT NOT NULL)"
            );

            // Create courses table with uniqueness constraint
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS courses (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "department TEXT NOT NULL, " +
                            "course_number TEXT NOT NULL, " +
                            "course_name TEXT NOT NULL, " +
                            "UNIQUE(department, course_number, course_name))"
            );

            // Add courseID column if it doesn't exist
            stmt.execute("ALTER TABLE courses ADD COLUMN courseID INTEGER UNIQUE");

            // Populate courseID with unique values if the table already has data
            stmt.execute(
                    "UPDATE courses SET courseID = id WHERE courseID IS NULL"
            );

            // Create reviews table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS reviews (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "username TEXT NOT NULL, " +
                            "course_id INTEGER NOT NULL, " +
                            "rating INTEGER NOT NULL, " +
                            "comment TEXT, " +
                            "timestamp TIMESTAMP NOT NULL, " +
                            "FOREIGN KEY (username) REFERENCES users(username), " +
                            "FOREIGN KEY (course_id) REFERENCES courses(id), " +
                            "UNIQUE(username, course_id))"
            );

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }

    private void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            // Create users table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "username TEXT PRIMARY KEY, " +
                            "password TEXT NOT NULL)"
            );

            // Check if the 'courseID' column exists
            ResultSet rs = stmt.executeQuery("PRAGMA table_info(courses)");
            boolean courseIdExists = false;
            while (rs.next()) {
                if ("courseID".equalsIgnoreCase(rs.getString("name"))) {
                    courseIdExists = true;
                    break;
                }
            }

            if (!courseIdExists) {
                // Recreate the courses table with the courseID column
                stmt.execute(
                        "CREATE TABLE IF NOT EXISTS courses_new (" +
                                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                                "department TEXT NOT NULL, " +
                                "course_number TEXT NOT NULL, " +
                                "course_name TEXT NOT NULL, " +
                                "courseID INTEGER UNIQUE, " +
                                "UNIQUE(department, course_number, course_name))"
                );

                // Copy data from the old table to the new table
                stmt.execute(
                        "INSERT INTO courses_new (id, department, course_number, course_name, courseID) " +
                                "SELECT id, department, course_number, course_name, id FROM courses"
                );

                // Drop the old table
                stmt.execute("DROP TABLE courses");

                // Rename the new table to the original name
                stmt.execute("ALTER TABLE courses_new RENAME TO courses");
            }

            // Create reviews table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS reviews (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "username TEXT NOT NULL, " +
                            "course_id INTEGER NOT NULL, " +
                            "rating INTEGER NOT NULL, " +
                            "comment TEXT, " +
                            "timestamp TIMESTAMP NOT NULL, " +
                            "FOREIGN KEY (username) REFERENCES users(username), " +
                            "FOREIGN KEY (course_id) REFERENCES courses(id), " +
                            "UNIQUE(username, course_id))"
            );

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }


    public boolean userExists(String username) {
        String sql = "SELECT username FROM users WHERE username = ?";


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {


            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();


            return rs.next();


        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean validateUser(String username, String password) {
        String sql = "SELECT password FROM users WHERE username = ?";


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {


            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();


            if (rs.next()) {
                String storedPassword = rs.getString("password");
                return storedPassword.equals(password);
            }
            return false;


        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean createUser(String username, String password) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {


            pstmt.setString(1, username);
            pstmt.setString(2, password);


            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;


        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean courseExists(String department, String courseNumber, String courseName) {
        String sql = "SELECT id FROM courses WHERE department = ? AND course_number = ? AND course_name = ? COLLATE NOCASE";


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {


            pstmt.setString(1, department);
            pstmt.setString(2, courseNumber);
            pstmt.setString(3, courseName);
            ResultSet rs = pstmt.executeQuery();


            return rs.next();


        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean addCourse(String department, String courseNumber, String courseName) {
        String sql = "INSERT INTO courses (department, course_number, course_name) VALUES (?,? ,?)";


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (department == null || department.isEmpty() ||
                    courseNumber == null || courseNumber.isEmpty() ||
                    courseName == null || courseName.isEmpty()) {
                System.err.println("Error: One or more input values are null or empty.");
                return false;
            }

            pstmt.setString(1, department);
            pstmt.setString(2, courseNumber);
            pstmt.setString(3, courseName);


            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Rows inserted: " + rowsAffected); // Debug log

            return rowsAffected > 0;


        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public List<Course> getAllCourses() {
        String sql = "SELECT c.id, c.department, c.course_number, c.course_name, " +
                "ROUND(AVG(r.rating), 2) as avg_rating " +
                "FROM courses c " +
                "LEFT JOIN reviews r ON c.id = r.course_id " +
                "GROUP BY c.id";


        List<Course> courses = new ArrayList<>();


        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {


            while (rs.next()) {
                int id = rs.getInt("id");
                String department = rs.getString("department");
                String courseNumber = rs.getString("course_number");
                String courseName = rs.getString("course_name");
                Double avgRating = rs.getDouble("avg_rating");


                if (rs.wasNull()) {
                    avgRating = null;
                }


                courses.add(new Course(id, department, courseNumber, courseName, avgRating));
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return courses;
    }


    public List<String> getAllDepartments() {
        String sql = "SELECT DISTINCT department FROM courses ORDER BY department";
        List<String> departments = new ArrayList<>();


        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {


            while (rs.next()) {
                String department = rs.getString("department");
                departments.add(department);
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return departments;
    }


    public List<Review> getCourseReviews(int courseId) {
        String sql = "SELECT r.id, r.username, r.course_id, r.rating, r.comment, r.timestamp, " +
                "u.username AS user_name, c.course_name " +
                "FROM reviews r " +
                "JOIN users u ON r.username = u.username " +
                "JOIN courses c ON r.course_id = c.id " +
                "WHERE r.course_id = ? " +
                "ORDER BY r.timestamp DESC";


        List<Review> reviews = new ArrayList<>();


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {


            pstmt.setInt(1, courseId);
            ResultSet rs = pstmt.executeQuery();


            while (rs.next()) {
                int id = rs.getInt("id");
                String username = rs.getString("username");
                int rating = rs.getInt("rating");
                String comment = rs.getString("comment");
                Timestamp timestamp = rs.getTimestamp("timestamp");


                reviews.add(new Review(id, username, courseId, rating, comment, timestamp));
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return reviews;
    }




    public Course getCourseById(int courseId) {
        String sql = "SELECT c.id, c.department, c.course_number, c.course_name, " +
                "ROUND(AVG(r.rating), 2) as avg_rating " +
                "FROM courses c " +
                "LEFT JOIN reviews r ON c.id = r.course_id " +
                "WHERE c.id = ? " +
                "GROUP BY c.id";


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {


            pstmt.setInt(1, courseId);
            ResultSet rs = pstmt.executeQuery();


            if (rs.next()) {
                String department = rs.getString("department");
                String courseNumber = rs.getString("course_number");
                String courseName = rs.getString("course_name");
                Double avgRating =rs.getDouble("avg_rating");


                if (rs.wasNull()) {
                    avgRating = null;
                }


                return new Course(courseId, department, courseNumber, courseName, avgRating);
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return null;
    }


    public boolean addReview(String username, int courseId, int rating, String comment, Timestamp timestamp) {
        String sql = "INSERT INTO reviews (username, course_id, rating, comment, timestamp) " +
                "VALUES (?, ?, ?, ?, ?)";


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {


            pstmt.setString(1, username);
            pstmt.setInt(2, courseId);
            pstmt.setInt(3, rating);
            pstmt.setString(4, comment);
            pstmt.setTimestamp(5, timestamp);


            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;


        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public Review getUserReviewForCourse(String username, int courseId) {
        String sql = "SELECT * FROM reviews WHERE username = ? AND course_id = ?";


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {


            pstmt.setString(1, username);
            pstmt.setInt(2, courseId);


            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                int rating = rs.getInt("rating");
                String comment = rs.getString("comment");
                Timestamp timestamp = rs.getTimestamp("timestamp");


                return new Review(id, username, courseId, rating, comment, timestamp);
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return null;
    }


    public boolean updateReview(int reviewId, int rating, String comment, Timestamp timestamp) {
        String sql = "UPDATE reviews SET rating = ?, comment = ?, timestamp = ? WHERE id = ?";


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {


            pstmt.setInt(1, rating);
            pstmt.setString(2, comment);
            pstmt.setTimestamp(3, timestamp);
            pstmt.setInt(4, reviewId);


            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;


        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean deleteReview(int reviewId) {
        String sql = "DELETE FROM reviews WHERE id = ?";


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {


            pstmt.setInt(1, reviewId);


            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;


        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public List<Review> getUserReviews(String username) {
        String sql = "SELECT * FROM reviews WHERE username = ? ORDER BY timestamp DESC";
        List<Review> reviews = new ArrayList<>();


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {


            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();


            while (rs.next()) {
                int id = rs.getInt("id");
                int courseId = rs.getInt("course_id");
                int rating = rs.getInt("rating");
                String comment = rs.getString("comment");
                Timestamp timestamp = rs.getTimestamp("timestamp");


                reviews.add(new Review(id, username, courseId, rating, comment, timestamp));
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }


        return reviews;
    }

    public void printTableInfo() {
        String sql = "PRAGMA table_info(courses)";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:coursereviews.db");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("Table Info for 'courses':");
            while (rs.next()) {
                int cid = rs.getInt("cid");
                String name = rs.getString("name");
                String type = rs.getString("type");
                int notnull = rs.getInt("notnull");
                String dfltValue = rs.getString("dflt_value");
                int pk = rs.getInt("pk");

                System.out.printf("cid: %d, name: %s, type: %s, notnull: %d, dflt_value: %s, pk: %d%n",
                        cid, name, type, notnull, dfltValue, pk);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
