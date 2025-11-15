package ebanking.view.gui;

import ebanking.controllers.SwingController;
import ebanking.model.accounts.Account;
import ebanking.model.statement.Statement;
import ebanking.model.users.User;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Account Management Panel with modern table and CRUD operations
 */
public class AccountPanel extends JPanel {

    private final SwingController controller;
    private final User user;
    private JTable accountTable;
    private DefaultTableModel tableModel;
    private JButton backButton, createButton, deleteButton, viewStatementsButton;

    // Color scheme
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color DARK_COLOR = new Color(44, 62, 80);
    private static final Color LIGHT_BG = new Color(245, 247, 250);

    public AccountPanel(SwingController controller, User user) {
        this.controller = controller;
        this.user = user;

        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);

        initializeComponents();
        refreshData();
    }

    /**
     * Initialize all components
     */
    private void initializeComponents() {
        // Top bar
        add(createTopBar(), BorderLayout.NORTH);

        // Main content
        JPanel mainContent = new JPanel(new BorderLayout(15, 15));
        mainContent.setBackground(LIGHT_BG);
        mainContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Table panel
        mainContent.add(createTablePanel(), BorderLayout.CENTER);

        // Action buttons panel
        mainContent.add(createActionPanel(), BorderLayout.SOUTH);

        add(mainContent, BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }
    
    /**
     * Create footer with system date
     */
    private JPanel createFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(new Color(248, 249, 250));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        JLabel dateLabel = new JLabel("System Date: " + controller.getBankService().getSystemDate());
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dateLabel.setForeground(new Color(108, 117, 125));
        footer.add(dateLabel);
        
        return footer;
    }

    /**
     * Create top bar
     */
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LIGHT_BG),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        // Title
        JLabel titleLabel = new JLabel("Account Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DARK_COLOR);

        // Back button
        backButton = createButton("Back to Dashboard", PRIMARY_COLOR);
        backButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.showDashboard();
            }
        });

        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(backButton, BorderLayout.EAST);

        return topBar;
    }

    /**
     * Create table panel
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Table title
        JLabel tableTitle = new JLabel("Your Accounts");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tableTitle.setForeground(DARK_COLOR);
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        panel.add(tableTitle, BorderLayout.NORTH);

        // Create table
        String[] columnNames = {"Account Number", "Type", "Balance (€)", "Owner"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        accountTable = new JTable(tableModel);
        accountTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        accountTable.setRowHeight(40);
        accountTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        accountTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        accountTable.getTableHeader().setBackground(LIGHT_BG);
        accountTable.getTableHeader().setForeground(DARK_COLOR);
        accountTable.setShowGrid(false);
        accountTable.setIntercellSpacing(new Dimension(0, 0));

        // Custom renderer for balance column (right-aligned and colored)
        accountTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.RIGHT);
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                if (!isSelected) {
                    setForeground(SUCCESS_COLOR);
                }
                return c;
            }
        });

        // Custom renderer for alternating row colors
        accountTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(250, 250, 250));
                    }
                } else {
                    c.setBackground(new Color(220, 235, 255));
                }

                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(accountTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(LIGHT_BG));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Create action buttons panel
     */
    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setBackground(LIGHT_BG);

        createButton = createStyledButton("+ Create Account", SUCCESS_COLOR);
        createButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                createAccount();
            }
        });

        viewStatementsButton = createStyledButton("View Statements", PRIMARY_COLOR);
        viewStatementsButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                viewStatements();
            }
        });

        deleteButton = createStyledButton("Delete Account", DANGER_COLOR);
        deleteButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                deleteAccount();
            }
        });

        // Add selection listener to enable/disable buttons
        accountTable.getSelectionModel().addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    updateButtonStates();
                }
            }
        });

        panel.add(createButton);
        panel.add(viewStatementsButton);
        panel.add(deleteButton);

        return panel;
    }

    /**
     * Refresh table data
     */
    public void refreshData() {
        tableModel.setRowCount(0); // Clear existing rows

        List<Account> accounts = controller.getBankService().getUserAccounts();

        for (Account account : accounts) {
            String accountNumber = account.getAccountNumber();
            String type = accountNumber.startsWith("PTUC") ? "Personal" : "Business";
            String balance = String.format("%.2f", account.getBalance());
            String owner = user.getUsername();

            tableModel.addRow(new Object[]{accountNumber, type, balance, owner});
        }

        // Enable/disable buttons based on selection
        updateButtonStates();
    }

    /**
     * Update button states based on selection
     */
    private void updateButtonStates() {
        boolean hasSelection = accountTable.getSelectedRow() != -1;
        viewStatementsButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
        
        // Update button appearance when disabled
        if (!hasSelection) {
            viewStatementsButton.setBackground(PRIMARY_COLOR.darker().darker());
            deleteButton.setBackground(DANGER_COLOR.darker().darker());
        } else {
            viewStatementsButton.setBackground(PRIMARY_COLOR);
            deleteButton.setBackground(DANGER_COLOR);
        }
    }

    /**
     * Create a new account
     */
    private void createAccount() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel balanceLabel = new JLabel("Initial Balance (€):");
        JTextField balanceField = new JTextField("0.00");

        panel.add(balanceLabel);
        panel.add(balanceField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Create New Account",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                double initialBalance = Double.parseDouble(balanceField.getText());

                if (initialBalance < 0) {
                    controller.showErrorMessage("Initial balance cannot be negative.");
                    return;
                }

                Account newAccount = controller.getBankService().createUserAccount(initialBalance);

                if (newAccount != null) {
                    refreshData();
                    controller.refreshDashboard(); // Refresh dashboard to update account count
                    controller.showSuccessMessage(
                            "Account created successfully!\n" +
                                    "Account Number: " + newAccount.getAccountNumber() + "\n" +
                                    "Initial Balance: €" + String.format("%.2f", initialBalance)
                    );
                } else {
                    controller.showErrorMessage("Failed to create account.");
                }

            } catch (NumberFormatException e) {
                controller.showErrorMessage("Invalid amount format. Please enter a valid number.");
            }
        }
    }

    /**
     * View account statements
     */
    private void viewStatements() {
        int selectedRow = accountTable.getSelectedRow();
        if (selectedRow == -1) {
            controller.showWarningMessage("Please select an account first.");
            return;
        }

        String accountNumber = (String) tableModel.getValueAt(selectedRow, 0);
        Account account = controller.getBankService().getUserAccountById(accountNumber);

        if (account == null) {
            controller.showErrorMessage("Account not found.");
            return;
        }

        // Show statements in a dialog
        showStatementsDialog(account);
    }

    /**
     * Show statements dialog
     */
    private void showStatementsDialog(Account account) {
        JDialog dialog = new JDialog(controller.getMainFrame(), "Account Statements", true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(controller.getMainFrame());

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Header
        JLabel headerLabel = new JLabel(
                "Account: " + account.getAccountNumber() +
                        " | Balance: €" + String.format("%.2f", account.getBalance())
        );
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(headerLabel, BorderLayout.NORTH);

        // Table
        String[] columnNames = {"Date & Time", "Description", "Amount (€)", "Balance After (€)"};
        DefaultTableModel stmtModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable stmtTable = new JTable(stmtModel);
        stmtTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        stmtTable.setRowHeight(35);
        stmtTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        List<Statement> statements = account.getStatements();
        for (Statement stmt : statements) {
            stmtModel.addRow(new Object[]{
                    stmt.getDateTime(),
                    stmt.getDescription(),
                    String.format("%.2f", stmt.getAmount()),
                    String.format("%.2f", stmt.getBalanceAfter())
            });
        }

        if (statements.isEmpty()) {
            JLabel noDataLabel = new JLabel("No transactions yet", SwingConstants.CENTER);
            noDataLabel.setForeground(Color.GRAY);
            panel.add(noDataLabel, BorderLayout.CENTER);
        } else {
            JScrollPane scrollPane = new JScrollPane(stmtTable);
            panel.add(scrollPane, BorderLayout.CENTER);
        }

        // Close button
        JButton closeButton = createStyledButton("Close", PRIMARY_COLOR);
        closeButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dialog.dispose();
            }
        });
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(closeButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    /**
     * Delete account
     */
    private void deleteAccount() {
        int selectedRow = accountTable.getSelectedRow();
        if (selectedRow == -1) {
            controller.showWarningMessage("Please select an account to delete.");
            return;
        }

        String accountNumber = (String) tableModel.getValueAt(selectedRow, 0);
        String balance = (String) tableModel.getValueAt(selectedRow, 2);

        boolean confirm = controller.showConfirmDialog(
                "Are you sure you want to delete this account?\n\n" +
                        "Account: " + accountNumber + "\n" +
                        "Balance: €" + balance + "\n\n" +
                        "This action cannot be undone."
        );

        if (confirm) {
            if (controller.getBankService().deleteUserAccountById(accountNumber)) {
                refreshData();
                controller.refreshDashboard(); // Refresh dashboard to update account count
                controller.showSuccessMessage("Account deleted successfully.");
            } else {
                controller.showErrorMessage("Failed to delete account.");
            }
        }
    }

    /**
     * Create simple button
     */
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(200, 35));

        return button;
    }

    /**
     * Create styled button
     */
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(180, 40));

        return button;
    }
}