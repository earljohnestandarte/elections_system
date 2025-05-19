package view;

import controller.AccountController;
import controller.CollegeController;
import controller.DepartmentController;
import controller.ProgramsController;
import controller.StudentController;
import java.awt.*;
import java.sql.Connection;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import model.Account;
import model.College;
import model.Department;
import model.Election;
import model.ElectionDAO;
import model.Program;
import model.Student;



public class StudentDashboard extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private Connection conn;

    // Put these two at the top of your class:
    private DefaultTableModel model;
    private JTable table;


    public StudentDashboard(Account studentAccount) throws Exception {
    	Student student = new Student();
    	Program program = new Program();
    	Account account = new Account();
    	Department department = new Department();
    	College college = new College();
    	
    	StudentController studentController = new StudentController(conn);
        ProgramsController programController = new ProgramsController(conn);
        DepartmentController departmentController = new DepartmentController(conn);
        CollegeController collegeController = new CollegeController(conn);  	
    	AccountController accountController = new AccountController();
    	

        // Get Student info
        int studentID = studentController.handleGetStudentID(studentAccount);
        
        account = accountController.handleGetAccountByStudentID(studentID);
        String email = account.getFUMail();
        
        student = studentController.handlegetStudentInfoByID(studentID); // only once
        int programID = student.getProgramID();

        // Get Program info
        program = programController.getProgramById(programID);
        int departmentID = program.getDepartmentID();

        // Get Department info (optional if you need more details later)
        department = departmentController.handelGetDepartmentByID(departmentID);

        // Get College info based on Department
        college = collegeController.handleGetCollegeByDepartmentID(departmentID);

        // --- Output (System.out or GUI display) ---
        System.out.println("Student Info:");
        System.out.println("Name: " + student.getFname() + " " + student.getLname());
        System.out.println("Program: " + program.getName() + " - " + program.getDescription());
        System.out.println("Department: " + department.getName());
        System.out.println("College: " + college.getName());

    	System.out.println(student.getFname());
    	
        setTitle("Student Election Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 1000, 650);
        setLocationRelativeTo(null); 

        contentPane = new JPanel(new BorderLayout(20, 20));
        contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        contentPane.setBackground(Color.decode("#edf1f5"));
        setContentPane(contentPane);

        Font headerFont = new Font("Segoe UI", Font.BOLD, 18);
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);

        // Header Panel
        JPanel headerPanel = new RoundedPanel(20, Color.WHITE);
        headerPanel.setLayout(new GridLayout(3, 2, 15, 8));
        headerPanel.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(new Color(100, 149, 237), 2, true),
            "Student Information",
            TitledBorder.LEADING,
            TitledBorder.TOP,
            headerFont,
            new Color(50, 50, 50)
        ));

        JLabel nameLabel = new JLabel("<html><h3>Name:</h3> " + student.getFname() + " " + student.getLname() + "</html>");
        JLabel emailLabel = new JLabel("<html><h3>Email:</h3> " + email + "</html>");
        JLabel programLabel = new JLabel("<html><h3>Program:</h3> " + program.getName() + " - " + program.getDescription() + "</html>");
        JLabel deptLabel = new JLabel("<html><h3>Department:</h3> " + department.getName() + "</html>");
        JLabel collegeLabel = new JLabel("<html><h3>College:</h3> " + college.getName() + " (" + college.getDescription() + ")" + "</html>");


        for (JLabel label : new JLabel[]{nameLabel, emailLabel, programLabel, deptLabel, collegeLabel}) {
            label.setFont(labelFont);
        }

        headerPanel.add(nameLabel);
        headerPanel.add(emailLabel);
        headerPanel.add(programLabel);
        headerPanel.add(deptLabel);
        headerPanel.add(collegeLabel);

        contentPane.add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(labelFont);
        tabbedPane.setBackground(Color.WHITE);

        // === Elections Tab ===
        JPanel electionsPanel = new RoundedPanel(20, Color.WHITE);
        electionsPanel.setLayout(new BorderLayout(10, 10));
        electionsPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] columns = {"Election Name", "Start Date", "End Date", "Status", "Action"};
        ElectionDAO electionDAO = new ElectionDAO();
        List<Election> elections = electionDAO.getAllElections();

        Object[][] data = new Object[elections.size()][5];
        for (int i = 0; i < elections.size(); i++) {
            Election e = elections.get(i);
            String action = e.getStatus().equalsIgnoreCase("Coming") ? "Coming Soon" : "Vote Now";

            data[i][0] = e.getTitle();
            data[i][1] = e.getStartDate();
            data[i][2] = e.getEndDate();
            data[i][3] = e.getStatus();
            data[i][4] = action;

        }

        // No "DefaultTableModel" keyword here!
        model = new DefaultTableModel(data, columns) {
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        table = new JTable(model);



        DefaultTableModel model = new DefaultTableModel(data, columns) {
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(labelFont);
        table.setGridColor(Color.LIGHT_GRAY);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(false);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(240, 240, 240));
        table.getTableHeader().setBorder(new MatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        table.setSelectionBackground(new Color(230, 240, 255));

        table.getColumn("Action").setCellRenderer(new ButtonRendererForStudentDashboard());
        table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), table, null, null));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        electionsPanel.add(scrollPane, BorderLayout.CENTER);
        tabbedPane.add("Elections", electionsPanel);

        // === Apply Tab ===
        JPanel applyPanel = new RoundedPanel(20, Color.WHITE);
        applyPanel.setLayout(new BorderLayout(10, 10));
        applyPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel infoLabel = new JLabel("<html><h2 style='color:#2c3e50;'>Want to Run for a Position?</h2><p>Apply to be a candidate in upcoming elections.</p></html>");
        infoLabel.setFont(labelFont);
        applyPanel.add(infoLabel, BorderLayout.NORTH);

        JButton applyButton = new JButton("Apply Now");
        applyButton.setFont(labelFont);
        applyButton.setBackground(new Color(52, 152, 219));
        applyButton.setForeground(Color.WHITE);
        applyButton.setFocusPainted(false);
        applyButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        applyButton.setBorder(new EmptyBorder(10, 20, 10, 20));
        applyButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        applyPanel.add(applyButton, BorderLayout.SOUTH);

        tabbedPane.add("Apply", applyPanel);

        // === My Votes Tab ===
        JPanel myVotesPanel = new RoundedPanel(20, Color.WHITE);
        myVotesPanel.setLayout(new BorderLayout(10, 10));
        myVotesPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        myVotesPanel.add(new JLabel("You haven't voted in any elections yet."), BorderLayout.NORTH);
        tabbedPane.add("My Votes", myVotesPanel);

        // === My Applications Tab ===
        JPanel myAppsPanel = new RoundedPanel(20, Color.WHITE);
        myAppsPanel.setLayout(new BorderLayout(10, 10));
        myAppsPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        myAppsPanel.add(new JLabel("You haven't applied for any positions yet."), BorderLayout.NORTH);
        tabbedPane.add("My Applications", myAppsPanel);

        contentPane.add(tabbedPane, BorderLayout.CENTER);
    }
}



// Renderer with hover style
class ButtonRendererForStudentDashboard extends JButton implements TableCellRenderer {
    public ButtonRendererForStudentDashboard() {
        setOpaque(true);
        setBackground(new Color(52, 152, 219));
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setFont(new Font("Segoe UI", Font.BOLD, 12));
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        setText(value == null ? "" : value.toString());
        return this;
    }
}

// Utility Rounded Panel
class RoundedPanel extends JPanel {
    private final int cornerRadius;
    private final Color backgroundColor;

    public RoundedPanel(int radius, Color bgColor) {
        super();
        cornerRadius = radius;
        backgroundColor = bgColor;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Dimension arcs = new Dimension(cornerRadius, cornerRadius);
        int width = getWidth();
        int height = getHeight();
        Graphics2D graphics = (Graphics2D) g;
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw rounded panel with drop shadow
        graphics.setColor(new Color(0, 0, 0, 15));
        graphics.fillRoundRect(5, 5, width - 10, height - 10, arcs.width, arcs.height);

        graphics.setColor(backgroundColor);
        graphics.fillRoundRect(0, 0, width - 1, height - 1, arcs.width, arcs.height);
    }
}
