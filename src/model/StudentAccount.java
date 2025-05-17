package model;

public class StudentAccount extends Account{
    private int accountID;
    private String type;
    private String username;
    private String fuMail;
    private String status;
    
    
	public StudentAccount(int accountID, String type, String username, String fuMail, String status) {
		super();
		this.accountID = accountID;
		this.type = type;
		this.username = username;
		this.fuMail = fuMail;
		this.status = status;
	}
	public int getAccountID() {
		return accountID;
	}
	public void setAccountID(int accountID) {
		this.accountID = accountID;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getFuMail() {
		return fuMail;
	}
	public void setFuMail(String fuMail) {
		this.fuMail = fuMail;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}  
}
