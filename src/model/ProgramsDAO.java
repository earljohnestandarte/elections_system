package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProgramsDAO {
    private Connection connection;

    public ProgramsDAO() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/election_db", "root", "");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("JDBC Driver not found", e);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to DB", e);
        }
    }
    
    public List<String> getProgramsByDepartment(int departmentID) {
        List<String> programs = new ArrayList<>();
        try {
            // Query to get programs by departmentID
            String query = "SELECT name FROM program WHERE departmentID = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, departmentID);
            ResultSet rs = stmt.executeQuery();

            // Extract programs from the result set
            while (rs.next()) {
                programs.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return programs;
    }

    public int getProgramID(String programName) {
        int programID = -1;
        try {
            String query = "SELECT programID FROM program WHERE name = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, programName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                programID = rs.getInt("programID");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return programID;
    }
    
    public Program getProgramByID(int programID) throws SQLException {
        String sql = "SELECT * FROM program WHERE programID = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, programID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Program program = new Program();
                program.setProgramID(rs.getInt("programID"));
                program.setName(rs.getString("name"));
                program.setDescription(rs.getString("description"));
                program.setDepartmentID(rs.getInt("departmentID"));
                return program;
            }
        }
        return null;
    }



}
