package ebanking.view.gui;

import ebanking.controllers.SwingController;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class AdminPanel extends JPanel {

    private final SwingController controller;
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color LIGHT_BG = new Color(245, 247, 250);
    private static final Color DARK_COLOR = new Color(44, 62, 80);

    public AdminPanel(SwingController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        initializeComponents();
    }

    private void initializeComponents() {
        add(createTopBar(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        tabbedPane.addTab("Users", createUsersPanel());
        tabbedPane.addTab("Accounts", createAccountsPanel());
        tabbedPane.addTab("Bills", createBillsPanel());
        tabbedPane.addTab("Orders", createOrdersPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LIGHT_BG),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.WHITE);
        
        JLabel title = new JLabel("Admin Panel");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(DARK_COLOR);
        
        JLabel dateLabel = new JLabel("System Date: " + controller.getBankService().getSystemDate());
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(new Color(52, 73, 94));
        
        leftPanel.add(title, BorderLayout.NORTH);
        leftPanel.add(dateLabel, BorderLayout.SOUTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton clearDataButton = createButton("Clear All Data", new Color(230, 126, 34));
        clearDataButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (controller.showConfirmDialog("Clear all data? This will delete all users (except admins), accounts, bills, and standing orders. This action cannot be undone!")) {
                    controller.getBankService().clearAllData();
                    controller.showSuccessMessage("All data cleared successfully!");
                    refreshData();
                }
            }
        });
        JButton simulationButton = createButton("Run Simulation", PRIMARY_COLOR);
        simulationButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.showSimulationPanel();
            }
        });
        JButton logoutButton = createButton("Logout", new Color(231, 76, 60));
        logoutButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.logout();
            }
        });

        buttonPanel.add(clearDataButton);
        buttonPanel.add(simulationButton);
        buttonPanel.add(logoutButton);

        topBar.add(leftPanel, BorderLayout.WEST);
        topBar.add(buttonPanel, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Table
        String[] columnNames = {"User ID", "Username", "Type", "Details"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        controller.getBankService().getUserDAO().getEntities().forEach(user -> {
            // Skip admin users
            if (user.getUserType().toString().equals("ADMIN")) {
                return;
            }
            
            String details = "";
            if (user.getUserType().toString().equals("PERSON")) {
                ebanking.model.users.Person person = (ebanking.model.users.Person) user;
                details = person.getFirstName() + " " + person.getLastName();
            } else if (user.getUserType().toString().equals("BUSINESS")) {
                ebanking.model.users.Business business = (ebanking.model.users.Business) user;
                details = business.getBusinessName();
            }
            model.addRow(new Object[]{user.getUserId(), user.getUsername(), user.getUserType(), details});
        });

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(LIGHT_BG);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        JButton createUserButton = createStyledButton("+ Create User", new Color(46, 204, 113));
        createUserButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                createUser(model);
            }
        });

        JButton deleteUserButton = createStyledButton("Delete User", new Color(231, 76, 60));
        deleteUserButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                deleteUser(table, model);
            }
        });

        buttonPanel.add(createUserButton);
        buttonPanel.add(deleteUserButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAccountsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] columnNames = {"Account Number", "Owner", "Balance (€)", "Type"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        controller.getBankService().getAccountDAO().getEntities().forEach(acc -> {
            model.addRow(new Object[]{
                    acc.getAccountNumber(),
                    acc.getOwner().getUsername(),
                    String.format("%.2f", acc.getBalance()),
                    acc.getClass().getSimpleName()
            });
        });

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(LIGHT_BG);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        JButton createAccountButton = createStyledButton("+ Create Account", new Color(46, 204, 113));
        createAccountButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                createAccountForUser(model);
            }
        });

        JButton deleteAccountButton = createStyledButton("Delete Account", new Color(231, 76, 60));
        deleteAccountButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                deleteAccountForUser(table, model);
            }
        });

        buttonPanel.add(createAccountButton);
        buttonPanel.add(deleteAccountButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBillsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columnNames = {"Bill ID", "Amount", "Due Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);

        controller.getBankService().getBillDAO().getEntities().forEach(bill -> {
            model.addRow(new Object[]{
                    bill.getBillId(),
                    String.format("€%.2f", bill.getAmount()),
                    bill.getDueDate(),
                    bill.getIsPaid() ? "PAID" : "UNPAID"
            });
        });

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(35);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columnNames = {"Order ID", "Next Execution", "Frequency", "Status"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);

        controller.getBankService().getStandingOrderDAO().getEntities().forEach(order -> {
            String status;
            if (order.isActive()) {
                status = "ACTIVE";
            } else if (order.getEndDate() != null && controller.getBankService().getSystemDate().isAfter(order.getEndDate())) {
                status = "COMPLETED";
            } else {
                status = "CANCELLED";
            }
            
            model.addRow(new Object[]{
                    order.getOrderId(),
                    order.getNextExecutionDate(),
                    order.getFrequencyInDays() + " days",
                    status
            });
        });

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(35);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    public void refreshData() {
        // Remove all components and rebuild the panel
        removeAll();
        initializeComponents();
        revalidate();
        repaint();
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 35));

        return button;
    }

    private void createUser(DefaultTableModel model) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // User Type
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("User Type:"), gbc);
        gbc.gridx = 1;
        String[] userTypes = {"PERSON", "BUSINESS"};
        JComboBox<String> typeCombo = new JComboBox<>(userTypes);
        panel.add(typeCombo, gbc);

        // Username
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15);
        panel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(15);
        panel.add(passwordField, gbc);

        // First Name (for Person)
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel firstNameLabel = new JLabel("First Name:");
        panel.add(firstNameLabel, gbc);
        gbc.gridx = 1;
        JTextField firstNameField = new JTextField(15);
        panel.add(firstNameField, gbc);

        // Last Name (for Person)
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lastNameLabel = new JLabel("Last Name:");
        panel.add(lastNameLabel, gbc);
        gbc.gridx = 1;
        JTextField lastNameField = new JTextField(15);
        panel.add(lastNameField, gbc);

        // Business Name (for Business)
        gbc.gridx = 0; gbc.gridy = 5;
        JLabel businessNameLabel = new JLabel("Business Name:");
        panel.add(businessNameLabel, gbc);
        gbc.gridx = 1;
        JTextField businessNameField = new JTextField(15);
        panel.add(businessNameField, gbc);

        // Show/Hide fields based on user type
        businessNameLabel.setVisible(false);
        businessNameField.setVisible(false);

        typeCombo.addActionListener(e -> {
            boolean isPerson = typeCombo.getSelectedItem().equals("PERSON");
            firstNameLabel.setVisible(isPerson);
            firstNameField.setVisible(isPerson);
            lastNameLabel.setVisible(isPerson);
            lastNameField.setVisible(isPerson);
            businessNameLabel.setVisible(!isPerson);
            businessNameField.setVisible(!isPerson);
        });

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Create New User",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String userType = (String) typeCombo.getSelectedItem();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Username and password cannot be empty.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            ebanking.model.users.User newUser = null;
            if (userType.equals("PERSON")) {
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                if (firstName.isEmpty() || lastName.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "First name and last name cannot be empty.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                newUser = controller.getBankService().createUser(
                        username, password,
                        ebanking.model.enums.UserType.PERSON,
                        firstName, lastName
                );
            } else {
                String businessName = businessNameField.getText().trim();
                if (businessName.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Business name cannot be empty.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                newUser = controller.getBankService().createUser(
                        username, password,
                        ebanking.model.enums.UserType.BUSINESS,
                        businessName
                );
            }

            if (newUser != null) {
                refreshUsersTable(model);
                JOptionPane.showMessageDialog(this,
                        "User created successfully!\nUser ID: " + newUser.getUserId(),
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to create user. Username may already exist.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteUser(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a user to delete.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String userId = (String) model.getValueAt(selectedRow, 0);
        String username = (String) model.getValueAt(selectedRow, 1);
        Object userTypeObj = model.getValueAt(selectedRow, 2);
        String userType = userTypeObj.toString();

        if (userType.equals("ADMIN")) {
            JOptionPane.showMessageDialog(this,
                    "Cannot delete admin users.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete user '" + username + "'?\n" +
                "This will also delete all their accounts, bills, and standing orders.\n" +
                "This action cannot be undone.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Show progress message
                System.out.println("Attempting to delete user: " + userId + " (" + username + ")");
                
                boolean success = controller.getBankService().deleteUser(userId);
                
                if (success) {
                    refreshUsersTable(model);
                    JOptionPane.showMessageDialog(this,
                            "User deleted successfully.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to delete user.\n\n" +
                            "Possible reasons:\n" +
                            "- User has unpaid bills\n" +
                            "- Business has issued unpaid bills\n\n" +
                            "Please check the console for details.",
                            "Cannot Delete User",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                System.err.println("Exception in deleteUser UI: " + ex.getMessage());
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Error deleting user: " + ex.getMessage() + "\n" +
                        "Exception type: " + ex.getClass().getName() + "\n" +
                        "Check console for full stack trace.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshUsersTable(DefaultTableModel model) {
        model.setRowCount(0);
        controller.getBankService().getUserDAO().getEntities().forEach(user -> {
            // Skip admin users
            if (user.getUserType().toString().equals("ADMIN")) {
                return;
            }
            
            String details = "";
            if (user.getUserType().toString().equals("PERSON")) {
                ebanking.model.users.Person person = (ebanking.model.users.Person) user;
                details = person.getFirstName() + " " + person.getLastName();
            } else if (user.getUserType().toString().equals("BUSINESS")) {
                ebanking.model.users.Business business = (ebanking.model.users.Business) user;
                details = business.getBusinessName();
            }
            model.addRow(new Object[]{user.getUserId(), user.getUsername(), user.getUserType(), details});
        });
    }

    private void createAccountForUser(DefaultTableModel model) {
        // Get all non-admin users
        java.util.List<ebanking.model.users.User> users = new java.util.ArrayList<>();
        controller.getBankService().getUserDAO().getEntities().forEach(user -> {
            if (user.getUserType() != ebanking.model.enums.UserType.ADMIN) {
                users.add(user);
            }
        });

        if (users.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No users available. Create a user first.",
                    "No Users",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Create selection dialog
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // User selection
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Select User:"), gbc);
        gbc.gridx = 1;
        String[] userOptions = users.stream()
                .map(u -> u.getUserId() + " - " + u.getUsername())
                .toArray(String[]::new);
        JComboBox<String> userCombo = new JComboBox<>(userOptions);
        panel.add(userCombo, gbc);

        // Initial balance
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Initial Balance (€):"), gbc);
        gbc.gridx = 1;
        JTextField balanceField = new JTextField(15);
        balanceField.setText("0.00");
        panel.add(balanceField, gbc);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Create Account for User",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                int selectedIndex = userCombo.getSelectedIndex();
                ebanking.model.users.User selectedUser = users.get(selectedIndex);
                double initialBalance = Double.parseDouble(balanceField.getText().trim());

                if (initialBalance < 0) {
                    JOptionPane.showMessageDialog(this,
                            "Initial balance cannot be negative.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Set session user temporarily
                controller.getBankService().getAuthService().setSessionUser(selectedUser);
                
                // Create account
                ebanking.model.accounts.Account newAccount = 
                    controller.getBankService().createUserAccount(initialBalance);

                if (newAccount != null) {
                    controller.getBankService().getAccountDAO().save();
                    refreshAccountsTable(model);
                    JOptionPane.showMessageDialog(this,
                            "Account created successfully!\nAccount Number: " + newAccount.getAccountNumber(),
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to create account.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid balance amount.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteAccountForUser(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an account to delete.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String accountNumber = (String) model.getValueAt(selectedRow, 0);
        String ownerUsername = (String) model.getValueAt(selectedRow, 1);

        // Find the account
        ebanking.model.accounts.Account accountToDelete = null;
        for (ebanking.model.accounts.Account acc : controller.getBankService().getAccountDAO().getEntities()) {
            if (acc.getAccountNumber().equals(accountNumber)) {
                accountToDelete = acc;
                break;
            }
        }

        if (accountToDelete == null) {
            JOptionPane.showMessageDialog(this,
                    "Account not found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if balance is zero
        if (accountToDelete.getBalance() > 0) {
            JOptionPane.showMessageDialog(this,
                    "Cannot delete account with positive balance.\n" +
                    "Current balance: €" + String.format("%.2f", accountToDelete.getBalance()),
                    "Cannot Delete",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete account '" + accountNumber + "'?\n" +
                "Owner: " + ownerUsername + "\n" +
                "This action cannot be undone.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            controller.getBankService().getAccountDAO().getEntities().remove(accountToDelete);
            controller.getBankService().getAccountDAO().save();
            refreshAccountsTable(model);
            JOptionPane.showMessageDialog(this,
                    "Account deleted successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void refreshAccountsTable(DefaultTableModel model) {
        model.setRowCount(0);
        controller.getBankService().getAccountDAO().getEntities().forEach(acc -> {
            model.addRow(new Object[]{
                    acc.getAccountNumber(),
                    acc.getOwner().getUsername(),
                    String.format("%.2f", acc.getBalance()),
                    acc.getClass().getSimpleName()
            });
        });
    }
}