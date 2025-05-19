package model;

public class Position {
    private int positionID;
    private String title;
    private int maxCandidate;
    private int electionID;

    public int getPositionID() {
        return positionID;
    }

    public void setPositionID(int positionID) {
        this.positionID = positionID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getMaxCandidate() {
        return maxCandidate;
    }

    public void setMaxCandidate(int maxCandidate) {
        this.maxCandidate = maxCandidate;
    }

    public int getElectionID() {
        return electionID;
    }

    public void setElectionID(int electionID) {
        this.electionID = electionID;
    }

}
