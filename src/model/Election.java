package model;

public class Election {
	private int electionID;
	private String title;
	private String startDate;
	private String endDate;
	private String status;
	
	
	public int getElectionID() {
		return electionID;
	}
	public void setElectionID(int electionID) {
		this.electionID = electionID;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getStartDate() {
		return startDate;
	}
	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}
	public String getEndDate() {
		return endDate;
	}
	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	
	
}
