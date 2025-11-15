package ebanking.view.gui;

import ebanking.controllers.SwingController;
import ebanking.model.orders.StandingOrder;
import ebanking.model.accounts.Account;
import ebanking.model.users.User;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class StandingOrderPanel extends JPanel {

    private final SwingController controller;
    private final User user;
    private JTable orderTable;
    private DefaultTableModel tableModel;

    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color LIGHT_BG = new Color(245, 247, 250);
    private static final Color DARK_COLOR = new Color(44, 62, 80);

    public StandingOrderPanel(SwingController controller, User user) {
        this.controller = controller;
        this.user = user;
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        initializeComponents();
        refreshData();
    }

    private void initializeComponents() {
        add(createTopBar(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                createOrderForm(), createTablePanel());
        split.setResizeWeight(0.5);
        split.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(split, BorderLayout.CENTER);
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

        JLabel title = new JLabel("Standing Orders");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(DARK_COLOR);

        JButton backButton = createButton("Back", PRIMARY_COLOR);
        backButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.showDashboard();
            }
        });

        topBar.add(title, BorderLayout.WEST);
        topBar.add(backButton, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createOrderForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Create Standing Order"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        List<Account> accounts = controller.getBankService().getUserAccounts();
        ebanking.model.users.User currentUser = controller.getBankService().getCurrentUser();
        boolean isPersonUser = currentUser.getUserType() == ebanking.model.enums.UserType.PERSON;

        // Order Type Selection
        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Order Type:"), gbc);
        gbc.gridx = 1;
        // Recurring Payment only available for person users (they pay bills)
        String[] orderTypes = isPersonUser ? 
            new String[]{"Simple Transfer", "Interbank Transfer", "Recurring Payment"} :
            new String[]{"Simple Transfer", "Interbank Transfer"};
        JComboBox<String> typeCombo = new JComboBox<>(orderTypes);
        typeCombo.setPreferredSize(new Dimension(250, 35));
        form.add(typeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("From Account:"), gbc);
        gbc.gridx = 1;
        // Show account with balance
        String[] accountsWithBalance = new String[accounts.size()];
        for (int i = 0; i < accounts.size(); i++) {
            Account acc = accounts.get(i);
            accountsWithBalance[i] = acc.getAccountNumber() + " (Balance: €" + String.format("%.2f", acc.getBalance()) + ")";
        }
        JComboBox<String> sourceCombo = new JComboBox<>(accountsWithBalance);
        sourceCombo.setPreferredSize(new Dimension(250, 35));
        form.add(sourceCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel targetLabel = new JLabel("To Account (IBAN):");
        form.add(targetLabel, gbc);
        gbc.gridx = 1;
        
        // Create a panel with CardLayout to switch between different input types
        JPanel targetPanel = new JPanel(new CardLayout());
        targetPanel.setPreferredSize(new Dimension(250, 35));
        
        // Text field for Interbank Transfer with placeholder
        JTextField targetField = new JTextField(15);
        targetField.setPreferredSize(new Dimension(250, 35));
        targetField.setToolTipText("Enter IBAN starting with GR (SEPA) or US (SWIFT)");
        targetField.setForeground(Color.GRAY);
        targetField.setText("e.g., GR1234567890 or US9876543210");
        
        // Add focus listener to clear placeholder
        targetField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (targetField.getText().equals("e.g., GR1234567890 or US9876543210")) {
                    targetField.setText("");
                    targetField.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (targetField.getText().isEmpty()) {
                    targetField.setForeground(Color.GRAY);
                    targetField.setText("e.g., GR1234567890 or US9876543210");
                }
            }
        });
        
        // Account selector for Simple Transfer
        JComboBox<String> accountCombo = new JComboBox<>();
        accountCombo.setPreferredSize(new Dimension(250, 35));
        
        // Add listener to source combo to update target account combo (exclude source account)
        sourceCombo.addActionListener(srcEvent -> {
            if (typeCombo.getSelectedIndex() == 0) { // Only for Simple Transfer
                String sourceSelection = (String) sourceCombo.getSelectedItem();
                if (sourceSelection != null) {
                    String sourceAcc = sourceSelection.split(" ")[0];
                    populateAccountComboExcluding(accountCombo, sourceAcc);
                }
            }
        });
        
        // Initial population (exclude first account if exists)
        if (sourceCombo.getItemCount() > 0) {
            String sourceSelection = (String) sourceCombo.getItemAt(0);
            String sourceAcc = sourceSelection.split(" ")[0];
            populateAccountComboExcluding(accountCombo, sourceAcc);
        }
        
        // Bill selector for Recurring Payment
        JComboBox<String> billCombo = new JComboBox<>();
        billCombo.setPreferredSize(new Dimension(250, 35));
        
        targetPanel.add(accountCombo, "accountCombo");
        targetPanel.add(targetField, "textField");
        targetPanel.add(billCombo, "billCombo");
        
        // Show accountCombo by default (Simple Transfer is default)
        CardLayout cardLayout = (CardLayout) targetPanel.getLayout();
        cardLayout.show(targetPanel, "accountCombo");
        
        form.add(targetPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        form.add(new JLabel("Amount (€):"), gbc);
        gbc.gridx = 1;
        JTextField amountField = new JTextField("0.00", 15);
        amountField.setPreferredSize(new Dimension(250, 35));
        form.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        form.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        JTextField descField = new JTextField("Monthly Payment", 15);
        descField.setPreferredSize(new Dimension(250, 35));
        form.add(descField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        form.add(new JLabel("Start Date:"), gbc);
        gbc.gridx = 1;
        JTextField dateField = new JTextField(controller.getBankService().getSystemDate().toString(), 15);
        dateField.setPreferredSize(new Dimension(250, 35));
        form.add(dateField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        form.add(new JLabel("Frequency (days):"), gbc);
        gbc.gridx = 1;
        JSpinner freqSpinner = new JSpinner(new SpinnerNumberModel(30, 1, 365, 1));
        freqSpinner.setPreferredSize(new Dimension(250, 35));
        form.add(freqSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        form.add(new JLabel("End Date (optional):"), gbc);
        gbc.gridx = 1;
        JTextField endDateField = new JTextField("", 15);
        endDateField.setPreferredSize(new Dimension(250, 35));
        endDateField.setToolTipText("Leave empty for indefinite, or enter YYYY-MM-DD");
        form.add(endDateField, gbc);

        // Update label and fields based on order type
        typeCombo.addActionListener(e -> {
            int selectedIndex = typeCombo.getSelectedIndex();
            CardLayout cl = (CardLayout) targetPanel.getLayout();
            
            if (selectedIndex == 0) { // Simple Transfer
                targetLabel.setText("To Account:");
                cl.show(targetPanel, "accountCombo");
                // Refresh account combo excluding source account
                String sourceSelection = (String) sourceCombo.getSelectedItem();
                if (sourceSelection != null) {
                    String sourceAcc = sourceSelection.split(" ")[0];
                    populateAccountComboExcluding(accountCombo, sourceAcc);
                }
            } else if (selectedIndex == 1) { // Interbank Transfer
                targetLabel.setText("To External IBAN:");
                cl.show(targetPanel, "textField");
            } else { // Recurring Payment
                targetLabel.setText("Select Bill/Business:");
                cl.show(targetPanel, "billCombo");
                
                // Populate bill combo with user's unpaid bills
                billCombo.removeAllItems();
                List<ebanking.model.bill.Bill> bills = controller.getBankService().getUserBills();
                if (bills.isEmpty()) {
                    billCombo.addItem("No bills available");
                } else {
                    for (ebanking.model.bill.Bill bill : bills) {
                        String businessName = bill.getIssuer().getBusinessName();
                        String billInfo = String.format("%s - €%.2f (Due: %s)", 
                            businessName, bill.getAmount(), bill.getDueDate());
                        billCombo.addItem(billInfo);
                    }
                    
                    // Auto-populate amount when bill is selected
                    billCombo.addActionListener(billSelectEvent -> {
                        int idx = billCombo.getSelectedIndex();
                        if (idx >= 0 && idx < bills.size()) {
                            ebanking.model.bill.Bill bill = bills.get(idx);
                            amountField.setText(String.format("%.2f", bill.getAmount()));
                            descField.setText("Recurring payment to " + bill.getIssuer().getBusinessName());
                        }
                    });
                    
                    // Set initial values from first bill
                    if (!bills.isEmpty()) {
                        ebanking.model.bill.Bill firstBill = bills.get(0);
                        amountField.setText(String.format("%.2f", firstBill.getAmount()));
                        descField.setText("Recurring payment to " + firstBill.getIssuer().getBusinessName());
                    }
                }
            }
            targetPanel.revalidate();
            targetPanel.repaint();
        });

        gbc.gridx = 1; gbc.gridy = 8;
        JButton createButton = createStyledButton("Create Order", SUCCESS_COLOR);
        createButton.addActionListener(e -> {
            try {
                int orderTypeIndex = typeCombo.getSelectedIndex();
                String sourceSelection = (String) sourceCombo.getSelectedItem();
                // Extract account number from "ACCOUNT123 (Balance: €100.00)" format
                String sourceAcc = sourceSelection.split(" ")[0];
                
                double amount = Double.parseDouble(amountField.getText());
                String desc = descField.getText();
                LocalDate startDate = LocalDate.parse(dateField.getText());
                LocalDate systemDate = controller.getBankService().getSystemDate();
                int frequency = (int) freqSpinner.getValue();
                
                // Validate start date is not in the past
                if (startDate.isBefore(systemDate)) {
                    JOptionPane.showMessageDialog(this,
                        "Start date cannot be before current system date (" + systemDate + ").",
                        "Invalid Date",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Parse optional end date
                LocalDate endDate = null;
                String endDateText = endDateField.getText().trim();
                if (!endDateText.isEmpty()) {
                    endDate = LocalDate.parse(endDateText);
                    if (endDate.isBefore(startDate)) {
                        controller.showErrorMessage("End date cannot be before start date.");
                        return;
                    }
                }

                Account source = controller.getBankService().getUserAccountById(sourceAcc);
                StandingOrder order = null;

                if (source != null) {
                    switch (orderTypeIndex) {
                        case 0: // Simple Transfer
                            String targetSelection = (String) accountCombo.getSelectedItem();
                            if (targetSelection != null) {
                                // Extract account number from selection
                                String targetAcc = targetSelection.split(" ")[0];
                                Account target = controller.getBankService().getAccountDAO().getEntity(targetAcc);
                                
                                if (target != null) {
                                    order = controller.getBankService()
                                            .createNewStandingOrder(source, target, amount, desc, startDate, frequency, endDate);
                                } else {
                                    controller.showErrorMessage("Target account not found.");
                                    return;
                                }
                            } else {
                                controller.showErrorMessage("Please select a target account.");
                                return;
                            }
                            break;

                        case 1: // Interbank Transfer
                            String targetIban = targetField.getText().trim();
                            // Check if it's not the placeholder text
                            if (targetIban.isEmpty() || targetIban.equals("e.g., GR1234567890 or US9876543210")) {
                                controller.showErrorMessage("Please enter a valid external IBAN (GR for SEPA or US for SWIFT).");
                                return;
                            }
                            if (targetIban.length() >= 2) {
                                order = controller.getBankService()
                                        .createInterbankStandingOrder(source, targetIban, amount, desc, startDate, frequency, endDate);
                            } else {
                                controller.showErrorMessage("Invalid IBAN format.");
                                return;
                            }
                            break;

                        case 2: // Recurring Payment
                            List<ebanking.model.bill.Bill> userBills = controller.getBankService().getUserBills();
                            int selectedBillIndex = billCombo.getSelectedIndex();
                            
                            if (userBills.isEmpty() || selectedBillIndex < 0) {
                                controller.showErrorMessage("Please select a valid bill.");
                                return;
                            }
                            
                            ebanking.model.bill.Bill selectedBill = userBills.get(selectedBillIndex);
                            
                            // Get the business account from the bill issuer
                            List<Account> systemAccounts = controller.getBankService().getAccountDAO().getEntities();
                            Account businessAccount = null;
                            for (Account acc : systemAccounts) {
                                if (acc.getOwner().getUserId().equals(selectedBill.getIssuer().getUserId())) {
                                    businessAccount = acc;
                                    break;
                                }
                            }
                            
                            if (businessAccount != null) {
                                // Use the bill amount as default, but allow user override
                                double recurringAmount = amount > 0 ? amount : selectedBill.getAmount();
                                String recurringDesc = desc.isEmpty() ? 
                                    "Recurring payment to " + selectedBill.getIssuer().getBusinessName() : desc;
                                
                                order = controller.getBankService()
                                        .createRecurringPaymentOrder(source, businessAccount, recurringAmount, recurringDesc, startDate, frequency, endDate);
                            } else {
                                controller.showErrorMessage("Business account not found for selected bill.");
                                return;
                            }
                            break;
                    }

                    if (order != null) {
                        controller.getBankService().getStandingOrderDAO().save(); // Save to disk
                        controller.showSuccessMessage("Standing order created! ID: " + order.getOrderId());
                        refreshData();
                        amountField.setText("0.00");
                        targetField.setText("");
                    } else {
                        controller.showErrorMessage("Failed to create order.");
                    }
                } else {
                    controller.showErrorMessage("Source account not found.");
                }
            } catch (Exception ex) {
                controller.showErrorMessage("Error: " + ex.getMessage());
            }
        });
        form.add(createButton, gbc);

        return form;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("My Standing Orders"));

        String[] columnNames = {"Order ID", "Type", "Amount", "Next Execution", "Frequency", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderTable = new JTable(tableModel);
        orderTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        orderTable.setRowHeight(35);
        orderTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(orderTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelButton = createStyledButton("Cancel Selected", DANGER_COLOR);
        cancelButton.addActionListener(e -> cancelOrder());
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void cancelOrder() {
        int row = orderTable.getSelectedRow();
        if (row != -1) {
            String orderId = (String) tableModel.getValueAt(row, 0);
            StandingOrder order = controller.getBankService().getStandingOrderDAO().getEntity(orderId);

            if (order != null && controller.showConfirmDialog("Cancel this standing order?")) {
                order.cancelOrder();
                controller.getBankService().getStandingOrderDAO().save(); // Save changes to disk
                controller.showSuccessMessage("Order cancelled.");
                refreshData(); // Refresh the table view
            }
        } else {
            controller.showWarningMessage("Please select an order to cancel.");
        }
    }

    public void refreshData() {
        tableModel.setRowCount(0);

        // Get only current user's orders
        List<StandingOrder> orders = controller.getBankService().getUserStandingOrders();
        for (StandingOrder order : orders) {
            String orderTypeDisplay = switch (order.getOrderType()) {
                case SIMPLE_TRANSFER -> "Simple Transfer";
                case INTERBANK_TRANSFER -> "Interbank Transfer";
                case BILL_PAYMENT -> "Recurring Payment";
            };

            // Determine status
            String status;
            if (order.isActive()) {
                status = "ACTIVE";
            } else if (order.getEndDate() != null && controller.getBankService().getSystemDate().isAfter(order.getEndDate())) {
                status = "COMPLETED";
            } else {
                status = "CANCELLED";
            }

            tableModel.addRow(new Object[]{
                    order.getOrderId(),
                    orderTypeDisplay,
                    String.format("€%.2f", order.getAmount()),
                    order.getNextExecutionDate().toString(),
                    order.getFrequencyInDays() + " days",
                    status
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
        return button;
    }
    
    private void populateAccountComboExcluding(JComboBox<String> combo, String excludeAccountNumber) {
        combo.removeAllItems();
        List<Account> allAccounts = controller.getBankService().getAccountDAO().getEntities();
        for (Account acc : allAccounts) {
            // Skip the excluded account (source account)
            if (acc.getAccountNumber().equals(excludeAccountNumber)) {
                continue;
            }
            
            String displayText;
            if (acc.getOwner().getUserId().equals(user.getUserId())) {
                // Show balance for user's own accounts
                displayText = acc.getAccountNumber() + " - " + 
                             acc.getOwner().getUsername() + 
                             " (Balance: €" + String.format("%.2f", acc.getBalance()) + ")";
            } else {
                // Don't show balance for other users' accounts
                displayText = acc.getAccountNumber() + " - " + 
                             acc.getOwner().getUsername();
            }
            combo.addItem(displayText);
        }
    }
}