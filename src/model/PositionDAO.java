package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PositionDAO {
    private Connection connection;

    public PositionDAO() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/election_db", "root", "");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("JDBC Driver not found", e);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to DB", e);
        }
    }

    public void insertPosition(String title, int maxCandidate, int electionID) {
        String sql = "INSERT INTO position (title, maxCandidate, electionID) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, title);
            stmt.setInt(2, maxCandidate);
            stmt.setInt(3, electionID);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Position> getPositionsByElection(int electionID) {
        List<Position> positions = new ArrayList<>();
        String sql = "SELECT * FROM position WHERE electionID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, electionID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Position position = new Position();
                position.setPositionID(rs.getInt("positionID"));
                position.setTitle(rs.getString("title"));
                position.setMaxCandidate(rs.getInt("maxCandidate"));
                position.setElectionID(rs.getInt("electionID"));
                positions.add(position);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return positions;
    }
}
