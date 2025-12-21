package ebanking.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ebanking.controllers.Controller;
import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.orders.StandingOrder;
import ebanking.model.users.*;

/**
 * Main Business Dashboard View
 */
public class BusinessDashboard extends MainDashboardPanel {

    private Business currentUser;

    public BusinessDashboard(Controller controller) {
        super();
        this.controller = controller;
        this.bankService = controller.getModel();
        this.currentUser = (Business) bankService.getCurrentUser();
        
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
        return currentUser.getBusinessName();
    }

    @Override
    protected String getBillsTabLabel() {
        return "Issued Bills";
    }

    @Override
    protected JPanel createBillsView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JLabel title = new JLabel("Issued Bills");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.DARK_GRAY);
        
        JButton createBtn = new JButton("+ New Bill");
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createBtn.setBackground(Color.BLUE);
        createBtn.setForeground(Color.WHITE);
        createBtn.setFocusPainted(false);
        createBtn.setBorderPainted(false);
        createBtn.setOpaque(true);
        createBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createBtn.setBorder(new EmptyBorder(10, 20, 10, 20));
        createBtn.addActionListener(e -> showCreateBill());
        
        header.add(title, BorderLayout.WEST);
        header.add(createBtn, BorderLayout.EAST);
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
        List<Bill> allBills = bankService.getBillDAO().getEntities();
        
        String currentDate = bankService.getSystemDate().toString();
        List<Bill> myBills = new ArrayList<>();
        for (Bill bill : allBills) {
            if (bill.getIssuer().getUserId().equals(currentUser.getUserId())) {
                myBills.add(bill);
            }
        }
        // sort by issue date
        for (int i = 0; i < myBills.size(); i++) {
            for (int j = i + 1; j < myBills.size(); j++) {
                if (myBills.get(i).getIssueDate().compareTo(myBills.get(j).getIssueDate()) > 0) {
                    Bill temp = myBills.get(i);
                    myBills.set(i, myBills.get(j));
                    myBills.set(j, temp);
                }
            }
        }

        if (myBills.isEmpty()) {
            JLabel empty = new JLabel("No bills created yet.");
            empty.setFont(new Font("Segoe UI", Font.BOLD, 18));
            empty.setForeground(new Color(107, 114, 128));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            billsPanel.add(Box.createVerticalGlue());
            billsPanel.add(empty);
            billsPanel.add(Box.createVerticalGlue());
        } else {
            for (Bill bill : myBills) {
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

        // get the payer name
        String clientName = null;
        User payerUser = bankService.getUserDAO().getEntity(bill.getPayerUserId());
        if (payerUser != null) {
            Person person = (Person) payerUser;
            clientName = person.getFirstName() + " " + person.getLastName();
        }
        
        JPanel left = new JPanel(new GridLayout(4, 1, 0, 5));
        left.setOpaque(false);
        
        JLabel billId = new JLabel("RF: " + bill.getRfCode() + " | Bill #" + bill.getBillNumber());
        billId.setFont(new Font("Segoe UI", Font.BOLD, 15));
        billId.setForeground(Color.DARK_GRAY);
        
        JLabel amount = new JLabel(String.format("€%.2f", bill.getAmount()));
        amount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        amount.setForeground(new Color(79, 70, 229));
        
        JLabel payer = new JLabel("Client: " + clientName);
        payer.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        payer.setForeground(new Color(107, 114, 128));
        
        JLabel dates = new JLabel("Issue: " + bill.getIssueDate() + " | Due: " + bill.getDueDate());
        dates.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dates.setForeground(Color.GRAY);
        
        left.add(billId);
        left.add(amount);
        left.add(payer);
        left.add(dates);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        right.setOpaque(false);
        
        String status = null;
        Color statusColor = null;
        if (bill.getIssueDate().compareTo(currentDate) > 0) {
            status = "FUTURE";
            statusColor = Color.GRAY;
        } else if (bill.isPaid()) {
            status = "PAID";
            statusColor = Color.GREEN;
        } else if (bill.isOverdue()) {
            status = "OVERDUE";
            statusColor = Color.RED;
        } else {
            status = "PENDING";
            statusColor = Color.YELLOW.darker();
        }
        
        JLabel statusLabel = new JLabel(status);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusLabel.setForeground(statusColor);
        right.add(statusLabel);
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
        
        // Try to get the account owner name for display
        Account destAccount = bankService.getAccountDAO().getEntity(destination);
        if (destAccount != null && destAccount.getOwner() != null) {
            String ownerName = destAccount.getOwner().getUsername();
            displayText = typeStr + " → " + destination + " (" + ownerName + ")";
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
            cancelButton.setForeground(Color.RED);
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


    @Override
    protected void showCreateBill() {
        // get all person users
        List<Person> persons = new ArrayList<>();
        for (User u : bankService.getUserDAO().getEntities()) {
            if (u instanceof Person) {
                persons.add((Person) u);
            }
        }
        
        if(persons.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No person users available to issue bill", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel rfCodeLbl = new JLabel("RF Code (e.g., RF10203040):");
        rfCodeLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField rfCodeField = new JTextField("RF" + System.currentTimeMillis() % 100000000);
        rfCodeField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel billNumLbl = new JLabel("Bill Number:");
        billNumLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField billNumField = new JTextField("BILL-" + System.currentTimeMillis() % 10000);
        billNumField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel payerLbl = new JLabel("Select Client/Payer:");
        payerLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JComboBox<String> payerCombo = new JComboBox<>();
        persons.forEach(p -> payerCombo.addItem(p.getUserId() + " - " + p.getFirstName() + " " + p.getLastName() + " (@" + p.getUsername() + ")"));
        payerCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel amountLbl = new JLabel("Amount (€):");
        amountLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel issueLbl = new JLabel("Issue Date (YYYY-MM-DD):");
        issueLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField issueField = new JTextField(bankService.getSystemDate().toString());
        issueField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel dueLbl = new JLabel("Due Date (YYYY-MM-DD):");
        dueLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField dueField = new JTextField(bankService.getSystemDate().plusDays(30).toString());
        dueField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(rfCodeLbl);
        panel.add(rfCodeField);
        panel.add(billNumLbl);
        panel.add(billNumField);
        panel.add(payerLbl);
        panel.add(payerCombo);
        panel.add(amountLbl);
        panel.add(amountField);
        panel.add(issueLbl);
        panel.add(issueField);
        panel.add(dueLbl);
        panel.add(dueField);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Issue Bill", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(res == JOptionPane.OK_OPTION) {
            try {
                String rfCode = rfCodeField.getText().trim();
                String billNumber = billNumField.getText().trim();
                String selected = (String)payerCombo.getSelectedItem();
                String payerId = selected.split(" - ")[0];
                double amount = Double.parseDouble(amountField.getText());
                String issueDate = issueField.getText().trim();
                String dueDate = dueField.getText().trim();
                
                if(rfCode.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "RF Code is required", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if(billNumber.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Bill Number is required", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if(amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Bill bill = bankService.createNewBill(rfCode, billNumber, amount, payerId, issueDate, dueDate);
                if (bill != null) {
                    refreshBillsPanel();
                    JOptionPane.showMessageDialog(this, "Bill Issued Successfully!\n" +
                        "Bill ID: " + bill.getBillId() + "\n" +
                        "RF Code: " + bill.getRfCode() + "\n" +
                        "Amount: €" + String.format("%.2f", bill.getAmount()));
                } else { 
                    JOptionPane.showMessageDialog(this, "Failed to issue bill", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } 
            catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    @Override
    protected void showCreateOrder() {
        JPanel contentPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        String[] types = {"Simple Transfer", "Interbank Transfer"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        
        JComboBox<String> fromBox = new JComboBox<>();
        List<Account> userAccounts = bankService.getUserAccounts();
        userAccounts.forEach(a -> fromBox.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));

        // dynamic target field
        JPanel targetPanel = new JPanel(new BorderLayout());
        JComboBox<String> toCombo = new JComboBox<>();
        JTextField toField = new JTextField();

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
                for (Account a : allAccounts) {
                    if (!a.getAccountNumber().equals(fromAcc.split(" ")[0])) {
                        toCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")");
                    }
                }
                targetPanel.add(toCombo, BorderLayout.CENTER);
            } 
            else { // Interbank
                toField.setText("");
                targetPanel.add(toField, BorderLayout.CENTER);
            }
            targetPanel.revalidate();
            targetPanel.repaint();
        });
        
        contentPanel.add(new JLabel("Type:")); 
        contentPanel.add(typeBox);
        contentPanel.add(new JLabel("From:")); 
        contentPanel.add(fromBox);
        contentPanel.add(new JLabel("To Account/IBAN:")); 
        contentPanel.add(targetPanel);
        contentPanel.add(new JLabel("Amount:")); 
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
        
        // Add fee information label
        JLabel feeInfoLabel = new JLabel("Fee: €0.10 (Simple), €1.20 (DU), €4.00 (US)");
        feeInfoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        feeInfoLabel.setForeground(Color.GRAY);
        contentPanel.add(new JLabel(""));
        contentPanel.add(feeInfoLabel);
        
        int result = JOptionPane.showConfirmDialog(this, contentPanel, "New Standing Order", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(result == JOptionPane.OK_OPTION) {
            try {
                String fromAcc = (String)fromBox.getSelectedItem();
                if(fromAcc == null) {
                    JOptionPane.showMessageDialog(this, "Please select source account", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Account from = bankService.getUserAccountById(fromAcc.split(" ")[0]);
                double amount = Double.parseDouble(amountField.getText());
                
                if(amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                int freqMonths = Integer.parseInt(freqMonthsField.getText());
                int execDay = Integer.parseInt(execDayField.getText());
                
                if(freqMonths <= 0) {
                    JOptionPane.showMessageDialog(this, "Frequency must be at least 1 month", "Invalid Frequency", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if(execDay < 1 || execDay > 31) {
                    JOptionPane.showMessageDialog(this, "Execution day must be between 1 and 31", "Invalid Day", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                LocalDate startDate = LocalDate.parse(startField.getText());
                String endDateText = endField.getText().trim();
                if(endDateText.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "End date is required", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                LocalDate endDate = LocalDate.parse(endDateText);
                
                // check if the end date is after start date
                if(endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
                    JOptionPane.showMessageDialog(this, "End date must be after start date", "Invalid Date", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                String type = (String)typeBox.getSelectedItem();
                String description = descField.getText().isEmpty() ? "Standing Order" : descField.getText();
                String friendlyName = description;
                
                StandingOrder order = null;
                if(type.contains("Simple")) {
                    String selectedTo = (String)toCombo.getSelectedItem();
                    if(selectedTo == null) {
                        JOptionPane.showMessageDialog(this, "Please select destination account", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    String toAcc = selectedTo.split(" ")[0];
                    System.out.println("Creating Simple Transfer to " + toAcc);
                    Account to = bankService.getAccountDAO().getEntity(toAcc);
                    if(to == null) {
                        JOptionPane.showMessageDialog(this, "Destination account not found", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    order = bankService.createNewStandingOrder(from, to, amount, description, friendlyName, startDate, freqMonths, execDay, endDate);
                } 
                else { // Interbank
                    String iban = toField.getText().trim();
                    if(iban.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter IBAN", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    order = bankService.createInterbankStandingOrder(from, iban, amount, description, friendlyName, startDate, freqMonths, execDay, endDate);
                }
                
                if(order != null) {
                    refreshStandingOrdersPanel();
                    JOptionPane.showMessageDialog(this, "Standing Order Created Successfully");
                } 
                else {
                    JOptionPane.showMessageDialog(this, "Failed to create standing order", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid amount or frequency", "Error", JOptionPane.ERROR_MESSAGE);
            }   
        }

    }

}