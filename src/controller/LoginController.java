package controller;

import model.AccountDAO;
import view.LoginView;

public class LoginController {
    
    private LoginView loginView;
    
    public LoginController(LoginView loginView) {
        this.loginView = loginView;
    }
    
    public void handleLogin(String username, String password) throws Exception {
        // Validate input
        if (username.isEmpty() || password.isEmpty()) {
            loginView.showErrorMessage("Username and Password cannot be empty.");
            return;
        }

        // Check login credentials using AccountDAO
        AccountDAO accountDao = new AccountDAO();
        boolean isValidUser = accountDao.validateLogin(username, password);

        if (isValidUser) {
            // User is valid, open the dashboard
            loginView.showSuccessMessage("Login successful!");
            loginView.openDashboard();
        } else {
            // Invalid credentials
            loginView.showErrorMessage("Invalid username or password.");
        }
    }
}

