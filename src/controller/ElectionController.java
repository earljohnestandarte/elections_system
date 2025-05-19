package controller;

import model.Election;
import model.ElectionDAO;

import java.sql.Date;
import java.util.List;

public class ElectionController {
    private ElectionDAO electionDAO;

    public ElectionController() {
        this.electionDAO = new ElectionDAO();
    }

    public int createElection(String title, String startDate, String endDate) {

		return electionDAO.insertElection(title, startDate, endDate);
    }

    public List<Election> getAllElections() {
        return electionDAO.getAllElections();
    }

    public boolean updateElectionStatus(int electionID, String newStatus) {
        return electionDAO.updateElectionStatus(electionID, newStatus);
    }
}
