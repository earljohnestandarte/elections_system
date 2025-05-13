package model;

import java.sql.*;

public class clsConnections {
    private String DBDriver = "com.mysql.cj.jdbc.Driver";

    public Connection setConnection(String DBUsername, String DBPassword) {
        Connection conn = null;
        try {
            Class.forName(DBDriver);
            conn = DriverManager.getConnection("jdbc:mysql://localhost/election_db", DBUsername, DBPassword);
        } catch (ClassNotFoundException e) {
            System.err.println("Failed to load database driver.");
        } catch (SQLException e) {
            System.err.println("Error SQL");
        }
        return conn;
    }
}
