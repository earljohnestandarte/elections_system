package model;

import java.sql.*;
import java.security.MessageDigest;

public class StudentDAO {
    private Connection connection;

    public StudentDAO(Connection connection) {
        this.connection = connection;
    }

    // ✅ Insert student data and return generated studentID
    public int insertStudent(String fName, String lName, int deptID, int progID, int yearLevel) throws SQLException {
        String sql = "INSERT INTO student (fName, lName, departmentID, programID, yearLevel) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        stmt.setString(1, fName);
        stmt.setString(2, lName);
        stmt.setInt(3, deptID);
        stmt.setInt(4, progID);
        stmt.setInt(5, yearLevel);
        stmt.executeUpdate();

        ResultSet rs = stmt.getGeneratedKeys();
        if (rs.next()) {
            return rs.getInt(1); // return the generated studentID
        } else {
            throw new SQLException("Failed to retrieve student ID.");
        }
    }

    // ✅ Insert account record for the student
    public void insertAccount(int studentID, String username, String email, String rawPassword) throws Exception {
        // Hash the password using MD5
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(rawPassword.getBytes());
        StringBuilder hashedPasswordBuilder = new StringBuilder();
        for (byte b : digest) {
            hashedPasswordBuilder.append(String.format("%02x", b & 0xff));
        }
        String hashedPassword = hashedPasswordBuilder.toString();

        // Insert into account table
        String sql = "INSERT INTO account (typeID, username, fUMail, studentID, password, status) VALUES (2, ?, ?, ?, ?, 'Pending')";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, username);
        stmt.setString(2, email);
        stmt.setInt(3, studentID);
        stmt.setString(4, hashedPassword);

        stmt.executeUpdate();
    }
    

    public Student getStudentById(int studentID) {
        Student student = null;
        String sql = "SELECT * FROM student WHERE studentID = ?";

        Connection conn = clsConnections.getInstance().getConnection();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                student = new Student();
                student.setStudentID(rs.getInt("studentID"));
                student.setFname(rs.getString("fName"));
                student.setLname(rs.getString("lName"));
                student.setDepartmentID(rs.getInt("departmentID"));
                student.setProgramID(rs.getInt("programID"));
                student.setYearLevel(rs.getInt("yearLevel"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return student;
    }
}
