package controller;

import model.Position;
import model.PositionDAO;

import java.util.List;

public class PositionController {
    private PositionDAO positionDAO;

    public PositionController() {
        this.positionDAO = new PositionDAO();
    }

    public void addPosition(Position position) {
        try {
            positionDAO.insertPosition(
                position.getTitle(),
                position.getMaxCandidate(),
                position.getElectionID()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Position> getPositionsByElection(int electionID) {
        try {
            return positionDAO.getPositionsByElection(electionID);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
