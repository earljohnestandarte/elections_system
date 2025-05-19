package controller;

import model.Program;
import model.ProgramsDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ProgramsController {
    private ProgramsDAO programsDAO;

    public ProgramsController(Connection conn) {
        this.programsDAO = new ProgramsDAO();
    }

    public List<String> handleGetPrograms(int departmentID) {
        return programsDAO.getProgramsByDepartment(departmentID);
    }

    public int handleGetProgramID(String programName) {
        return programsDAO.getProgramID(programName);
    }

	public Program getProgramById(int programID) throws SQLException {
		// TODO Auto-generated method stub
		return programsDAO.getProgramByID(programID);
	}
}
