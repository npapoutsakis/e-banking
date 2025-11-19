package ebanking.view.gui;

import ebanking.controllers.SwingController;
import ebanking.model.accounts.Account;
import ebanking.model.users.User;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TransactionPanel extends JPanel {

    private final SwingController controller;
    private final User user;
    private JTabbedPane tabbedPane;

    public TransactionPanel(SwingController controller, User user) {
        this.controller = controller;
        this.user = user;
        setLayout(new BorderLayout());
        initializeComponents();
    }

    private void initializeComponents() {
        add(createTopBar(), BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabbedPane.addTab("Deposit", createDepositPanel());
        tabbedPane.addTab("Withdrawal", createWithdrawalPanel());
        tabbedPane.addTab("Transfer", createTransferPanel());
        tabbedPane.addTab("Inter-Bank", createInterBankPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Transactions");

        JButton backButton = new JButton("Back");
        backButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.showDashboard();
            }
        });

        topBar.add(title, BorderLayout.WEST);
        topBar.add(backButton, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createDepositPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Deposit Money");
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Account:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> accountCombo = new JComboBox<>();
        accountCombo.setPreferredSize(new Dimension(300, 35));
        refreshAccountComboWithBalance(accountCombo);
        panel.add(accountCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Amount (€):"), gbc);
        gbc.gridx = 1;
        JTextField amountField = new JTextField("0.00");
        amountField.setPreferredSize(new Dimension(300, 35));
        panel.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        JTextField descField = new JTextField("Deposit");
        descField.setPreferredSize(new Dimension(300, 35));
        panel.add(descField, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        JButton submitButton = new JButton("Deposit");
        submitButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                try {
                    String accSelection = (String) accountCombo.getSelectedItem();
                    // Extract account number from "ACCOUNT123 (Balance: €100.00)" format
                    String acc = accSelection.split(" ")[0];
                    double amount = Double.parseDouble(amountField.getText());
                    Account account = controller.getBankService().getUserAccountById(acc);

                    if (controller.getBankService().initiateDeposit(account, amount, descField.getText())) {
                        controller.showSuccessMessage("Deposit successful! New balance: €" +
                                String.format("%.2f", account.getBalance()));
                        amountField.setText("0.00");
                        controller.refreshDashboard();
                    } else {
                        controller.showErrorMessage("Deposit failed.");
                    }
                } catch (Exception ex) {
                    controller.showErrorMessage("Invalid input: " + ex.getMessage());
                }
            }
        });
        panel.add(submitButton, gbc);

        return panel;
    }

    private JPanel createWithdrawalPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Withdraw Money");
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Account:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> accountCombo = new JComboBox<>();
        accountCombo.setPreferredSize(new Dimension(300, 35));
        refreshAccountComboWithBalance(accountCombo);
        panel.add(accountCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Amount (€):"), gbc);
        gbc.gridx = 1;
        JTextField amountField = new JTextField("0.00");
        amountField.setPreferredSize(new Dimension(300, 35));
        panel.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        JTextField descField = new JTextField("Withdrawal");
        descField.setPreferredSize(new Dimension(300, 35));
        panel.add(descField, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        JButton submitButton = new JButton("Withdraw");
        submitButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                try {
                    String accSelection = (String) accountCombo.getSelectedItem();
                    // Extract account number from "ACCOUNT123 (Balance: €100.00)" format
                    String acc = accSelection.split(" ")[0];
                    double amount = Double.parseDouble(amountField.getText());
                    Account account = controller.getBankService().getUserAccountById(acc);

                    if (controller.getBankService().initiateWithdrawal(account, amount, descField.getText())) {
                        controller.showSuccessMessage("Withdrawal successful! New balance: €" +
                                String.format("%.2f", account.getBalance()));
                        amountField.setText("0.00");
                        controller.refreshDashboard();
                    } else {
                        controller.showErrorMessage("Withdrawal failed. Insufficient funds.");
                    }
                } catch (Exception ex) {
                    controller.showErrorMessage("Invalid input: " + ex.getMessage());
                }
            }
        });
        panel.add(submitButton, gbc);

        return panel;
    }

    private JPanel createTransferPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Internal Transfer");
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("From:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> sourceCombo = new JComboBox<>();
        sourceCombo.setPreferredSize(new Dimension(300, 35));
        refreshAccountComboWithBalance(sourceCombo);
        panel.add(sourceCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("To Account:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> targetCombo = new JComboBox<>();
        targetCombo.setPreferredSize(new Dimension(300, 35));
        
        // Add listener to source combo to update target combo (exclude source account)
        sourceCombo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String sourceSelection = (String) sourceCombo.getSelectedItem();
                if (sourceSelection != null) {
                    String sourceAcc = sourceSelection.split(" ")[0];
                    refreshAllAccountsComboExcluding(targetCombo, sourceAcc);
                }
            }
        });
        
        // Initial population (exclude first account if exists)
        if (sourceCombo.getItemCount() > 0) {
            String sourceSelection = (String) sourceCombo.getItemAt(0);
            String sourceAcc = sourceSelection.split(" ")[0];
            refreshAllAccountsComboExcluding(targetCombo, sourceAcc);
        }
        
        panel.add(targetCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Amount (€):"), gbc);
        gbc.gridx = 1;
        JTextField amountField = new JTextField("0.00");
        amountField.setPreferredSize(new Dimension(300, 35));
        panel.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        JTextField descField = new JTextField("Transfer");
        descField.setPreferredSize(new Dimension(300, 35));
        panel.add(descField, gbc);

        gbc.gridx = 1; gbc.gridy = 5;
        JButton submitButton = new JButton("Transfer");
        submitButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                try {
                    String sourceSelection = (String) sourceCombo.getSelectedItem();
                    String targetSelection = (String) targetCombo.getSelectedItem();
                    
                    // Extract account numbers from formatted strings
                    String sourceAcc = sourceSelection.split(" ")[0];
                    String targetAcc = targetSelection.split(" ")[0];
                    
                    double amount = Double.parseDouble(amountField.getText());

                    Account source = controller.getBankService().getUserAccountById(sourceAcc);
                    Account target = controller.getBankService().getAccountDAO().getEntity(targetAcc);

                    if (target == null) {
                        controller.showErrorMessage("Target account not found.");
                        return;
                    }
                    
                    if (controller.getBankService().initiateSimpleTransfer(source, target, amount, descField.getText())) {
                        controller.showSuccessMessage("Transfer successful! New balance: €" +
                                String.format("%.2f", source.getBalance()));
                        amountField.setText("0.00");
                        controller.refreshDashboard();
                    } else {
                        controller.showErrorMessage("Transfer failed.");
                    }
                } catch (Exception ex) {
                    controller.showErrorMessage("Invalid input: " + ex.getMessage());
                }
            }
        });
        panel.add(submitButton, gbc);

        return panel;
    }

    private JPanel createInterBankPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Inter-Bank Transfer (SEPA/SWIFT)");
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("From:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> sourceCombo = new JComboBox<>();
        sourceCombo.setPreferredSize(new Dimension(300, 35));
        refreshAccountComboWithBalance(sourceCombo);
        panel.add(sourceCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("External IBAN:"), gbc);
        gbc.gridx = 1;
        JTextField ibanField = new JTextField();
        ibanField.setToolTipText("Enter IBAN starting with GR (SEPA) or US (SWIFT)");
        ibanField.setText("e.g., GR1234567890 or US9876543210");
        
        // Add focus listener for placeholder
        ibanField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (ibanField.getText().equals("e.g., GR1234567890 or US9876543210")) {
                    ibanField.setText("");
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (ibanField.getText().isEmpty()) {
                    ibanField.setText("e.g., GR1234567890 or US9876543210");
                }
            }
        });
        panel.add(ibanField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Amount (€):"), gbc);
        gbc.gridx = 1;
        JTextField amountField = new JTextField("0.00");
        amountField.setPreferredSize(new Dimension(300, 35));
        panel.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        JTextField descField = new JTextField("Inter-Bank Transfer");
        panel.add(descField, gbc);

        gbc.gridx = 1; gbc.gridy = 5;
        JButton submitButton = new JButton("Send Transfer");
        submitButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                try {
                    String sourceSelection = (String) sourceCombo.getSelectedItem();
                    // Extract account number from "ACCOUNT123 (Balance: €100.00)" format
                    String sourceAcc = sourceSelection.split(" ")[0];
                    String iban = ibanField.getText().trim();
                    
                    // Check if it's not the placeholder text
                    if (iban.isEmpty() || iban.equals("e.g., GR1234567890 or US9876543210")) {
                        controller.showErrorMessage("Please enter a valid external IBAN (GR for SEPA or US for SWIFT).");
                        return;
                    }
                    
                    double amount = Double.parseDouble(amountField.getText());

                    String gateway = iban.startsWith("GR") ? "SEPA" : "SWIFT";

                    Account source = controller.getBankService().getUserAccountById(sourceAcc);

                    if (controller.getBankService().initiateInterBankTransfer(source, iban, amount, descField.getText())) {
                        controller.showSuccessMessage("Transfer successful via " + gateway + "!\nNew balance: €" +
                                String.format("%.2f", source.getBalance()));
                        amountField.setText("0.00");
                        ibanField.setText("e.g., GR1234567890 or US9876543210");
                        controller.refreshDashboard();
                    } else {
                        controller.showErrorMessage("Transfer failed.");
                    }
                } catch (Exception ex) {
                    controller.showErrorMessage("Invalid input: " + ex.getMessage());
                }
            }
        });
        panel.add(submitButton, gbc);

        return panel;
    }

    private void refreshAccountComboWithBalance(JComboBox<String> combo) {
        combo.removeAllItems();
        List<Account> accounts = controller.getBankService().getUserAccounts();
        for (Account acc : accounts) {
            String displayText = acc.getAccountNumber() + " (Balance: €" + String.format("%.2f", acc.getBalance()) + ")";
            combo.addItem(displayText);
        }
    }
    
    private void refreshAllAccountsComboExcluding(JComboBox<String> combo, String excludeAccountNumber) {
        combo.removeAllItems();
        List<Account> allAccounts = controller.getBankService().getAccountDAO().getEntities();
        for (Account acc : allAccounts) {
            // Skip the excluded account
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