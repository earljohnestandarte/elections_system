package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class clsConnections {
    private static clsConnections instance;
    private static Connection connection;
    private final String DBDriver = "com.mysql.cj.jdbc.Driver";
    private final String URL = "jdbc:mysql://localhost/election_db";
    private final String DBUsername = "root";     
    private final String DBPassword = "";        

    public clsConnections() {
        try {
            Class.forName(DBDriver);
            connection = DriverManager.getConnection("jdbc:mysql://localhost/election_db", "root", "");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static clsConnections getInstance() {
        if (instance == null) {
            instance = new clsConnections();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
    public Connection setConnection(String user, String password) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); 
            String url = "jdbc:mysql://localhost:3306/election_db"; 
            return DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
