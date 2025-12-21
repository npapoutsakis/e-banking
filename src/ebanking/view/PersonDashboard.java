package ebanking.view;

import ebanking.controllers.Controller;
import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.orders.StandingOrder;
import ebanking.model.users.Person;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Main Person Dashboard View
 */
public class PersonDashboard extends MainDashboardPanel {

    private Person currentUser;

    public PersonDashboard(Controller controller) {
        super();
        this.controller = controller;
        this.bankService = controller.getModel();
        this.currentUser = (Person) bankService.getCurrentUser();
        
        this.setLayout(new BorderLayout());
        this.add(createSidebar(), BorderLayout.WEST);
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.add(createHeader(), BorderLayout.NORTH);
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        contentPanel.add(createAccountsView(), "accounts");
        contentPanel.add(createTransactionsView(), "transactions");
        contentPanel.add(createBillsView(), "bills");
        contentPanel.add(createOrdersView(), "orders");
        mainArea.add(contentPanel, BorderLayout.CENTER);
        this.add(mainArea, BorderLayout.CENTER);
    }

    @Override
    protected String getUserDisplayName() {
        return currentUser.getFirstName() + " " + currentUser.getLastName();
    }

    @Override
    protected String getBillsTabLabel() {
        return "Pay Bills";
    }

    @Override
    protected void showCreateBill() {
        // Persons cannot create bills
        return;
    }

    @Override
    protected JPanel createBillsView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel title = new JLabel("Unpaid Bills");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.DARK_GRAY);
        header.add(title, BorderLayout.WEST);
        panel.add(header, BorderLayout.NORTH);

        billsPanel = new JPanel();
        billsPanel.setLayout(new BoxLayout(billsPanel, BoxLayout.Y_AXIS));
        billsPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(billsPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scroll, BorderLayout.CENTER);
        refreshBillsPanel();
        return panel;
    }

    @Override
    protected void refreshBillsPanel() {
        billsPanel.removeAll();
        List<Bill> bills = bankService.getUserBills();
        String currentDate = bankService.getSystemDate().toString();
        if (bills.isEmpty()) {
            JLabel empty = new JLabel("No unpaid bills.");
            empty.setFont(new Font("Segoe UI", Font.BOLD, 18));
            empty.setForeground(new Color(107, 114, 128));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            billsPanel.add(Box.createVerticalGlue());
            billsPanel.add(empty);
            billsPanel.add(Box.createVerticalGlue());
        } else {
            for (Bill bill : bills) {
                billsPanel.add(createBillItem(bill, currentDate));
                billsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        billsPanel.revalidate();
        billsPanel.repaint();
    }

    @Override
    protected JPanel createBillItem(Bill bill, String currentDate) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        item.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel left = new JPanel(new GridLayout(4, 1, 0, 5));
        left.setOpaque(false);
        
        JLabel billId = new JLabel("RF: " + bill.getRfCode() + " | Bill #" + bill.getBillNumber());
        billId.setFont(new Font("Segoe UI", Font.BOLD, 15));
        billId.setForeground(Color.DARK_GRAY);
        
        JLabel amount = new JLabel(String.format("€%.2f", bill.getAmount()));
        amount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        amount.setForeground(new Color(79, 70, 229));

        JLabel issuer = new JLabel("Issued by: " + bill.getIssuer().getBusinessName());
        issuer.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        issuer.setForeground(new Color(107, 114, 128));
        
        JLabel date = new JLabel("Due: " + bill.getDueDate());
        date.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        date.setForeground(new Color(239, 68, 68));
        
        left.add(billId);
        left.add(amount);
        left.add(issuer);
        left.add(date);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        right.setOpaque(false);

        JButton payButton = new JButton("Pay Now");
        payButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        payButton.setForeground(Color.blue.darker());
        payButton.addActionListener(e -> showPayBill(bill));
        right.add(payButton);
        item.add(left, BorderLayout.WEST);
        item.add(right, BorderLayout.EAST);
        return item;
    }

    @Override
    protected JPanel createOrderItem(StandingOrder order) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        item.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel left = new JPanel(new GridLayout(4, 1, 0, 5));
        left.setOpaque(false);
        
        String typeStr = order.getOrderType().toString().replace("_", " ");
        String destination = order.getDestinationIdentifier();
        String displayText = typeStr + " → " + destination;
        
        // For bill payment orders show RF code and business username
        if (order.getRfCode() != null && !order.getRfCode().isEmpty()) {
            Bill matchingBill = null;
            for (Bill bill : bankService.getBillDAO().getEntities()) {
                if (order.getRfCode().equals(bill.getRfCode())) {
                    matchingBill = bill;
                    break;
                }
            }
            
            if (matchingBill != null && matchingBill.getIssuer() != null) {
                String businessName = matchingBill.getIssuer().getUsername();
                displayText = typeStr + " → " + order.getRfCode() + " (" + businessName + ")";
            } 
            else {
                displayText = typeStr + " → " + order.getRfCode();
            }
        } 
        else {
            Account destAccount = bankService.getAccountDAO().getEntity(destination);
            if (destAccount != null && destAccount.getOwner() != null) {
                String ownerName = destAccount.getOwner().getUsername();
                displayText = typeStr + " → " + destination + " (" + ownerName + ")";
            }
        }
        
        JLabel type = new JLabel(displayText);
        type.setFont(new Font("Segoe UI", Font.BOLD, 15));
        type.setForeground(Color.DARK_GRAY);
        
        JLabel desc = new JLabel(order.getDescription());
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(Color.GRAY);
        
        // For bill payments, show max amount; for transfers, show fixed amount
        double displayAmount = (order.getAmount() == 0.0) ? order.getMaxAmount() : order.getAmount();
        String amountPrefix = (order.getAmount() == 0.0) ? "Max: €" : "€";
        
        String freqText = String.format("%s%.2f every %d month%s on day %d (fee: €%.2f)", 
            amountPrefix,
            displayAmount, 
            order.getFrequencyInMonths(), 
            order.getFrequencyInMonths() == 1 ? "" : "s",
            order.getExecutionDay(),
            1.0);
        JLabel detail = new JLabel(freqText);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        detail.setForeground(Color.GRAY);
        
        JLabel next = new JLabel("Next: " + order.getNextExecutionDate());
        next.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        next.setForeground(Color.BLUE);

        left.add(type);
        left.add(desc);
        left.add(detail);
        left.add(next);
        item.add(left, BorderLayout.CENTER);

        if (order.isActive()) {
            JButton cancelButton = new JButton("Cancel");
            cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
            cancelButton.setBackground(Color.WHITE);
            cancelButton.setForeground(new Color(239, 68, 68));
            cancelButton.setFocusPainted(false);
            cancelButton.setBorderPainted(true);
            cancelButton.setOpaque(true);
            cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            cancelButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.RED),
                new EmptyBorder(10, 20, 10, 20)
            ));
            cancelButton.addActionListener(e -> cancelOrder(order));
            item.add(cancelButton, BorderLayout.EAST);
        } 
        else {
            JLabel status = new JLabel("Inactive");
            status.setForeground(Color.GRAY);
            item.add(status, BorderLayout.EAST);
        }
        return item;
    }

    public void showPayBill(Bill bill) {
        List<Account> accounts = bankService.getUserAccounts();
        JComboBox<String> accCombo = new JComboBox<>();
        accounts.forEach(a -> accCombo.addItem(a.getAccountNumber() + " (€ " + a.getBalance() + ")"));
        int result = JOptionPane.showConfirmDialog(this, accCombo, "Pay Bill", JOptionPane.OK_CANCEL_OPTION);
        if(result == JOptionPane.OK_OPTION) {
            String accNum = ((String)accCombo.getSelectedItem()).split(" ")[0];
            Account acc = bankService.getUserAccountById(accNum);
            if(bankService.initiateBillPayment(bill, acc)) {
                // bankService.getBillDAO().save();
                // bankService.getAccountDAO().save();
                refreshBillsPanel();
                refreshAccountsPanel();
                JOptionPane.showMessageDialog(this, "Paid!");
            } 
            else {
                JOptionPane.showMessageDialog(this, "Payment failed");
            }
        }
    }

    @Override
    protected void showCreateOrder() {
        JPanel contentPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        String[] types = {"Simple Transfer", "Interbank Transfer", "Bill Payment"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        
        JComboBox<String> fromBox = new JComboBox<>();
        List<Account> userAccounts = bankService.getUserAccounts();
        userAccounts.forEach(a -> fromBox.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
        
        // dynamic target field
        JPanel targetPanel = new JPanel(new BorderLayout());
        JComboBox<String> toCombo = new JComboBox<>();
        JTextField toField = new JTextField();

        // bill related
        JTextField rfCodeField = new JTextField();
        JLabel toHintLabel = new JLabel();
        toHintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        toHintLabel.setForeground(new Color(107, 114, 128));
        
        // friendly name field
        JTextField friendlyNameField = new JTextField();
        
        // initial setup for Simple Transfer
        List<Account> allAccounts = bankService.getAccountDAO().getEntities();
        String selectedFrom = (String)fromBox.getSelectedItem();
        for (Account a : allAccounts) {
            if (!a.getAccountNumber().equals(selectedFrom.split(" ")[0])) {
                toCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")");
            }
        }
        targetPanel.add(toCombo, BorderLayout.CENTER);
        
        JTextField amountField = new JTextField();
        JLabel amountLabel = new JLabel("Amount:");
        JTextField descField = new JTextField("Standing Order");
        JTextField freqMonthsField = new JTextField("1");
        JTextField execDayField = new JTextField("1");
        JTextField startField = new JTextField(bankService.getSystemDate().toString());
        JTextField endField = new JTextField("");
        
        // update target dropdown when source changes
        fromBox.addActionListener(e -> {
            String selected = (String)typeBox.getSelectedItem();
            String fromAcc = (String)fromBox.getSelectedItem();
            System.out.println("From changed: " + fromAcc);
            if(selected.contains("Simple")) {
                toCombo.removeAllItems();
                for (Account a : allAccounts) {
                    if (!a.getAccountNumber().equals(fromAcc.split(" ")[0])) {
                        toCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")");
                    }
                }
            }
        });
        
        // Update target field based on type selection
        typeBox.addActionListener(e -> {
            String selected = (String)typeBox.getSelectedItem();
            String fromAcc = (String)fromBox.getSelectedItem();
            targetPanel.removeAll();
            
            if(selected.contains("Simple")) {
                toCombo.removeAllItems();
                allAccounts.stream()
                    .filter(a -> fromAcc == null || !a.getAccountNumber().equals(fromAcc))
                    .forEach(a -> toCombo.addItem(a.getAccountNumber() + " (€ " + String.format("%.2f", a.getBalance()) + ")"));
                targetPanel.add(toCombo, BorderLayout.CENTER);
                amountLabel.setText("Amount:");
            } 
            else if(selected.contains("Interbank")) {
                toField.setText("");
                targetPanel.add(toField, BorderLayout.CENTER);
                amountLabel.setText("Amount:");
            } 
            else if(selected.contains("Bill")) {
                rfCodeField.setText("");
                JPanel billPanel = new JPanel(new BorderLayout());
                billPanel.add(rfCodeField, BorderLayout.CENTER);
                targetPanel.add(billPanel, BorderLayout.CENTER);
                amountLabel.setText("Max Amount:");
                amountField.setText("");
                amountField.setEnabled(true);
                freqMonthsField.setVisible(false);
                execDayField.setVisible(false);
            }
            targetPanel.revalidate();
            targetPanel.repaint();
        });
        
        contentPanel.add(new JLabel("Type:")); 
        contentPanel.add(typeBox);
        contentPanel.add(new JLabel("From:")); 
        contentPanel.add(fromBox);
        contentPanel.add(new JLabel("To IBAN/RF Code:")); 
        contentPanel.add(targetPanel);
        contentPanel.add(amountLabel); 
        contentPanel.add(amountField);
        contentPanel.add(new JLabel("Description:")); 
        contentPanel.add(descField);
        contentPanel.add(new JLabel("Frequency (months):"));
        contentPanel.add(freqMonthsField);
        contentPanel.add(new JLabel("Execution Day (1-31):"));
        contentPanel.add(execDayField);
        contentPanel.add(new JLabel("Start Date:")); 
        contentPanel.add(startField);
        contentPanel.add(new JLabel("End Date:")); 
        contentPanel.add(endField);
        
        // Add friendly name field for bill payments (hidden initially)
        JLabel friendlyNameLabel = new JLabel("Friendly Name:");
        contentPanel.add(friendlyNameLabel);
        contentPanel.add(friendlyNameField);
        friendlyNameLabel.setVisible(false);
        friendlyNameField.setVisible(false);
        
        // Add fee information label
        JLabel feeInfoLabel = new JLabel("Fee: €0.10 (Simple), €1.20 (DU), €4.00 (US), €0.30 (Bill)");
        feeInfoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        feeInfoLabel.setForeground(new Color(107, 114, 128));
        contentPanel.add(new JLabel("")); // Empty label for spacing
        contentPanel.add(feeInfoLabel);
        
        // Show/hide friendly name and frequency fields based on type
        typeBox.addActionListener(e -> {
            boolean isBillPayment = ((String)typeBox.getSelectedItem()).contains("Bill");
            friendlyNameLabel.setVisible(isBillPayment);
            friendlyNameField.setVisible(isBillPayment);
            amountLabel.setText(isBillPayment ? "Max Amount:" : "Amount:");
            freqMonthsField.setVisible(!isBillPayment);
            execDayField.setVisible(!isBillPayment);
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        
        // Show dialog using JOptionPane for consistency with BusinessDashboard
        int result = JOptionPane.showConfirmDialog(this, contentPanel, "New Standing Order", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        
        try {
            Account from = bankService.getUserAccountById((String)fromBox.getSelectedItem());
            String type = (String)typeBox.getSelectedItem();
                
                LocalDate startDate = LocalDate.parse(startField.getText());
                
                String endDateText = endField.getText().trim();
                if(endDateText.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "End date is required", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                LocalDate endDate = LocalDate.parse(endDateText);
                
                if(endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
                    JOptionPane.showMessageDialog(this, "End date must be after start date", "Invalid Date", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                StandingOrder order = null;
                if(type.contains("Bill")) {
                    // Bill Payment - use RF code and max amount, with default frequency and execution day
                    String rfCode = rfCodeField.getText().trim();
                    String friendlyName = friendlyNameField.getText().trim();
                    
                    if(rfCode.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "RF Code is required", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    if(friendlyName.isEmpty()) {
                        friendlyName = "Bill Payment " + rfCode;
                    }
                    
                    double maxAmount = Double.parseDouble(amountField.getText());
                    if(maxAmount <= 0) {
                        JOptionPane.showMessageDialog(this, "Max amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    // Use default values for frequency and execution day
                    int frequencyInMonths = 1;
                    int executionDay = 1;
                    
                    order = bankService.createBillPaymentStandingOrder(from, rfCode, friendlyName, maxAmount, startDate, frequencyInMonths, executionDay, endDate);
                } else {
                    // Simple or Interbank Transfer - use amount
                    double amount = Double.parseDouble(amountField.getText());
                    if(amount <= 0) {
                        JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    int frequencyInMonths = Integer.parseInt(freqMonthsField.getText());
                    int executionDay = Integer.parseInt(execDayField.getText());
                    
                    if(frequencyInMonths <= 0) {
                        JOptionPane.showMessageDialog(this, "Frequency must be at least 1 month", "Invalid Frequency", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    if(executionDay < 1 || executionDay > 31) {
                        JOptionPane.showMessageDialog(this, "Execution day must be between 1 and 31", "Invalid Day", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    String to = "";
                    String description = descField.getText();
                    String friendlyName = descField.getText();
                    
                    if(type.contains("Simple")) {
                        String selected = ((String)toCombo.getSelectedItem()).split(" ")[0];
                        Account dest = bankService.getAccountDAO().getEntity(selected);
                        if(dest!=null) 
                            order = bankService.createNewStandingOrder(from, dest, amount, description, friendlyName, startDate, frequencyInMonths, executionDay, endDate);
                    } 
                    else if(type.contains("Interbank")) {
                        to = toField.getText();
                        order = bankService.createInterbankStandingOrder(from, to, amount, description, friendlyName, startDate, frequencyInMonths, executionDay, endDate);
                    }
                }
                
                if(order != null) {
                    refreshStandingOrdersPanel();
                    JOptionPane.showMessageDialog(this, "Order Created");
                }
                else {
                    JOptionPane.showMessageDialog(this, "Failed to create order");
                }
            } 
            catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); 
            }
    }
}