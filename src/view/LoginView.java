package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.sql.Connection; 

import java.awt.*;
import java.awt.event.*;
import controller.LoginController;
import model.clsConnections;

public class LoginView extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField txtUn;
    private JPasswordField txtPw;
    private Connection conn;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    LoginView frame = new LoginView();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public LoginView() {
    	
    	clsConnections db = new clsConnections();
        conn = db.setConnection("root", "");
    	
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 484, 299);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

        setContentPane(contentPane);
        contentPane.setLayout(null);

        JPanel pnlTitle = new JPanel();
        pnlTitle.setBounds(0, 0, 181, 42);
        contentPane.add(pnlTitle);
        pnlTitle.setLayout(null);

        JLabel lblTitle = new JLabel("FUSG ELECTIONS");
        lblTitle.setFont(new Font("Arial Black", Font.BOLD, 16));
        lblTitle.setBounds(10, 5, 179, 26);
        pnlTitle.add(lblTitle);

        JComboBox cbAccountType = new JComboBox();
        cbAccountType.setModel(new DefaultComboBoxModel(new String[] {"Student", "Admin"}));
        cbAccountType.setSelectedIndex(0);
        cbAccountType.setBounds(387, 0, 71, 22);
        contentPane.add(cbAccountType);

        txtUn = new JTextField();
        txtUn.setBounds(77, 83, 146, 20);
        contentPane.add(txtUn);
        txtUn.setColumns(10);

        txtPw = new JPasswordField();
        txtPw.setBounds(77, 133, 146, 20);
        contentPane.add(txtPw);

        JLabel lblUn = new JLabel("Username");
        lblUn.setBounds(77, 67, 78, 14);
        contentPane.add(lblUn);

        JLabel lblPw = new JLabel("Password");
        lblPw.setBounds(77, 114, 71, 14);
        contentPane.add(lblPw);

        JButton btnLogin = new JButton("Log in");
        btnLogin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String username = txtUn.getText().trim();
                String password = new String(txtPw.getPassword()).trim();

                // Create the controller and handle the login
                LoginController loginController = new LoginController(LoginView.this);
                try {
					loginController.handleLogin(username, password);
				} catch (Exception e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
            }
        });
        btnLogin.setBounds(77, 174, 89, 23);
        contentPane.add(btnLogin);

        JButton btnCreateAccount = new JButton("Create Account");
        btnCreateAccount.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                AccountCreationView acv = new AccountCreationView();
                acv.setVisible(true);
            }
        });
        btnCreateAccount.setBounds(217, 174, 125, 23);
        contentPane.add(btnCreateAccount);
    }

    // Methods to be called by the controller
    public void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public void openDashboard() {
        StudentDashboardView sdv =new StudentDashboardView();
        sdv.setVisible(true);
        this.dispose();
    }
}
