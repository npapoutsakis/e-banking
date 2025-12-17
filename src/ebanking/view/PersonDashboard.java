package ebanking.view;

import ebanking.controllers.Controller;
import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.enums.OrderType;
import ebanking.model.orders.StandingOrder;
import ebanking.model.services.BankService;
import ebanking.model.statement.Statement;
import ebanking.model.users.Person;
import ebanking.model.users.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.awt.event.ActionListener;

public class PersonDashboard extends JPanel {

    private Controller controller;
    private BankService bankService;
    private Person currentUser;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Map<String, JButton> tabs = new HashMap<>();
    private JPanel accountsGrid;
    private JPanel billsListPanel;
    private JPanel ordersListPanel;

    public PersonDashboard(Controller controller) {
        this.controller = controller;
        this.bankService = controller.getBankService();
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

    private JPanel createSidebar() {
        // initialize sidebar panel
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BorderLayout());
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(229, 231, 235)));

        // title of the app at the top
        JPanel title = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 25));
        title.setBackground(Color.WHITE);
        JLabel brandLabel = new JLabel("Bank Of TUC");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brandLabel.setForeground(new Color(79, 70, 229));
        title.add(brandLabel);
        sidebar.add(title, BorderLayout.NORTH);

        // tabs below the title
        JPanel tabs = new JPanel();
        tabs.setLayout(new BoxLayout(tabs, BoxLayout.Y_AXIS));
        tabs.setBackground(Color.WHITE);
        tabs.setBorder(new EmptyBorder(20, 15, 20, 15));
        addTabButton(tabs, "Accounts", "accounts");
        addTabButton(tabs, "Transactions", "transactions");
        addTabButton(tabs, "Pay Bills", "bills");
        addTabButton(tabs, "Standing Orders", "orders");
        sidebar.add(tabs, BorderLayout.CENTER);

        JPanel logoutBox = new JPanel(new BorderLayout());
        logoutBox.setBackground(new Color(249, 250, 251));
        logoutBox.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)));
        logoutBox.setPreferredSize(new Dimension(0,50));
        
        // Logout button
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logoutBtn.setForeground(new Color(220, 38, 38));
        logoutBtn.setBackground(Color.WHITE);
        logoutBtn.setBorder(new EmptyBorder(12, 20, 12, 20));
        logoutBtn.setHorizontalAlignment(SwingConstants.CENTER);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setOpaque(true);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> controller.handleLogout());
        logoutBox.add(logoutBtn, BorderLayout.CENTER);
        sidebar.add(logoutBox, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addTabButton(JPanel panel, String text, String viewName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(viewName.equals("accounts") ? new Color(79, 70, 229) : new Color(107, 114, 128));
        btn.setBackground(viewName.equals("accounts") ? new Color(238, 242, 255) : Color.WHITE);
        btn.setBorder(new EmptyBorder(12, 20, 12, 20));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setMaximumSize(new Dimension(240, 50));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, viewName);
            updateTabState(viewName);
            refreshView(viewName);
        });
        tabs.put(viewName, btn);
        panel.add(btn);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    private void updateTabState(String activeView) {
        tabs.forEach((view, btn) -> {
            if (view.equals(activeView)) {
                btn.setForeground(new Color(79, 70, 229));
                btn.setBackground(new Color(238, 242, 255));
            } 
            else {
                btn.setForeground(new Color(107, 114, 128));
                btn.setBackground(Color.WHITE);
            }
        });
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(25, 30, 0, 30));

        // welcone text and dte
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        String fullName = currentUser.getFirstName() + " " + currentUser.getLastName();
        JLabel title = new JLabel("Welcome, " + fullName);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(17, 24, 39));
        
        JLabel dateLabel = new JLabel(bankService.getSystemDate().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(new Color(107, 114, 128));
        textPanel.add(title);
        textPanel.add(dateLabel);
        header.add(textPanel, BorderLayout.WEST);
        
        JPanel createAccountBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        createAccountBox.setOpaque(false);
        JButton createAccountButton = new JButton("+ New Account");
        createAccountButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createAccountButton.setBackground(Color.GREEN.darker().darker());
        createAccountButton.setForeground(Color.WHITE);
        createAccountButton.setFocusPainted(false);
        createAccountButton.setBorderPainted(false);
        createAccountButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createAccountButton.setBorder(new EmptyBorder(10, 20, 10, 20));
        createAccountButton.addActionListener(e -> showCreateAccount());
        createAccountBox.add(createAccountButton);
        header.add(createAccountBox, BorderLayout.EAST);
        return header;
    }

    private JPanel createAccountsView() {
        JPanel accountsPanelBox = new JPanel(new BorderLayout());
        accountsPanelBox.setOpaque(false);
        accountsGrid = new JPanel();
        accountsGrid.setLayout(new BoxLayout(accountsGrid, BoxLayout.Y_AXIS));
        accountsGrid.setOpaque(false);
        
        JScrollPane scroll = new JScrollPane(accountsGrid);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        accountsPanelBox.add(scroll, BorderLayout.CENTER);
        refreshAccountsPanel(); 
        return accountsPanelBox;
    }

    private void refreshAccountsPanel() {
        accountsGrid.removeAll();
        List<Account> accounts = bankService.getUserAccounts();

        if (accounts.isEmpty()) {
            JLabel empty = new JLabel("No accounts found.");
            empty.setFont(new Font("Segoe UI", Font.BOLD, 18));
            empty.setForeground(new Color(107, 114, 128));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            accountsGrid.add(Box.createVerticalGlue());
            accountsGrid.add(empty);
            accountsGrid.add(Box.createVerticalGlue());
        } 
        else {
            for (Account acc : accounts) {
                accountsGrid.add(createAccountRow(acc));
                accountsGrid.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        accountsGrid.revalidate();
        accountsGrid.repaint();
    }

    private JPanel createAccountRow(Account account) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2, true),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel left = new JPanel(new GridLayout(4, 1, 0, 5));
        left.setOpaque(false);
        
        // Account number
        JLabel accountNumber = new JLabel(account.getAccountNumber());
        accountNumber.setFont(new Font("Segoe UI", Font.BOLD, 15));
        accountNumber.setForeground(new Color(17, 24, 39));
        
        // Balance
        JLabel balance = new JLabel(String.format("Balance: € %.2f", account.getBalance()));
        balance.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        balance.setForeground(new Color(79, 70, 229));
        
        // Co-owners
        StringBuilder ownersText = new StringBuilder("Owners: ");
        List<User> owners = account.getOwners();
        for (int i = 0; i < owners.size(); i++) {
            User owner = owners.get(i);
            if (owner instanceof Person) {
                ownersText.append(((Person) owner).getFirstName()).append(" ").append(((Person) owner).getLastName());
            } else if (owner instanceof ebanking.model.users.Business) {
                ownersText.append(((ebanking.model.users.Business) owner).getBusinessName());
            }
            if (i < owners.size() - 1) {
                ownersText.append(", ");
            }
        }
        JLabel ownersLabel = new JLabel(ownersText.toString());
        ownersLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ownersLabel.setForeground(new Color(107, 114, 128));
        
        JLabel accountType = new JLabel("Type: Personal Account");
        accountType.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        accountType.setForeground(new Color(107, 114, 128));
        
        left.add(accountNumber);
        left.add(balance);
        left.add(ownersLabel);
        left.add(accountType);
        row.add(left, BorderLayout.CENTER);

        // statements button
        JButton statementsBtn = new JButton("Statements");
        statementsBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statementsBtn.setBackground(Color.BLUE.brighter());
        statementsBtn.setForeground(Color.WHITE);
        statementsBtn.setFocusPainted(false);
        statementsBtn.setBorderPainted(false);
        statementsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        statementsBtn.addActionListener(e -> showStatements(account));
        row.add(statementsBtn, BorderLayout.EAST);
        return row;
    }

    private JPanel createTransactionsView() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel title = new JLabel("What would you like to do?");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(17, 24, 39));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(1000, 400));
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        grid.add(createActionCard("Deposit", "Add money to your accounts", e -> showDeposit()));
        grid.add(createActionCard("Withdraw", "Cash out from your accounts", e -> showWithdraw()));
        grid.add(createActionCard("Internal Transfer", "Move money between accounts", e -> showTransfer()));
        grid.add(createActionCard("Interbank Transfer", "Send money to other banks", e -> showInterbank()));
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(grid);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createActionCard(String title, String subtitle, ActionListener action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        JLabel tLbl = new JLabel(title);
        tLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tLbl.setForeground(new Color(17, 24, 39));
        
        JLabel sLbl = new JLabel(subtitle);
        sLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sLbl.setForeground(new Color(107, 114, 128));
        
        textPanel.add(tLbl);
        textPanel.add(sLbl);

        card.add(textPanel, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1 && card.contains(e.getPoint())) {
                    action.actionPerformed(null);
                }
            }
        });

        return card;
    }

    private JPanel createBillsView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        billsListPanel = new JPanel();
        billsListPanel.setLayout(new BoxLayout(billsListPanel, BoxLayout.Y_AXIS));
        billsListPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(billsListPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(scroll, BorderLayout.CENTER);
        refreshBillsPanel();
        return panel;
    }

    private void refreshBillsPanel() {
        billsListPanel.removeAll();
        List<Bill> bills = bankService.getUserBills();

        if (bills.isEmpty()) {
            JLabel empty = new JLabel("No unpaid bills.");
            empty.setFont(new Font("Segoe UI", Font.BOLD, 18));
            empty.setForeground(new Color(107, 114, 128));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            billsListPanel.add(Box.createVerticalGlue());
            billsListPanel.add(empty);
            billsListPanel.add(Box.createVerticalGlue());
        } else {
            for (Bill bill : bills) {
                billsListPanel.add(createBillItem(bill));
                billsListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        billsListPanel.revalidate();
        billsListPanel.repaint();
    }

    private JPanel createBillItem(Bill bill) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        item.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel left = new JPanel(new GridLayout(3, 1, 0, 5));
        left.setOpaque(false);
        
        JLabel issuer = new JLabel(bill.getIssuer().getBusinessName());
        issuer.setFont(new Font("Segoe UI", Font.BOLD, 15));
        issuer.setForeground(new Color(17, 24, 39));
        
        JLabel amount = new JLabel(String.format("€%.2f", bill.getAmount()));
        amount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        amount.setForeground(new Color(79, 70, 229));
        
        JLabel date = new JLabel("Due: " + bill.getDueDate());
        date.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        date.setForeground(new Color(239, 68, 68));
        
        left.add(issuer);
        left.add(amount);
        left.add(date);

        JButton payBtn = new JButton("Pay Now");
        payBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        payBtn.setBackground(new Color(79, 70, 229));
        payBtn.setForeground(Color.WHITE);
        payBtn.setFocusPainted(false);
        payBtn.setBorderPainted(false);
        payBtn.setOpaque(true);
        payBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        payBtn.setBorder(new EmptyBorder(10, 20, 10, 20));
        payBtn.addActionListener(e -> showPayBill(bill));

        item.add(left, BorderLayout.CENTER);
        item.add(payBtn, BorderLayout.EAST);
        
        return item;
    }

    private JPanel createOrdersView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        JLabel title = new JLabel("Standing Orders");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(17, 24, 39));
        JButton createBtn = new JButton("+ New Order");
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createBtn.setBackground(new Color(99, 102, 241));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFocusPainted(false);
        createBtn.setBorderPainted(false);
        createBtn.setOpaque(true);
        createBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createBtn.setBorder(new EmptyBorder(10, 20, 10, 20));
        createBtn.addActionListener(e -> showCreateOrder());
        header.add(title, BorderLayout.WEST);
        header.add(createBtn, BorderLayout.EAST);
        
        panel.add(header, BorderLayout.NORTH);

        ordersListPanel = new JPanel();
        ordersListPanel.setLayout(new BoxLayout(ordersListPanel, BoxLayout.Y_AXIS));
        ordersListPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(ordersListPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(scroll, BorderLayout.CENTER);
        refreshStandingOrdersPanel();
        return panel;
    }

    private void refreshStandingOrdersPanel() {
        ordersListPanel.removeAll();
        List<StandingOrder> orders = bankService.getUserStandingOrders();

        if (orders.isEmpty()) {
            JLabel empty = new JLabel("No active standing orders.");
            empty.setFont(new Font("Segoe UI", Font.BOLD, 18));
            empty.setForeground(new Color(107, 114, 128));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            ordersListPanel.add(Box.createVerticalGlue());
            ordersListPanel.add(empty);
            ordersListPanel.add(Box.createVerticalGlue());
        } 
        else {
            for (StandingOrder order : orders) {
                ordersListPanel.add(createOrderItem(order));
                ordersListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        ordersListPanel.revalidate();
        ordersListPanel.repaint();
    }

    private JPanel createOrderItem(StandingOrder order) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        item.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel left = new JPanel(new GridLayout(4, 1, 0, 5));
        left.setOpaque(false);
        
        String typeStr = order.getOrderType().toString().replace("_", " ");
        String destination = order.getDestinationIdentifier();
        
        // Display logic based on order type
        String displayText = typeStr + " → " + destination;
        
        // For bill payment orders, show RF code and business username
        if (order.getRfCode() != null && !order.getRfCode().isEmpty()) {
            // Find the bill by RF code to get the issuer (business)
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
            } else {
                displayText = typeStr + " → " + order.getRfCode();
            }
        } 
        // For other orders, try to get the account owner name for display
        else {
            Account destAccount = bankService.getAccountDAO().getEntity(destination);
            if (destAccount != null && destAccount.getOwner() != null) {
                String ownerName = destAccount.getOwner().getUsername();
                displayText = typeStr + " → " + destination + " (" + ownerName + ")";
            }
        }
        
        JLabel type = new JLabel(displayText);
        type.setFont(new Font("Segoe UI", Font.BOLD, 15));
        type.setForeground(new Color(17, 24, 39));
        
        JLabel desc = new JLabel(order.getDescription());
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(new Color(107, 114, 128));
        
        // For bill payments, show max amount; for transfers, show fixed amount
        double displayAmount = (order.getAmount() == 0.0) ? order.getMaxAmount() : order.getAmount();
        String amountPrefix = (order.getAmount() == 0.0) ? "Max: €" : "€";
        
        String freqText = String.format("%s%.2f every %d month%s on day %d (fee: €%.2f)", 
            amountPrefix,
            displayAmount, 
            order.getFrequencyInMonths(), 
            order.getFrequencyInMonths() == 1 ? "" : "s",
            order.getExecutionDay(),
            calculateOrderFee(order));
        JLabel detail = new JLabel(freqText);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        detail.setForeground(new Color(107, 114, 128));
        
        JLabel next = new JLabel("Next: " + order.getNextExecutionDate());
        next.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        next.setForeground(new Color(79, 70, 229));

        left.add(type);
        left.add(desc);
        left.add(detail);
        left.add(next);

        item.add(left, BorderLayout.CENTER);

        if (order.isActive()) {
            JButton cancelBtn = new JButton("Cancel");
            cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            cancelBtn.setBackground(Color.WHITE);
            cancelBtn.setForeground(new Color(239, 68, 68));
            cancelBtn.setFocusPainted(false);
            cancelBtn.setBorderPainted(true);
            cancelBtn.setOpaque(true);
            cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            cancelBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(239, 68, 68)),
                new EmptyBorder(10, 20, 10, 20)
            ));
            cancelBtn.addActionListener(e -> cancelOrder(order));
            item.add(cancelBtn, BorderLayout.EAST);
        } 
        else {
            JLabel status = new JLabel("Inactive");
            status.setForeground(new Color(107, 114, 128));
            item.add(status, BorderLayout.EAST);
        }

        return item;
    }

    private void refreshView(String viewName) {
        switch (viewName) {
            case "accounts": 
                refreshAccountsPanel(); 
                break;
            case "bills": 
                refreshBillsPanel(); 
                break;
            case "orders": 
                refreshStandingOrdersPanel(); 
                break;
        }
    }

    private void showCreateAccount() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel lblAmount = new JLabel("Initial Deposit:");
        lblAmount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField fieldAmount = new JTextField();
        fieldAmount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel lblInterest = new JLabel("Interest Rate (% per year, default 2%):");
        lblInterest.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField fieldInterest = new JTextField("2.0");
        fieldInterest.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel lblFee = new JLabel("Maintenance Fee (€/month, default 0):");
        lblFee.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField fieldFee = new JTextField("0");
        fieldFee.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(lblAmount);
        panel.add(fieldAmount);
        panel.add(lblInterest);
        panel.add(fieldInterest);
        panel.add(lblFee);
        panel.add(fieldFee);

        int result = JOptionPane.showConfirmDialog(this, panel, "Create Account", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                double amount = Double.parseDouble(fieldAmount.getText());
                if (amount < 0) {
                    throw new NumberFormatException();
                }
                double interestRate = Double.parseDouble(fieldInterest.getText()) / 100.0; // Convert percentage to decimal
                double maintenanceFee = Double.parseDouble(fieldFee.getText());
                
                Account account = bankService.createUserAccount(amount, interestRate, maintenanceFee);
                if (account != null) {
                    bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Account created: " + account.getAccountNumber());
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid input values", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showStatements(Account account) {
        JDialog dialog = new JDialog(controller.getMainFrame(), "Statements - " + account.getAccountNumber(), true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);
        
        String[] cols = {"Date", "Time", "Description", "Amount (€)", "Balance (€)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        
        List<Statement> statements = bankService.getStatementsForAccount(account);
        // show newest first
        for(int i = statements.size() - 1; i >= 0; i--) {
            Statement s = statements.get(i);
            model.addRow(new Object[]{s.getDate(), s.getTime(), s.getDescription(), String.format("%.2f", s.getAmount()), String.format("%.2f", s.getBalanceAfter())});
        }
        
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(243, 244, 246));
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        dialog.add(new JScrollPane(table));
        dialog.setVisible(true);
    }

    private void showPayBill(Bill bill) {
        List<Account> accounts = bankService.getUserAccounts();
        JComboBox<String> accCombo = new JComboBox<>();
        accounts.forEach(a -> accCombo.addItem(a.getAccountNumber() + " (€ " + a.getBalance() + ")"));
        
        int result = JOptionPane.showConfirmDialog(this, accCombo, "Pay Bill (€ " + bill.getAmount() + " + 0.50 € Fee)", JOptionPane.OK_CANCEL_OPTION);
        if(result == JOptionPane.OK_OPTION) {
            String accNum = ((String)accCombo.getSelectedItem()).split(" ")[0];
            Account acc = bankService.getUserAccountById(accNum);
            if(bankService.initiateBillPayment(bill, acc)) {
                bankService.getBillDAO().save();
                bankService.getAccountDAO().save();
                refreshBillsPanel();
                refreshAccountsPanel();
                JOptionPane.showMessageDialog(this, "Paid!");
            } 
            else {
                JOptionPane.showMessageDialog(this, "Payment failed");
            }
        }
    }

    private void showCreateOrder() {
        JPanel contentPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        String[] types = {"Simple Transfer", "Interbank Transfer", "Bill Payment"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        
        JComboBox<String> fromBox = new JComboBox<>();
        List<Account> userAccounts = bankService.getUserAccounts();
        userAccounts.forEach(a -> fromBox.addItem(a.getAccountNumber()));
        
        // Dynamic target field
        JPanel targetPanel = new JPanel(new BorderLayout());
        JComboBox<String> toCombo = new JComboBox<>();
        JTextField toField = new JTextField();
        JTextField rfCodeField = new JTextField();
        JLabel toHintLabel = new JLabel();
        toHintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        toHintLabel.setForeground(new Color(107, 114, 128));
        
        // Initial setup for Simple Transfer
        List<Account> allAccounts = bankService.getAccountDAO().getEntities();
        String selectedFrom = (String)fromBox.getSelectedItem();
        allAccounts.stream()
            .filter(a -> selectedFrom == null || !a.getAccountNumber().equals(selectedFrom))
            .forEach(a -> toCombo.addItem(a.getAccountNumber() + " (€ " + String.format("%.2f", a.getBalance()) + ")"));
        targetPanel.add(toCombo, BorderLayout.CENTER);
        
        JTextField amountField = new JTextField();
        JLabel amountLabel = new JLabel("Amount:");
        JTextField friendlyNameField = new JTextField();
        JTextField descField = new JTextField("Standing Order");
        JTextField freqMonthsField = new JTextField("1");
        JTextField execDayField = new JTextField("1");
        JTextField startField = new JTextField(LocalDate.now().toString());
        JTextField endField = new JTextField("");
        
        // Update target dropdown when source changes
        fromBox.addActionListener(e -> {
            String selected = (String)typeBox.getSelectedItem();
            String fromAccount = (String)fromBox.getSelectedItem();
            
            if(selected.contains("Simple")) {
                toCombo.removeAllItems();
                allAccounts.stream()
                    .filter(a -> fromAccount == null || !a.getAccountNumber().equals(fromAccount))
                    .forEach(a -> toCombo.addItem(a.getAccountNumber() + " (€ " + String.format("%.2f", a.getBalance()) + ")"));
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
                amountField.setEnabled(true);
            } 
            else if(selected.contains("Interbank")) {
                toField.setText("");
                toHintLabel.setText("Enter IBAN (e.g., USXXX... or GRXXX...)");
                JPanel interbankPanel = new JPanel(new BorderLayout());
                interbankPanel.add(toField, BorderLayout.CENTER);
                interbankPanel.add(toHintLabel, BorderLayout.SOUTH);
                targetPanel.add(interbankPanel, BorderLayout.CENTER);
                amountLabel.setText("Amount:");
                amountField.setEnabled(true);
            } 
            else if(selected.contains("Bill")) {
                rfCodeField.setText("");
                toHintLabel.setText("Enter RF Code from bill (e.g., RF10203040)");
                JPanel billPanel = new JPanel(new BorderLayout());
                billPanel.add(rfCodeField, BorderLayout.CENTER);
                billPanel.add(toHintLabel, BorderLayout.SOUTH);
                targetPanel.add(billPanel, BorderLayout.CENTER);
                amountLabel.setText("Max Amount:");
                amountField.setText("");
                amountField.setEnabled(true);
            }
            
            targetPanel.revalidate();
            targetPanel.repaint();
        });
        
        contentPanel.add(new JLabel("Type:")); contentPanel.add(typeBox);
        contentPanel.add(new JLabel("From:")); contentPanel.add(fromBox);
        contentPanel.add(new JLabel("To IBAN/RF Code:")); contentPanel.add(targetPanel);
        contentPanel.add(amountLabel); contentPanel.add(amountField);
        contentPanel.add(new JLabel("Description:")); contentPanel.add(descField);
        contentPanel.add(new JLabel("Frequency (months):")); contentPanel.add(freqMonthsField);
        contentPanel.add(new JLabel("Execution Day (1-31):")); contentPanel.add(execDayField);
        contentPanel.add(new JLabel("Start Date:")); contentPanel.add(startField);
        contentPanel.add(new JLabel("End Date:")); contentPanel.add(endField);
        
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
        
        // Show/hide friendly name based on type
        typeBox.addActionListener(e -> {
            boolean isBillPayment = ((String)typeBox.getSelectedItem()).contains("Bill");
            friendlyNameLabel.setVisible(isBillPayment);
            friendlyNameField.setVisible(isBillPayment);
            contentPanel.revalidate();
        });
        
        // Wrap in scroll pane with fixed size
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setPreferredSize(new Dimension(500, 350));
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        int response = JOptionPane.showConfirmDialog(this, scrollPane, "New Standing Order", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(response == JOptionPane.OK_OPTION) {
            try {
                Account from = bankService.getUserAccountById((String)fromBox.getSelectedItem());
                String type = (String)typeBox.getSelectedItem();
                
                int freqMonths = Integer.parseInt(freqMonthsField.getText());
                int execDay = Integer.parseInt(execDayField.getText());
                LocalDate startDate = LocalDate.parse(startField.getText());
                
                String endDateText = endField.getText().trim();
                if(endDateText.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "End date is required", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                LocalDate endDate = LocalDate.parse(endDateText);
                
                // Validate frequency and execution day
                if(freqMonths <= 0) {
                    JOptionPane.showMessageDialog(this, "Frequency must be at least 1 month", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if(execDay < 1 || execDay > 31) {
                    JOptionPane.showMessageDialog(this, "Execution day must be between 1 and 31", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Validate end date
                if(endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
                    JOptionPane.showMessageDialog(this, "End date must be after start date", "Invalid Date", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                StandingOrder order = null;
                
                if(type.contains("Bill")) {
                    // Bill Payment - use RF code and max amount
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
                    
                    order = bankService.createBillPaymentStandingOrder(from, rfCode, friendlyName, maxAmount, startDate, freqMonths, execDay, endDate);
                } else {
                    // Simple or Interbank Transfer - use amount
                    double amount = Double.parseDouble(amountField.getText());
                    if(amount <= 0) {
                        JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    String to = "";
                    String description = descField.getText();
                    String friendlyName = descField.getText();
                    
                    if(type.contains("Simple")) {
                        String selected = (String)toCombo.getSelectedItem();
                        to = selected != null ? selected.split(" ")[0] : "";
                        Account dest = bankService.getAccountDAO().getEntity(to);
                        if(dest!=null) 
                            order = bankService.createNewStandingOrder(from, dest, amount, description, friendlyName, startDate, freqMonths, execDay, endDate);
                    } 
                    else if(type.contains("Interbank")) {
                        to = toField.getText();
                        order = bankService.createInterbankStandingOrder(from, to, amount, description, friendlyName, startDate, freqMonths, execDay, endDate);
                    }
                }
                
                if(order != null) {
                    bankService.getStandingOrderDAO().save();
                    refreshStandingOrdersPanel();
                    JOptionPane.showMessageDialog(this, "Order Created");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to create order");
                }
            } 
            catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); 
            }
        }
    }

    private void cancelOrder(StandingOrder order) {
        if(JOptionPane.showConfirmDialog(this, "Cancel Order?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            order.cancelOrder();
            bankService.getStandingOrderDAO().save();
            refreshStandingOrdersPanel();
        }
    }

    private void showDeposit() {
        List<Account> accounts = bankService.getUserAccounts();
        if(accounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts available");
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel accLabel = new JLabel("Select Account:");
        accLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JComboBox<String> accCombo = new JComboBox<>();
        accCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        accounts.forEach(a -> accCombo.addItem(a.getAccountNumber() + " (€ " + String.format("%.2f", a.getBalance()) + ")"));
        
        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField descField = new JTextField("Deposit");
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(accLabel);
        panel.add(accCombo);
        panel.add(amountLabel);
        panel.add(amountField);
        panel.add(descLabel);
        panel.add(descField);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Deposit", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(res == JOptionPane.OK_OPTION) {
            try {
                String accNum = ((String)accCombo.getSelectedItem()).split(" ")[0];
                Account acc = bankService.getUserAccountById(accNum);
                double amount = Double.parseDouble(amountField.getText());
                
                if(amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if(bankService.initiateDeposit(acc, amount, descField.getText())) {
                    bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Success!");
                }
            } 
            catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Invalid input"); 
            }
        }
    }
    
    private void showWithdraw() {
        List<Account> accounts = bankService.getUserAccounts();
        if(accounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts available");
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel accLabel = new JLabel("Select Account:");
        accLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JComboBox<String> accCombo = new JComboBox<>();
        accCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        accounts.forEach(a -> accCombo.addItem(a.getAccountNumber() + " (€ " + String.format("%.2f", a.getBalance()) + ")"));
        
        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField descField = new JTextField("Withdrawal");
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(accLabel);
        panel.add(accCombo);
        panel.add(amountLabel);
        panel.add(amountField);
        panel.add(descLabel);
        panel.add(descField);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Withdraw", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(res == JOptionPane.OK_OPTION) {
            try {
                String accNum = ((String)accCombo.getSelectedItem()).split(" ")[0];
                Account acc = bankService.getUserAccountById(accNum);
                double amount = Double.parseDouble(amountField.getText());
                if(bankService.initiateWithdrawal(acc, amount, descField.getText())) {
                    bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Success!");
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient funds");
                }
            } 
            catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Invalid input"); 
            }
        }
    }
    
    private void showTransfer() {
        List<Account> userAccounts = bankService.getUserAccounts();
        if(userAccounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts available");
            return;
        }
        
        List<Account> allAccounts = bankService.getAccountDAO().getEntities();
        
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel fromLabel = new JLabel("From Account:");
        fromLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JComboBox<String> fromCombo = new JComboBox<>();
        fromCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel toLabel = new JLabel("To Account:");
        toLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JComboBox<String> toCombo = new JComboBox<>();
        toCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField descField = new JTextField("Transfer");
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // only user's accounts
        userAccounts.forEach(a -> {
            String item = a.getAccountNumber() + " (€ " + String.format("%.2f", a.getBalance()) + ")";
            fromCombo.addItem(item);
        });
        
        // all accounts except selected source
        String selectedFrom = (String)fromCombo.getSelectedItem();
        String selectedFromAccNum = selectedFrom != null ? selectedFrom.split(" ")[0] : null;
        allAccounts.stream()
            .filter(a -> !a.getAccountNumber().equals(selectedFromAccNum))
            .forEach(a -> toCombo.addItem(a.getAccountNumber() + " (€ " + String.format("%.2f", a.getBalance()) + ")"));
        
        // Update destination dropdown when source changes
        fromCombo.addActionListener(e -> {
            String from = (String)fromCombo.getSelectedItem();
            if(from != null) {
                String fromAccNum = from.split(" ")[0];
                toCombo.removeAllItems();
                allAccounts.stream()
                    .filter(a -> !a.getAccountNumber().equals(fromAccNum))
                    .forEach(a -> toCombo.addItem(a.getAccountNumber() + " (€ " + String.format("%.2f", a.getBalance()) + ")"));
            }
        });
        
        panel.add(fromLabel);
        panel.add(fromCombo);
        panel.add(toLabel);
        panel.add(toCombo);
        panel.add(amountLabel);
        panel.add(amountField);
        panel.add(descLabel);
        panel.add(descField);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Internal Transfer", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(res == JOptionPane.OK_OPTION) {
            try {
                String fromAccNum = ((String)fromCombo.getSelectedItem()).split(" ")[0];
                String toAccNum = ((String)toCombo.getSelectedItem()).split(" ")[0];
                
                Account source = bankService.getUserAccountById(fromAccNum);
                Account dest = bankService.getAccountDAO().getEntity(toAccNum);
                double amount = Double.parseDouble(amountField.getText());
                
                if(bankService.initiateSimpleTransfer(source, dest, amount, descField.getText())) {
                    bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Transfer Successful");
                } else {
                    JOptionPane.showMessageDialog(this, "Transfer Failed");
                }
            } 
            catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); 
            }
        }
    }
    
    private void showInterbank() {
        List<Account> accounts = bankService.getUserAccounts();
        if(accounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts available");
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel accLabel = new JLabel("From Account:");
        accLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JComboBox<String> accCombo = new JComboBox<>();
        accCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        accounts.forEach(a -> accCombo.addItem(a.getAccountNumber() + " (€ " + String.format("%.2f", a.getBalance()) + ")"));
        
        JLabel ibanLabel = new JLabel("To IBAN:");
        ibanLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField ibanField = new JTextField();
        ibanField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField descField = new JTextField("Interbank Transfer");
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel feeLabel = new JLabel("Fee:");
        feeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JLabel feeValue = new JLabel("1.50 €");
        feeValue.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(accLabel);
        panel.add(accCombo);
        panel.add(ibanLabel);
        panel.add(ibanField);
        panel.add(amountLabel);
        panel.add(amountField);
        panel.add(descLabel);
        panel.add(descField);
        panel.add(feeLabel);
        panel.add(feeValue);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Interbank Transfer", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(res == JOptionPane.OK_OPTION) {
            try {
                String accNum = ((String)accCombo.getSelectedItem()).split(" ")[0];
                Account source = bankService.getUserAccountById(accNum);
                double amount = Double.parseDouble(amountField.getText());
                
                if(bankService.initiateInterBankTransfer(source, ibanField.getText(), amount, descField.getText())) {
                    bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Transfer Successful");
                } else {
                    JOptionPane.showMessageDialog(this, "Transfer Failed");
                }
            } 
            catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); 
            }
        }
    }
    
    /**
     * Calculate standing order fee based on order type and destination
     */
    private double calculateOrderFee(StandingOrder order) {
        OrderType type = order.getOrderType();
        String destination = order.getDestinationIdentifier();
        
        if (type == OrderType.BILL_PAYMENT) {
            return 0.30;
        } else if (type == OrderType.SIMPLE_TRANSFER) {
            return 0.10;
        } else if (type == OrderType.INTERBANK_TRANSFER) {
            if (destination != null) {
                if (destination.startsWith("DU")) {
                    return 1.20;
                } else if (destination.startsWith("US")) {
                    return 4.00;
                }
            }
            return 1.20; // Default
        }
        return 0.0;
    }
}