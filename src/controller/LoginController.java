package controller;

import java.sql.Connection;

import model.Account;
import model.AccountDAO;
import view.LoginView;

public class LoginController {
    
    private LoginView loginView;
    private Connection conn;
    
    public LoginController(LoginView loginView, Connection conn) {
        this.loginView = loginView;
        this.conn = conn;
    }
    
    public void handleLogin(Account acc) throws Exception {
        String username = acc.getUsername();
        String password = acc.getPassword();
        int typeID = acc.getTypeID();

        // Validate input
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            loginView.showErrorMessage("Username and Password cannot be empty.");
            return;
        }

        AccountDAO accountDao = new AccountDAO();
        boolean isValidUser = accountDao.validateLogin(username, password, typeID);

        if (isValidUser) {
            String status = accountDao.getStatus(username, password, typeID);

            if ("Pending".equalsIgnoreCase(status)) {
                loginView.showErrorMessage("This account is not yet approved by the admin.");
                return;
            } else if ("Deactivated".equalsIgnoreCase(status)) {
                loginView.showErrorMessage("This account is deactivated.");
                return;
            }

            if (typeID == 1) {
                loginView.showSuccessMessage("Student Log in successful!");
                loginView.openStudentDashboard(acc);
            } else if (typeID == 2) {
                loginView.showSuccessMessage("Admin Log in successful!");
                loginView.openAdminDashboard(acc);
            }
        } else {
            loginView.showErrorMessage("Invalid username or password.");
        }
    }

}

