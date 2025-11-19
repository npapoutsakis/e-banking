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

    public AccountPanel(SwingController controller, User user) {
        this.controller = controller;
        this.user = user;

        setLayout(new BorderLayout());

        initializeComponents();
        refreshData();
    }

    /**
     * Initialize all components
     */
    private void initializeComponents() {
        add(createTopBar(), BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new BorderLayout(10, 10));
        mainContent.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        mainContent.add(createTablePanel(), BorderLayout.CENTER);
        mainContent.add(createActionPanel(), BorderLayout.SOUTH);

        add(mainContent, BorderLayout.CENTER);
    }

    /**
     * Create top bar
     */
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Account Management");

        backButton = new JButton("Back to Dashboard");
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
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel tableTitle = new JLabel("Your Accounts");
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
        accountTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(accountTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Create action buttons panel
     */
    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        createButton = new JButton("+ Create Account");
        createButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                createAccount();
            }
        });

        viewStatementsButton = new JButton("View Statements");
        viewStatementsButton.setEnabled(false);
        viewStatementsButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                viewStatements();
            }
        });

        deleteButton = new JButton("Delete Account");
        deleteButton.setEnabled(false);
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
            panel.add(noDataLabel, BorderLayout.CENTER);
        } else {
            JScrollPane scrollPane = new JScrollPane(stmtTable);
            panel.add(scrollPane, BorderLayout.CENTER);
        }

        // Close button
        JButton closeButton = new JButton("Close");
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

}