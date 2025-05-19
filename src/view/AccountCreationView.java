package view;

import controller.AccountController;
import controller.DepartmentController;
import controller.ProgramsController;
import java.awt.*;
import java.sql.Connection;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Account;
import model.Student;
import model.clsConnections;

public class AccountCreationView extends JFrame {

    private JPanel contentPane;
    private JTextField txtFn;
    private JTextField txtLn;
    private JComboBox<String> cbDept;
    private JComboBox<String> cbProg;
    private JComboBox<String> cbYearLvl;
    
    private Connection conn;

    private final AccountController accountController;
    private final DepartmentController departmentController;
    private final ProgramsController programsController;

    public AccountCreationView() {
    	this.conn = new clsConnections().setConnection("root", "");
        this.accountController = new AccountController();
        this.departmentController = new DepartmentController(conn);
        this.programsController = new ProgramsController(conn);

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

        cbYearLvl = new JComboBox<>(new String[]{"1", "2", "3", "4"});
        cbYearLvl.setBounds(62, 302, 197, 22);
        contentPane.add(cbYearLvl);

        JButton btnExit = new JButton("Exit");
        btnExit.setBounds(62, 341, 89, 23);
        btnExit.addActionListener(e -> System.exit(0));
        contentPane.add(btnExit);

        JButton btnNext = new JButton("Next");
        btnNext.setBounds(170, 341, 89, 23);
        contentPane.add(btnNext);

        cbDept.addActionListener(e -> loadPrograms());
        btnNext.addActionListener(e -> {
            try {
                handleNext();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        loadDepartments();
    }

    private void loadDepartments() {
        List<String> departments = departmentController.handleGetDepartments();
        cbDept.removeAllItems();
        for (String dept : departments) {
            cbDept.addItem(dept);
        }
        loadPrograms();
    }

    private void loadPrograms() {
        String selectedDept = (String) cbDept.getSelectedItem();
        if (selectedDept == null) return;

        int departmentID = departmentController.handleGetDepartmentID(selectedDept);
        List<String> programs = programsController.handleGetPrograms(departmentID);

        cbProg.removeAllItems();
        for (String prog : programs) {
            cbProg.addItem(prog);
        }
    }

    private void handleNext() throws Exception {
        Student student = new Student();
        Account account = new Account();

        student.setFname(txtFn.getText().trim());
        student.setLname(txtLn.getText().trim());
        String yearLevelStr = (String) cbYearLvl.getSelectedItem();
        String department = (String) cbDept.getSelectedItem();
        String program = (String) cbProg.getSelectedItem();

        if (student.getFname().isEmpty() || student.getLname().isEmpty() || department == null || program == null || yearLevelStr == null) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Missing Fields", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int yearLevel = Integer.parseInt(yearLevelStr);
        student.setYearLevel(yearLevel);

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

        account.setUsername(usernameField.getText().trim());
        account.setFUMail(emailField.getText().trim());
        account.setPassword(new String(passwordField.getPassword()));

        if (account.getUsername().isEmpty() || account.getFUMail().isEmpty() || account.getPassword().isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Missing Fields", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (account.getPassword().length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters long.", "Invalid Password", JOptionPane.ERROR_MESSAGE);
            return;
        }

        student.setDepartmentID(departmentController.handleGetDepartmentID(department));
        student.setProgramID(programsController.handleGetProgramID(program));

        accountController.handleAccountCreation(
                student.getFname(), student.getLname(),
                student.getDepartmentID(), student.getProgramID(),
                student.getYearLevel(), account.getUsername(),
                account.getFUMail(), account.getPassword());

        JOptionPane.showMessageDialog(this, "Account successfully created!");
        this.dispose(); 
        // removed this part, I think no need to create a new instance sa jframe na loginView since already existing man siya. tho unless e x sa user but ma 
        // wala raman ang entire app if e x to.

    }
}
