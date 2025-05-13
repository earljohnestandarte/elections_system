package model;

import java.security.MessageDigest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import util.PasswordUtil;

public class AccountDAO {
    private Connection connection;

    public AccountDAO() {
        clsConnections connObj = new clsConnections();
        this.connection = connObj.setConnection("root", "");
    }

    public List<Account> getAllAccounts() {
        List<Account> accounts = new ArrayList<>();
        String query = "SELECT * FROM account";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                Account account = new Account();
                account.setAccountID(resultSet.getInt("accountID"));
                account.setTypeID(resultSet.getInt("typeID"));
                account.setUsername(resultSet.getString("username"));
                account.setFUMail(resultSet.getString("fUMail"));
                account.setStudentID(resultSet.getInt("studentID"));
                account.setPassword(resultSet.getString("password"));
                accounts.add(account);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return accounts;
    }

    public void insertAccount(int studentID, String username, String email, String rawPassword) throws Exception {
        // Password hashing inline
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(rawPassword.getBytes());
        StringBuilder hashedPasswordBuilder = new StringBuilder();
        for (byte b : digest) {
            hashedPasswordBuilder.append(String.format("%02x", b & 0xff));
        }
        String hashedPassword = hashedPasswordBuilder.toString(); 

        // SQL insert
        String sql = "INSERT INTO account (typeID, username, fUMail, studentID, password, status) VALUES (2, ?, ?, ?, ?, 'Pending')";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, username);
        stmt.setString(2, email);
        stmt.setInt(3, studentID);
        stmt.setString(4, hashedPassword);  

        stmt.executeUpdate();
    }
    
    public boolean validateLogin(String username, String password) throws Exception {
        // Hash input password using MD5
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(password.getBytes());
        StringBuilder hashedInputBuilder = new StringBuilder();
        for (byte b : digest) {
            hashedInputBuilder.append(String.format("%02x", b & 0xff));
        }
        String hashedInputPassword = hashedInputBuilder.toString();

        // Check database for matching username and hashed password
        String sql = "SELECT * FROM account WHERE username=? AND password=?";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/election_db", "root", "");
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, hashedInputPassword);

            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}
