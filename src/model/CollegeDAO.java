package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CollegeDAO {
    private final Connection connection;

    public CollegeDAO(Connection connection) {
        this.connection = connection;
    }

    public College getCollegeById(int collegeID) {
        College college = null;
        String sql = "SELECT * FROM colleges WHERE collegeID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, collegeID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                college = new College();
                college.setCollegeID(rs.getInt("collegeID"));
                college.setName(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return college;
    }

}
