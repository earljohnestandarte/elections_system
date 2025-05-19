package controller;

import model.*;

import java.sql.Connection;

public class StudentController {
    private final StudentDAO studentDAO;
    private final AccountDAO accountDAO;
    private final DepartmentDAO departmentDAO;
    private final CollegeDAO collegeDAO;

    public StudentController(Connection connection) {
        // Pass the connection to each DAO
        this.studentDAO = new StudentDAO(connection);
        this.accountDAO = new AccountDAO();
        this.departmentDAO = new DepartmentDAO();
        this.collegeDAO = new CollegeDAO(connection);
    }
    
    public Student handleGetStudentInfo(Account acc) {
    	return studentDAO.getStudentById(acc.getStudentID());
    }
    
    public int handleGetStudentID(Account acc) throws Exception {
    	AccountDAO accountDao = new AccountDAO();
    	
    	String username = acc.getUsername();
    	String password = acc.getPassword();
    	
    	return accountDao.getStudentID(username, password);
    	
    }

	public Student handlegetStudentInfoByID(int studentID) {
		return studentDAO.getStudentById(studentID);
	}

}
