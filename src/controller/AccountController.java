package controller;

import java.util.List;

import model.Account;
import model.AccountDAO;
import model.StudentAccount;

public class AccountController {
    private AccountDAO accountDAO;

    public AccountController() {
        this.accountDAO = new AccountDAO();
    }

    public void handleAccountCreation(
            String firstName, String lastName,
            int departmentID, int programID, int yearLevel,
            String username, String email, String password
    ) {
        try {
            accountDAO.createFullAccount(firstName, lastName, departmentID, programID, yearLevel, username, email, password);
        } catch (Exception e) {
            throw new RuntimeException("Account creation failed", e);
        }
    }
    
    public List<StudentAccount> handleGetStudentAccounts() {
        return accountDAO.getStudentAccounts();
    }
    
    public boolean handleUpdateStatus(int accountID, String newStatus) {
        return accountDAO.updateAccountStatus(accountID, newStatus);
    }
    
    public Account handleGetAccountByStudentID(int studentID) {
    	return accountDAO.getAccountByStudentID(studentID);
    }

}
