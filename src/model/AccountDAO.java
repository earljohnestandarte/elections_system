package model;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {
    private Connection connection;

    public AccountDAO() {
        clsConnections connObj = clsConnections.getInstance(); // Singleton pattern
        this.connection = connObj.getConnection();             // Reuse connection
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
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(rawPassword.getBytes());
        StringBuilder hashedPasswordBuilder = new StringBuilder();
        for (byte b : digest) {
            hashedPasswordBuilder.append(String.format("%02x", b & 0xff));
        }
        String hashedPassword = hashedPasswordBuilder.toString();

        String sql = "INSERT INTO account (typeID, username, fUMail, studentID, password, status) VALUES (1, ?, ?, ?, ?, 'Pending')";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.setInt(3, studentID);
            stmt.setString(4, hashedPassword);
            stmt.executeUpdate();
        }
    }

    public int insertStudent(String fname, String lname, int deptID, int programID, int yearLevel) throws Exception {
        String sql = "INSERT INTO student (fName, lName, departmentID, programID, yearLevel) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, fname);
            stmt.setString(2, lname);
            stmt.setInt(3, deptID);
            stmt.setInt(4, programID);
            stmt.setInt(5, yearLevel);
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            } else {
                throw new SQLException("Failed to retrieve studentID.");
            }
        }
    }

    public void createFullAccount(String fname, String lname, int deptID, int programID, int yearLevel, String username, String email, String password) throws Exception {
        try {
            connection.setAutoCommit(false);

            int studentID = insertStudent(fname, lname, deptID, programID, yearLevel);
            insertAccount(studentID, username, email, password);

            connection.commit();
        } catch (Exception e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public boolean validateLogin(String username, String password, int typeID) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(password.getBytes());
        StringBuilder hashedInputBuilder = new StringBuilder();
        for (byte b : digest) {
            hashedInputBuilder.append(String.format("%02x", b & 0xff));
        }
        String hashedInputPassword = hashedInputBuilder.toString();

        String sql = "SELECT * FROM account WHERE username=? AND password=? AND typeID =?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, hashedInputPassword);
            stmt.setInt(3, typeID);

            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void debugSQL(String username, String password) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(password.getBytes());
        StringBuilder hashedInputBuilder = new StringBuilder();
        for (byte b : digest) {
            hashedInputBuilder.append(String.format("%02x", b & 0xff));
        }
        String hashedInputPassword = hashedInputBuilder.toString();

        String sql = "SELECT * FROM account WHERE username=? AND password=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, hashedInputPassword);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("✅ Found user:");
                System.out.println("Username: " + rs.getString("username"));
                System.out.println("Password: " + rs.getString("password"));
                System.out.println("TypeID: " + rs.getInt("typeID"));
            } else {
                System.out.println("❌ No matching user found for:");
                System.out.println("Username: " + username);
                System.out.println("Hashed Password: " + hashedInputPassword);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getStatus(String username, String password, int typeID) throws NoSuchAlgorithmException {
        String status = "";

        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(password.getBytes());
        StringBuilder hashedInputBuilder = new StringBuilder();
        for (byte b : digest) {
            hashedInputBuilder.append(String.format("%02x", b & 0xff));
        }
        String hashedInputPassword = hashedInputBuilder.toString();

        String sql = "SELECT status FROM account WHERE username =? AND password=? AND typeID=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, hashedInputPassword);
            stmt.setInt(3, typeID);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                status = rs.getString("status");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return status;
    }

    public List<StudentAccount> getStudentAccounts() {
        List<StudentAccount> studentAccounts = new ArrayList<>();

        String sql = "SELECT ac.accountID, ty.description, ac.username, ac.fuMail, ac.status " +
                     "FROM account ac JOIN type ty ON ac.typeID = ty.typeID WHERE ty.typeID = 1";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int accountID = rs.getInt("accountID");
                String type = rs.getString("description");
                String username = rs.getString("username");
                String fuMail = rs.getString("fuMail");
                String status = rs.getString("status");

                StudentAccount acc = new StudentAccount(accountID, type, username, fuMail, status);
                studentAccounts.add(acc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return studentAccounts;
    }

    public boolean updateAccountStatus(int accountID, String newStatus) {
        String sql = "UPDATE account SET status = ? WHERE accountID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, accountID);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating account status: " + e.getMessage());
            return false;
        }
    }

    public Account getAccountByStudentID(int studentID) {
        Account account = null;
        String sql = "SELECT * FROM account WHERE studentID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, studentID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                account = new Account();
                account.setAccountID(rs.getInt("accountID"));
                account.setUsername(rs.getString("username"));
                account.setFUMail(rs.getString("fuMail"));
                account.setPassword(rs.getString("password"));
                account.setStatus(rs.getString("status"));
                // Set other Account fields as needed
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return account;
    }

    public int getStudentID(String username, String password) throws NoSuchAlgorithmException, SQLException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(password.getBytes());
        StringBuilder hashedInputBuilder = new StringBuilder();
        for (byte b : digest) {
            hashedInputBuilder.append(String.format("%02x", b & 0xff));
        }
        String hashedInputPassword = hashedInputBuilder.toString();

        String sql = "SELECT studentID FROM account WHERE username=? AND password=?";
        int studentID = -1;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, hashedInputPassword); 

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                studentID = rs.getInt("studentID");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return studentID;
    }

}
