package controller;

import model.Department;
import model.DepartmentDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class DepartmentController {
    private DepartmentDAO departmentDAO;

    public DepartmentController(Connection conn) {
        this.departmentDAO = new DepartmentDAO();
    }

    public List<String> handleGetDepartments() {
        return departmentDAO.getDepartments();
    }

    public int handleGetDepartmentID(String departmentName) {
        return departmentDAO.getDepartmentID(departmentName);
    }
    public Department handelGetDepartmentByID(int departmentID) {
        try {
            return departmentDAO.getDepartmentByID(departmentID);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
