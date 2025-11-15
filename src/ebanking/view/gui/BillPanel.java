package ebanking.view.gui;

import ebanking.controllers.SwingController;
import ebanking.model.bill.Bill;
import ebanking.model.accounts.Account;
import ebanking.model.users.User;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class BillPanel extends JPanel {

    private final SwingController controller;
    private final User user;
    private final boolean isIssuer;
    private JTable billTable;
    private DefaultTableModel tableModel;

    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color LIGHT_BG = new Color(245, 247, 250);
    private static final Color DARK_COLOR = new Color(44, 62, 80);

    public BillPanel(SwingController controller, User user, boolean isIssuer) {
        this.controller = controller;
        this.user = user;
        this.isIssuer = isIssuer;

        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);

        initializeComponents();
        refreshData();
    }

    private void initializeComponents() {
        add(createTopBar(), BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new BorderLayout(15, 15));
        mainContent.setBackground(LIGHT_BG);
        mainContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        if (isIssuer) {
            JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                    createBillForm(), createTablePanel());
            split.setResizeWeight(0.4);
            split.setBorder(null);
            mainContent.add(split, BorderLayout.CENTER);
        } else {
            mainContent.add(createTablePanel(), BorderLayout.CENTER);
            mainContent.add(createPayButtonPanel(), BorderLayout.SOUTH);
        }

        add(mainContent, BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }
    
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

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LIGHT_BG),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        String title = isIssuer ? "Bill Management" : "My Bills";
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DARK_COLOR);

        JButton backButton = createButton("Back", PRIMARY_COLOR);
        backButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.showDashboard();
            }
        });

        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(backButton, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createBillForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(LIGHT_BG, 2),
                "Create New Bill",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel amtLabel = new JLabel("Amount (€):");
        amtLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(amtLabel, gbc);

        gbc.gridx = 1;
        JTextField amountField = new JTextField(15);
        amountField.setPreferredSize(new Dimension(0, 35));
        form.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel ibanLabel = new JLabel("Payer IBAN:");
        ibanLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(ibanLabel, gbc);

        gbc.gridx = 1;
        JPanel ibanPanel = new JPanel(new BorderLayout(5, 0));
        ibanPanel.setBackground(Color.WHITE);
        JTextField ibanField = new JTextField(15);
        ibanField.setPreferredSize(new Dimension(0, 35));
        JButton browseButton = new JButton("Browse Users");
        browseButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        browseButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        browseButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                showUserSelectionDialog(ibanField);
            }
        });
        ibanPanel.add(ibanField, BorderLayout.CENTER);
        ibanPanel.add(browseButton, BorderLayout.EAST);
        form.add(ibanPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel dateLabel = new JLabel("Due Date:");
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(dateLabel, gbc);

        gbc.gridx = 1;
        JTextField dateField = new JTextField("2025-12-31", 15);
        dateField.setPreferredSize(new Dimension(0, 35));
        form.add(dateField, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        JButton createButton = createStyledButton("Create Bill", SUCCESS_COLOR);
        createButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                try {
                    double amount = Double.parseDouble(amountField.getText());
                    String iban = ibanField.getText().trim();
                    String date = dateField.getText().trim();

                    if (iban.isEmpty() || date.isEmpty()) {
                        controller.showErrorMessage("Please fill all fields.");
                        return;
                    }
                    
                    // Validate due date is not in the past
                    java.time.LocalDate dueDate = java.time.LocalDate.parse(date);
                    if (dueDate.isBefore(controller.getBankService().getSystemDate())) {
                        controller.showErrorMessage("Due date cannot be before current system date (" + 
                            controller.getBankService().getSystemDate() + ").");
                        return;
                    }

                    Bill bill = controller.getBankService().createNewBill(amount, iban, date);
                    if (bill != null) {
                        controller.showSuccessMessage("Bill created: " + bill.getBillId());
                        refreshData();
                        amountField.setText("");
                        ibanField.setText("");
                        dateField.setText(controller.getBankService().getSystemDate().toString());
                    } else {
                        controller.showErrorMessage("Failed to create bill.");
                    }
                } catch (NumberFormatException ex) {
                    controller.showErrorMessage("Invalid amount format.");
                } catch (java.time.format.DateTimeParseException ex) {
                    controller.showErrorMessage("Invalid date format. Use YYYY-MM-DD.");
                }
            }
        });
        form.add(createButton, gbc);

        return form;
    }

    /**
     * Show dialog to select an account for bill payment
     */
    private Account showAccountSelectionDialog(List<Account> accounts, Bill bill) {
        JDialog dialog = new JDialog(controller.getMainFrame(), "Select Payment Account", true);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.setSize(650, 450);
        dialog.setLocationRelativeTo(controller.getMainFrame());

        // Top panel with bill information
        JPanel billInfoPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        billInfoPanel.setBackground(new Color(245, 247, 250));
        billInfoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(LIGHT_BG, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel billIdLabel = new JLabel("Bill ID:");
        billIdLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel billIdValue = new JLabel(bill.getBillId());
        billIdValue.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel issuerLabel = new JLabel("Issuer:");
        issuerLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        String issuerName = bill.getIssuer() instanceof ebanking.model.users.Business ? 
            ((ebanking.model.users.Business) bill.getIssuer()).getBusinessName() : 
            bill.getIssuer().getUsername();
        JLabel issuerValue = new JLabel(issuerName);
        issuerValue.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel amountValue = new JLabel("€" + String.format("%.2f", bill.getAmount()));
        amountValue.setFont(new Font("Segoe UI", Font.BOLD, 16));
        amountValue.setForeground(DANGER_COLOR);

        billInfoPanel.add(billIdLabel);
        billInfoPanel.add(billIdValue);
        billInfoPanel.add(issuerLabel);
        billInfoPanel.add(issuerValue);
        billInfoPanel.add(amountLabel);
        billInfoPanel.add(amountValue);

        // Accounts list panel
        JPanel accountsPanel = new JPanel();
        accountsPanel.setLayout(new BoxLayout(accountsPanel, BoxLayout.Y_AXIS));
        accountsPanel.setBackground(Color.WHITE);
        accountsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        final Account[] selectedAccount = {null};
        ButtonGroup buttonGroup = new ButtonGroup();

        for (Account acc : accounts) {
            JPanel accountCard = createAccountCard(acc, bill.getAmount(), buttonGroup, selectedAccount);
            accountsPanel.add(accountCard);
            accountsPanel.add(Box.createVerticalStrut(10));
        }

        JScrollPane scrollPane = new JScrollPane(accountsPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(LIGHT_BG, 2),
            "Select Payment Account",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14)
        ));

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton payButton = createStyledButton("Pay Bill", SUCCESS_COLOR);
        payButton.addActionListener(e -> {
            if (selectedAccount[0] != null) {
                dialog.dispose();
            } else {
                controller.showWarningMessage("Please select an account.");
            }
        });

        JButton cancelButton = createStyledButton("Cancel", DANGER_COLOR);
        cancelButton.addActionListener(e -> {
            selectedAccount[0] = null;
            dialog.dispose();
        });

        buttonPanel.add(payButton);
        buttonPanel.add(cancelButton);

        // Add components to dialog
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contentPanel.add(billInfoPanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(contentPanel);
        dialog.setVisible(true);

        return selectedAccount[0];
    }

    /**
     * Create an account card for selection
     */
    private JPanel createAccountCard(Account acc, double billAmount, ButtonGroup buttonGroup, Account[] selectedAccount) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(LIGHT_BG, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        // Radio button
        JRadioButton radioButton = new JRadioButton();
        radioButton.setBackground(Color.WHITE);
        radioButton.addActionListener(e -> selectedAccount[0] = acc);
        buttonGroup.add(radioButton);
        
        // If first account, select it by default
        if (buttonGroup.getButtonCount() == 1) {
            radioButton.setSelected(true);
            selectedAccount[0] = acc;
        }

        // Account info panel
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);

        JLabel accountLabel = new JLabel(acc.getAccountNumber());
        accountLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        accountLabel.setForeground(DARK_COLOR);

        JLabel balanceLabel = new JLabel("Balance: €" + String.format("%.2f", acc.getBalance()));
        balanceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Check if sufficient funds
        boolean sufficientFunds = acc.getBalance() >= billAmount;
        if (sufficientFunds) {
            balanceLabel.setForeground(SUCCESS_COLOR);
        } else {
            balanceLabel.setForeground(DANGER_COLOR);
            radioButton.setEnabled(false);
        }

        JLabel afterLabel = new JLabel("After payment: €" + String.format("%.2f", acc.getBalance() - billAmount));
        afterLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        afterLabel.setForeground(new Color(120, 120, 120));

        infoPanel.add(accountLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(balanceLabel);
        if (sufficientFunds) {
            infoPanel.add(Box.createVerticalStrut(3));
            infoPanel.add(afterLabel);
        } else {
            JLabel insufficientLabel = new JLabel("Insufficient funds");
            insufficientLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            insufficientLabel.setForeground(DANGER_COLOR);
            infoPanel.add(Box.createVerticalStrut(3));
            infoPanel.add(insufficientLabel);
        }

        card.add(radioButton, BorderLayout.WEST);
        card.add(infoPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Show dialog to select a user and their IBAN
     */
    private void showUserSelectionDialog(JTextField ibanField) {
        JDialog dialog = new JDialog(controller.getMainFrame(), "Select User", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(700, 500);
        dialog.setLocationRelativeTo(controller.getMainFrame());

        // Create table with user information
        String[] columnNames = {"Username", "Name", "Type", "User ID"};
        DefaultTableModel userTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Populate table with users (one row per user, not per account)
        List<User> allUsers = controller.getBankService().getUserDAO().getEntities();
        for (User u : allUsers) {
            // Skip business users and admin users
            if (u.getUserType() == ebanking.model.enums.UserType.PERSON) {
                String name = "";
                if (u instanceof ebanking.model.users.Person) {
                    ebanking.model.users.Person person = (ebanking.model.users.Person) u;
                    name = person.getFirstName() + " " + person.getLastName();
                }
                
                userTableModel.addRow(new Object[]{
                    u.getUsername(),
                    name,
                    u.getUserType().toString(),
                    u.getUserId()
                });
            }
        }

        JTable userTable = new JTable(userTableModel);
        userTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userTable.setRowHeight(30);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        userTable.getTableHeader().setBackground(LIGHT_BG);

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton selectButton = createStyledButton("Select", SUCCESS_COLOR);
        selectButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow >= 0) {
                String userId = (String) userTableModel.getValueAt(selectedRow, 3);
                ibanField.setText(userId);
                dialog.dispose();
            } else {
                controller.showWarningMessage("Please select a user.");
            }
        });

        JButton cancelButton = createStyledButton("Cancel", DANGER_COLOR);
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);

        // Add components to dialog
        JLabel titleLabel = new JLabel("Select a user to issue a bill:");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        dialog.add(titleLabel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(LIGHT_BG, 2),
                isIssuer ? "Issued Bills" : "My Unpaid Bills",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14)
        ));

        String[] columnNames = {"Bill ID", "Amount (€)", "Due Date", "Issuer", "Payer", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        billTable = new JTable(tableModel);
        billTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        billTable.setRowHeight(35);
        billTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        billTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        billTable.getTableHeader().setBackground(LIGHT_BG);
        billTable.setShowGrid(false);

        // Custom renderer for status column
        billTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                setFont(new Font("Segoe UI", Font.BOLD, 12));

                if (!isSelected) {
                    if ("PAID".equals(value)) {
                        setForeground(SUCCESS_COLOR);
                    } else {
                        setForeground(DANGER_COLOR);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(billTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(LIGHT_BG));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPayButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBackground(LIGHT_BG);

        JButton payButton = createStyledButton("Pay Selected Bill", SUCCESS_COLOR);
        payButton.setPreferredSize(new Dimension(200, 40));
        payButton.addActionListener(e -> payBill());

        panel.add(payButton);
        return panel;
    }

    private void payBill() {
        int selectedRow = billTable.getSelectedRow();
        if (selectedRow == -1) {
            controller.showWarningMessage("Please select a bill to pay.");
            return;
        }

        String billId = (String) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 5);

        if ("PAID".equals(status)) {
            controller.showWarningMessage("This bill is already paid.");
            return;
        }

        Bill bill = controller.getBankService().getBillDAO().getEntity(billId);
        if (bill == null) {
            controller.showErrorMessage("Bill not found.");
            return;
        }

        List<Account> accounts = controller.getBankService().getUserAccounts();
        if (accounts.isEmpty()) {
            controller.showErrorMessage("You don't have any accounts.");
            return;
        }

        // Show account selection dialog
        Account selectedAccount = showAccountSelectionDialog(accounts, bill);
        
        if (selectedAccount != null) {
            Account account = selectedAccount;

            if (controller.getBankService().initiateBillPayment(bill, account)) {
                controller.showSuccessMessage(
                        "Bill paid successfully!\n" +
                                "Bill ID: " + billId + "\n" +
                                "Amount: €" + String.format("%.2f", bill.getAmount()) + "\n" +
                                "New Balance: €" + String.format("%.2f", account.getBalance())
                );
                refreshData();
                controller.refreshDashboard(); // Refresh dashboard to show payment in recent activity
            } else {
                controller.showErrorMessage("Payment failed. Insufficient funds or error occurred.");
            }
        }
    }

    public void refreshData() {
        tableModel.setRowCount(0);

        List<Bill> bills;
        if (isIssuer) {
            // Filter bills for this issuer
            bills = new java.util.ArrayList<>();
            List<Bill> allBills = controller.getBankService().getBillDAO().getEntities();
            for (Bill b : allBills) {
                if (b.getIssuer().getUserId().equals(user.getUserId())) {
                    bills.add(b);
                }
            }
        } else {
            bills = controller.getBankService().getUserBills();
        }

        for (Bill bill : bills) {
            tableModel.addRow(new Object[]{
                    bill.getBillId(),
                    String.format("%.2f", bill.getAmount()),
                    bill.getDueDate(),
                    bill.getIssuer().getBusinessName(),
                    bill.getPayerUserId(),
                    bill.getIsPaid() ? "PAID" : "UNPAID"
            });
        }
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(180, 40));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }
}