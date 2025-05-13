package view;

import model.ProgramsDAO;
import model.DepartmentDAO;
import model.AccountDAO;
import model.StudentDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AccountCreationView extends JFrame {

    private JPanel contentPane;
    private JTextField txtFn;
    private JTextField txtLn;
    private JComboBox<String> cbDept;
    private JComboBox<String> cbProg;
    private JComboBox<String> cbYearLvl;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                AccountCreationView frame = new AccountCreationView();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public AccountCreationView() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 494, 427);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lblTitle = new JLabel("Create Account");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitle.setBounds(37, 21, 163, 28);
        contentPane.add(lblTitle);

        JLabel lblFn = new JLabel("First Name:");
        lblFn.setBounds(62, 78, 100, 21);
        contentPane.add(lblFn);

        txtFn = new JTextField();
        txtFn.setBounds(62, 97, 197, 20);
        contentPane.add(txtFn);
        txtFn.setColumns(10);

        JLabel lblLName = new JLabel("Last Name:");
        lblLName.setBounds(62, 128, 100, 14);
        contentPane.add(lblLName);

        txtLn = new JTextField();
        txtLn.setBounds(62, 146, 197, 21);
        contentPane.add(txtLn);
        txtLn.setColumns(10);

        JLabel lbldeptID = new JLabel("Department:");
        lbldeptID.setBounds(62, 178, 100, 21);
        contentPane.add(lbldeptID);

        cbDept = new JComboBox<>();
        cbDept.setBounds(62, 199, 197, 22);
        contentPane.add(cbDept);

        JLabel lblprogramID = new JLabel("Program:");
        lblprogramID.setBounds(62, 232, 100, 21);
        contentPane.add(lblprogramID);

        cbProg = new JComboBox<>();
        cbProg.setBounds(62, 252, 197, 22);
        contentPane.add(cbProg);

        JLabel lblYearLvl = new JLabel("Year Level:");
        lblYearLvl.setBounds(62, 285, 89, 14);
        contentPane.add(lblYearLvl);

        cbYearLvl = new JComboBox<>(new String[] {"1", "2", "3", "4"});
        cbYearLvl.setBounds(62, 302, 197, 22);
        contentPane.add(cbYearLvl);

        JButton btnExit = new JButton("Exit");
        btnExit.setBounds(62, 341, 89, 23);
        btnExit.addActionListener(e -> System.exit(0));
        contentPane.add(btnExit);

        JButton btnNext = new JButton("Next");
        btnNext.setBounds(170, 341, 89, 23);
        contentPane.add(btnNext);

        loadDepartments();

        cbDept.addActionListener(e -> loadPrograms());

        btnNext.addActionListener(e -> {
            try {
                handleNext();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void loadDepartments() {
        DepartmentDAO departmentDAO = new DepartmentDAO();
        List<String> departments = departmentDAO.getDepartments();
        cbDept.removeAllItems();
        for (String dept : departments) {
            cbDept.addItem(dept);
        }
        loadPrograms(); // load initial program list for the first dept
    }

    private void loadPrograms() {
        String selectedDept = (String) cbDept.getSelectedItem();
        if (selectedDept == null) return;

        DepartmentDAO deptDao = new DepartmentDAO();
        int departmentID = deptDao.getDepartmentID(selectedDept);

        ProgramsDAO progDao = new ProgramsDAO();
        List<String> programNames = progDao.getProgramsByDepartment(departmentID);

        cbProg.removeAllItems();
        for (String prog : programNames) {
            cbProg.addItem(prog);
        }
    }

    private void handleNext() throws Exception {
        // Get inputs from the form fields
        String firstName = txtFn.getText().trim();
        String lastName = txtLn.getText().trim();
        String department = (String) cbDept.getSelectedItem();
        String program = (String) cbProg.getSelectedItem();
        String yearLevelStr = (String) cbYearLvl.getSelectedItem();

        // Check if any of the mandatory fields are empty
        if (firstName.isEmpty() || lastName.isEmpty() || department == null || program == null || yearLevelStr == null) {
            JOptionPane.showMessageDialog(this, "All fields are required. Please fill in all the information.", "Missing Fields", JOptionPane.ERROR_MESSAGE);
            return; // Exit the method if any required field is empty
        }

        // Parse yearLevel from the string
        int yearLevel = Integer.parseInt(yearLevelStr);

        // Prompt for username, email, password
        JTextField usernameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        Object[] fields = {
            "Username:", usernameField,
            "FU Mail:", emailField,
            "Password:", passwordField
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Enter Account Info", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) return;

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Validate username, email, and password
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required. Please fill in all account details.", "Missing Fields", JOptionPane.ERROR_MESSAGE);
            return; // Exit the method if any of the account fields are empty
        }

        // Validate password length
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters long.", "Invalid Password", JOptionPane.ERROR_MESSAGE);
            return; // Exit the method if the password is invalid
        }

        // Get department and program IDs
        DepartmentDAO deptDao = new DepartmentDAO();
        int departmentID = deptDao.getDepartmentID(department);

        ProgramsDAO progDao = new ProgramsDAO();
        int programID = progDao.getProgramID(program);

        // Insert into Student table
        StudentDAO studentDao = new StudentDAO();
        int studentID = studentDao.insertStudent(firstName, lastName, departmentID, programID, yearLevel);

        // Insert into Account table
        AccountDAO accountDao = new AccountDAO();
        accountDao.insertAccount(studentID, username, email, password);

        // Show success message
        JOptionPane.showMessageDialog(this, "Account successfully created!");

        // Redirect to LoginView
        this.dispose();
        new LoginView().setVisible(true);
    }

}
