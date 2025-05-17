package view;

import controller.AccountController;
import model.Account;
import model.StudentAccount;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {
    private JLabel adminLabel;
    private JPanel electionFormPanel;
    private boolean isFormVisible = false;

    public AdminDashboard(Account adminAccount) {
        AccountController controller = new AccountController();

        setTitle("Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        Font defaultFont = new Font("Segoe UI", Font.PLAIN, 14);

        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(33, 33, 33));
        headerPanel.setPreferredSize(new Dimension(900, 55));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        adminLabel = new JLabel("Welcome, " + adminAccount.getUsername());
        adminLabel.setForeground(Color.WHITE);
        adminLabel.setFont(defaultFont);

        JButton signOutButton = new JButton("Sign Out");
        signOutButton.setFont(defaultFont);
        signOutButton.setBackground(new Color(198, 40, 40));
        signOutButton.setForeground(Color.WHITE);
        signOutButton.setFocusPainted(false);
        signOutButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        signOutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        signOutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to sign out?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                JOptionPane.showMessageDialog(null, "Signed out successfully.");
            }
        });

        headerPanel.add(adminLabel, BorderLayout.WEST);
        headerPanel.add(signOutButton, BorderLayout.EAST);

        // MAIN TABS
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(defaultFont);

        // ACCOUNT MANAGEMENT TAB
        JPanel accountPanel = new JPanel(new BorderLayout());
        accountPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columnNames = {"Account ID", "Type", "Name", "Email", "Status", "Action"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(30);

        table.getColumn("Action").setCellRenderer(new ButtonRenderer());
        table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), table, controller, adminAccount));

        List<StudentAccount> accounts = controller.handleGetStudentAccounts();

        for (StudentAccount acc : accounts) {
            String actionLabel = acc.getStatus().equalsIgnoreCase("Pending") ? "Activate" : "Deactivate";

            tableModel.addRow(new Object[]{
                acc.getAccountID(),
                acc.getType(),
                acc.getUsername(),
                acc.getFuMail(),
                acc.getStatus(),
                actionLabel
            });
        }

        JScrollPane scrollPane = new JScrollPane(table);
        accountPanel.add(scrollPane, BorderLayout.CENTER);

        // ELECTION MANAGEMENT
        JPanel electionPanel = new JPanel(new BorderLayout());
        electionPanel.add(new JLabel("Election Panel Placeholder"));
        JButton createElectionBtn = new JButton("Create Election");
        electionFormPanel = createElectionForm();
        electionFormPanel.setVisible(false);

        createElectionBtn.addActionListener(e -> {
            isFormVisible = !isFormVisible;
            electionFormPanel.setVisible(isFormVisible);
            revalidate();
            repaint();
        });

        JPanel topElectionPanel = new JPanel();
        topElectionPanel.add(createElectionBtn);

        electionPanel.add(topElectionPanel, BorderLayout.NORTH);
        electionPanel.add(electionFormPanel, BorderLayout.CENTER);

        // RECORDS
        JPanel recordsPanel = new JPanel();
        recordsPanel.add(new JLabel("Records Placeholder"));

        tabbedPane.addTab("Account Management", accountPanel);
        tabbedPane.addTab("Election Management", electionPanel);
        tabbedPane.addTab("View Records", recordsPanel);

        JLabel footerLabel = new JLabel("Foundation University © 2025");
        footerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        footerLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        footerLabel.setForeground(Color.GRAY);
        footerLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(headerPanel, BorderLayout.NORTH);
        getContentPane().add(tabbedPane, BorderLayout.CENTER);
        getContentPane().add(footerLabel, BorderLayout.SOUTH);
    }

    private JPanel createElectionForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Election Details"));
        form.setBackground(Color.WHITE);
        Font defaultFont = new Font("Segoe UI", Font.PLAIN, 14);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titleLabel = new JLabel("Election Title:");
        JLabel startDateLabel = new JLabel("Election Start Date (YYYY-MM-DD):");
        JLabel endDateLabel = new JLabel("Election End Date (YYYY-MM-DD):");
        JLabel positionLabel = new JLabel("Available Positions:");

        JTextField titleField = new JTextField(20);
        JTextField startDateField = new JTextField(20);
        JTextField endDateField = new JTextField(20);

        int row = 0;
        formAdd(form, titleLabel, titleField, gbc, row++);
        formAdd(form, startDateLabel, startDateField, gbc, row++);
        formAdd(form, endDateLabel, endDateField, gbc, row++);

        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(positionLabel, gbc);

        JPanel positionListPanel = new JPanel();
        positionListPanel.setLayout(new BoxLayout(positionListPanel, BoxLayout.Y_AXIS));
        JScrollPane positionScrollPane = new JScrollPane(positionListPanel);
        positionScrollPane.setPreferredSize(new Dimension(300, 150));

        gbc.gridx = 1;
        gbc.gridy = row++;
        form.add(positionScrollPane, gbc);

        JButton addPositionBtn = new JButton("Add Position");
        addPositionBtn.setFont(defaultFont);
        addPositionBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addPositionBtn.addActionListener(e -> {
            JTextField newPositionField = new JTextField(20);
            int result = JOptionPane.showConfirmDialog(
                this,
                new Object[]{"Enter new position:", newPositionField},
                "Add Position",
                JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {
                String positionText = newPositionField.getText().trim();
                if (!positionText.isEmpty()) {
                    JPanel positionItemPanel = new JPanel(new BorderLayout(5, 5));
                    positionItemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

                    JTextField positionField = new JTextField(positionText);
                    positionField.setFont(defaultFont);
                    positionItemPanel.add(positionField, BorderLayout.CENTER);

                    JButton removeButton = new JButton("Remove");
                    removeButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    removeButton.setFocusPainted(false);
                    removeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    removeButton.addActionListener(ev -> {
                        positionListPanel.remove(positionItemPanel);
                        positionListPanel.revalidate();
                        positionListPanel.repaint();
                    });

                    positionItemPanel.add(removeButton, BorderLayout.EAST);
                    positionListPanel.add(positionItemPanel);
                    positionListPanel.revalidate();
                    positionListPanel.repaint();
                }
            }
        });

        gbc.gridx = 1;
        gbc.gridy = row++;
        form.add(addPositionBtn, gbc);

        JButton submitBtn = new JButton("Submit Election");
        submitBtn.setFont(defaultFont);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.setBackground(new Color(76, 175, 80));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);

        submitBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String start = startDateField.getText().trim();
            String end = endDateField.getText().trim();

            Component[] components = positionListPanel.getComponents();
            java.util.List<String> positions = new java.util.ArrayList<>();
            for (Component c : components) {
                if (c instanceof JPanel) {
                    for (Component inner : ((JPanel) c).getComponents()) {
                        if (inner instanceof JTextField) {
                            String pos = ((JTextField) inner).getText().trim();
                            if (!pos.isEmpty()) positions.add(pos);
                        }
                    }
                }
            }

            if (title.isEmpty() || start.isEmpty() || end.isEmpty() || positions.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all fields and add at least one position.", "Missing Info", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(this,
                "Election Created:\nTitle: " + title +
                "\nStart: " + start +
                "\nEnd: " + end +
                "\nPositions: " + String.join(", ", positions),
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

        gbc.gridx = 1;
        gbc.gridy = row;
        form.add(submitBtn, gbc);

        return form;
    }

    private void formAdd(JPanel panel, JLabel label, JTextField field, GridBagConstraints gbc, int row) {
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(label, gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }
}

class ButtonRenderer extends JButton implements TableCellRenderer {
    public ButtonRenderer() {
        setOpaque(true);
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        String status = table.getValueAt(row, 4).toString();
        setText((value == null) ? "Action" : value.toString());

        if ("Pending".equalsIgnoreCase(status)) {
            setBackground(Color.GREEN);
            setForeground(Color.BLACK);
        } else if ("Activated".equalsIgnoreCase(status)) {
            setBackground(Color.RED);
            setForeground(Color.WHITE);
        } else {
            setBackground(UIManager.getColor("Button.background"));
            setForeground(Color.BLACK);
        }
        return this;
    }
}

class ButtonEditor extends DefaultCellEditor {
    private final JButton button;
    private String label;
    private boolean isPushed;
    private final JTable table;
    private final AccountController controller;
    private final Account adminAccount;

    public ButtonEditor(JCheckBox checkBox, JTable table, AccountController controller, Account adminAccount) {
        super(checkBox);
        this.table = table;
        this.controller = controller;
        this.adminAccount = adminAccount;

        button = new JButton();
        button.setOpaque(true);
        button.setBackground(new Color(66, 133, 244));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        button.addActionListener(e -> {
            if (isPushed) {
                int row = table.getSelectedRow();
                String currentStatus = table.getValueAt(row, 4).toString();
                int accountID = Integer.parseInt(table.getValueAt(row, 0).toString());
                String username = table.getValueAt(row, 2).toString();

                String newStatus = currentStatus.equalsIgnoreCase("Pending") ? "Activated" : "Deactivated";
                controller.handleUpdateStatus(accountID, newStatus);
                JOptionPane.showMessageDialog(button, "Account " + username + " set to " + newStatus);

                SwingUtilities.invokeLater(() -> {
                    JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(table);
                    frame.dispose();
                    new AdminDashboard(adminAccount).setVisible(true);
                });
            }
            isPushed = false;
        });
    }

    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        label = (value == null) ? "Action" : value.toString();
        button.setText(label);
        isPushed = true;
        return button;
    }

    public Object getCellEditorValue() {
        return label;
    }

    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }

    protected void fireEditingStopped() {
        super.fireEditingStopped();
    }
}
