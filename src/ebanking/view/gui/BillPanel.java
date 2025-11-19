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

    public BillPanel(SwingController controller, User user, boolean isIssuer) {
        this.controller = controller;
        this.user = user;
        this.isIssuer = isIssuer;
        setLayout(new BorderLayout());
        initializeComponents();
        refreshData();
    }

    private void initializeComponents() {
        add(createTopBar(), BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new BorderLayout(10, 10));
        mainContent.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        if (isIssuer) {
            JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                    createBillForm(), createTablePanel());
            split.setResizeWeight(0.4);
            mainContent.add(split, BorderLayout.CENTER);
        } else {
            mainContent.add(createTablePanel(), BorderLayout.CENTER);
            mainContent.add(createPayButtonPanel(), BorderLayout.SOUTH);
        }

        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        String title = isIssuer ? "Bill Management" : "My Bills";
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> controller.showDashboard());

        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(backButton, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createBillForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Amount (€):"), gbc);

        gbc.gridx = 1;
        JTextField amountField = new JTextField(15);
        form.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Payer IBAN:"), gbc);

        gbc.gridx = 1;
        JPanel ibanPanel = new JPanel(new BorderLayout(5, 0));
        JTextField ibanField = new JTextField(15);
        JButton browseButton = new JButton("Browse Users");
        browseButton.addActionListener(e -> showUserSelectionDialog(ibanField));
        ibanPanel.add(ibanField, BorderLayout.CENTER);
        ibanPanel.add(browseButton, BorderLayout.EAST);
        form.add(ibanPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Due Date:"), gbc);

        gbc.gridx = 1;
        JTextField dateField = new JTextField("2025-12-31", 15);
        form.add(dateField, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        JButton createButton = new JButton("Create Bill");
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
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(controller.getMainFrame());

        JPanel billInfoPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        billInfoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String issuerName = bill.getIssuer() instanceof ebanking.model.users.Business ? 
            ((ebanking.model.users.Business) bill.getIssuer()).getBusinessName() : 
            bill.getIssuer().getUsername();

        billInfoPanel.add(new JLabel("Bill ID:"));
        billInfoPanel.add(new JLabel(bill.getBillId()));
        billInfoPanel.add(new JLabel("Issuer:"));
        billInfoPanel.add(new JLabel(issuerName));
        billInfoPanel.add(new JLabel("Amount:"));
        billInfoPanel.add(new JLabel("€" + String.format("%.2f", bill.getAmount())));

        JPanel accountsPanel = new JPanel();
        accountsPanel.setLayout(new BoxLayout(accountsPanel, BoxLayout.Y_AXIS));
        accountsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        final Account[] selectedAccount = {null};
        ButtonGroup buttonGroup = new ButtonGroup();

        for (Account acc : accounts) {
            JPanel accountCard = createAccountCard(acc, bill.getAmount(), buttonGroup, selectedAccount);
            accountsPanel.add(accountCard);
            accountsPanel.add(Box.createVerticalStrut(10));
        }

        JScrollPane scrollPane = new JScrollPane(accountsPanel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton payButton = new JButton("Pay Bill");
        payButton.addActionListener(e -> {
            if (selectedAccount[0] != null) {
                dialog.dispose();
            } else {
                controller.showWarningMessage("Please select an account.");
            }
        });

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> {
            selectedAccount[0] = null;
            dialog.dispose();
        });

        buttonPanel.add(payButton);
        buttonPanel.add(cancelButton);

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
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
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JRadioButton radioButton = new JRadioButton();
        radioButton.addActionListener(e -> selectedAccount[0] = acc);
        buttonGroup.add(radioButton);
        
        if (buttonGroup.getButtonCount() == 1) {
            radioButton.setSelected(true);
            selectedAccount[0] = acc;
        }

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        infoPanel.add(new JLabel(acc.getAccountNumber()));
        infoPanel.add(new JLabel("Balance: €" + String.format("%.2f", acc.getBalance())));
        infoPanel.add(new JLabel("After payment: €" + String.format("%.2f", acc.getBalance() - billAmount)));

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
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(controller.getMainFrame());

        String[] columnNames = {"Username", "Name", "Type", "User ID"};
        DefaultTableModel userTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<User> allUsers = controller.getBankService().getUserDAO().getEntities();
        for (User u : allUsers) {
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
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(userTable);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton selectButton = new JButton("Select");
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

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);

        JLabel titleLabel = new JLabel("Select a user to issue a bill:");
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        dialog.add(titleLabel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columnNames = {"Bill ID", "Amount (€)", "Due Date", "Issuer", "Payer", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        billTable = new JTable(tableModel);
        billTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(billTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPayButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton payButton = new JButton("Pay Selected Bill");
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

}