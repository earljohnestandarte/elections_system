package controller;

import model.CollegeDAO;
import model.DepartmentDAO;
import model.College;

import java.sql.Connection;
import java.sql.SQLException;

public class CollegeController {

    private final CollegeDAO collegeDAO;
    private DepartmentDAO departmentDao;

    public CollegeController(Connection connection) {
        this.collegeDAO = new CollegeDAO(connection);
        this.departmentDao = new DepartmentDAO();
    }

    public College getCollegeDetails(int collegeID) throws SQLException {
        return collegeDAO.getCollegeById(collegeID);
    }
    
    public College handleGetCollegeByDepartmentID(int departmentID) {
    	return departmentDao.getCollegeByDepartmentID(departmentID);
    }
}
