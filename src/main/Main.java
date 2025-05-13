package main;

import model.clsConnections;
import java.sql.Connection;
import view.SplashScreen;

public class Main {
    public static void main(String[] args) {
        clsConnections db = new clsConnections();
        Connection conn = null;

        conn = db.setConnection("root", "");

        if (conn != null) {
            System.out.println("✅ Successfully connected to the database!");
            new SplashScreen();
        } else {
            System.out.println("❌ Failed to connect to the database.");
        }
    }
}
