package controller;

import model.ProgramsDAO;
import java.sql.Connection;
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
}
