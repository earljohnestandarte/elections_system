package model;

import util.ElectionStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ElectionDAO {
    private Connection connection;

    public ElectionDAO() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/election_db", "root", "");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("JDBC Driver not found", e);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to DB", e);
        }
    }

    public int insertElection(String title, String startDate, String endDate) {
        String status = ElectionStatus.getStatus(startDate, endDate);
        String sql = "INSERT INTO election (title, startDate, endDate, status) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, title);
            stmt.setString(2, startDate);
            stmt.setString(3, endDate);
            stmt.setString(4, status);
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1); // electionID
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1; // return -1 if insertion failed
    }


    public List<Election> getAllElections() {
        List<Election> elections = new ArrayList<>();
        String sql = "SELECT * FROM election";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Election election = new Election();
                election.setElectionID(rs.getInt("electionID"));
                election.setTitle(rs.getString("title"));
                election.setStartDate(rs.getString("startDate"));
                election.setEndDate(rs.getString("endDate"));
                election.setStatus(rs.getString("status"));
                elections.add(election);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return elections;
    }

    public boolean updateElectionStatus(int electionID, String newStatus) {
        String sql = "UPDATE election SET status = ? WHERE electionID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, electionID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
