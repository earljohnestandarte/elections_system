package controller;

import java.sql.*;
import java.security.MessageDigest;

public class AccountController {
    private Connection connection;

    public AccountController(Connection connection) {
        this.connection = connection;
    }

    public void handleAccountCreation(
            String firstName, String lastName,
            int departmentID, int programID, int yearLevel,
            String username, String email, String password
    ) {
        try {
            // Start transaction
            connection.setAutoCommit(false);

            // Insert student info
            String studentQuery = "INSERT INTO student (fName, lName, departmentID, programID, yearLevel) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement studentStmt = connection.prepareStatement(studentQuery, Statement.RETURN_GENERATED_KEYS);
            studentStmt.setString(1, firstName);
            studentStmt.setString(2, lastName);
            studentStmt.setInt(3, departmentID);
            studentStmt.setInt(4, programID);
            studentStmt.setInt(5, yearLevel);
            studentStmt.executeUpdate();

            // Get studentID
            ResultSet rs = studentStmt.getGeneratedKeys();
            int studentID = -1;
            if (rs.next()) {
                studentID = rs.getInt(1);
            } else {
                connection.rollback();
                throw new SQLException("Failed to retrieve studentID.");
            }

            // Prepare password hash (inline MD5)
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(password.getBytes());
            StringBuilder hashedPassword = new StringBuilder();
            for (byte b : digest) {
                hashedPassword.append(String.format("%02x", b & 0xff));
            }

            // Insert account info
            String accountQuery = "INSERT INTO account (typeID, username, fUMail, studentID, password, status) VALUES (?, ?, ?, ?, ?, 'Pending')";
            PreparedStatement accountStmt = connection.prepareStatement(accountQuery);
            accountStmt.setInt(1, 2); // typeID = 2
            accountStmt.setString(2, username);
            accountStmt.setString(3, email);
            accountStmt.setInt(4, studentID);
            accountStmt.setString(5, hashedPassword.toString());
            accountStmt.executeUpdate();

            connection.commit();
            connection.setAutoCommit(true);

        } catch (Exception e) {
            try {
                connection.rollback();
            } catch (SQLException se) {
                se.printStackTrace();
            }
            throw new RuntimeException("Account creation failed", e);
        }
    }
}
