package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {

    private Connection connection;

    public DepartmentDAO() {
    	try {
    	    Class.forName("com.mysql.cj.jdbc.Driver");
    	    connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/election_db", "root", "");
    	} catch (ClassNotFoundException e) {
    	    throw new RuntimeException("JDBC Driver not found", e);
    	} catch (SQLException e) {
    	    throw new RuntimeException("Failed to connect to DB", e);
    	}

    }


    public List<String> getDepartments() {
        List<String> departments = new ArrayList<>();
        try {
            // Query to get department names
            String query = "SELECT name FROM department";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            // Extract department names from the result set
            while (rs.next()) {
                departments.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return departments;
    }
    
    public int getDepartmentID(String departmentName) {
        int departmentID = -1;
        try {
            String query = "SELECT departmentID FROM department WHERE name = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, departmentName);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                departmentID = rs.getInt("departmentID");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return departmentID;
    }
    
    public Department getDepartmentByID(int departmentID) throws SQLException {
        String sql = "SELECT * FROM department WHERE departmentID = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, departmentID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Department department = new Department();
                department.setDepartmentID(rs.getInt("departmentID"));
                department.setName(rs.getString("name"));
                department.setCollegeID(rs.getInt("collegeID"));
                return department;
            }
        }
        return null;
    }
    
    public College getCollegeByDepartmentID(int departmentID) {
        String sql = "SELECT c.collegeID, c.name, c.description FROM department d " +
                     "LEFT JOIN college c ON d.collegeID = c.collegeID " +
                     "WHERE d.departmentID = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, departmentID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                College college = new College();
                college.setCollegeID(rs.getInt("collegeID"));
                college.setName(rs.getString("name"));
                college.setDescription(rs.getString("description"));
                return college;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }



}
