package ebanking.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.HashMap;
import ebanking.controllers.Controller;
import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.orders.StandingOrder;
import ebanking.model.services.BankService;
import ebanking.model.statement.Statement;
import ebanking.model.users.*;
import java.time.format.DateTimeFormatter;

// Main structure of the dashboards
public abstract class MainDashboardPanel extends JPanel {
    
    protected BankService bankService;
    protected Controller controller;
    protected CardLayout cardLayout;
    protected JPanel contentPanel, accountsGrid, billsPanel, ordersPanel;
    protected HashMap<String, JButton> tabs = new HashMap<>();
    protected User currentUser;

    // Default constructor
    public MainDashboardPanel() { }

    // Abstract methods
    protected abstract String getUserDisplayName();
    protected abstract String getBillsTabLabel();
    protected abstract void showCreateBill();
    protected abstract void showCreateOrder();
    protected abstract void refreshBillsPanel();
    protected abstract JPanel createBillItem(Bill bill, String currentDate);
    protected abstract JPanel createOrderItem(StandingOrder order);
    protected abstract JPanel createBillsView();

    public JPanel createSidebar() {
        // initialize sidebar panel
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(229, 231, 235)));

        // title of the app at the top
        JPanel titleBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 25));
        titleBox.setBackground(Color.WHITE);
        JLabel title = new JLabel("Bank Of TUC");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(79, 70, 229));
        titleBox.add(title);
        sidebar.add(titleBox, BorderLayout.NORTH);

        // tabs below the title
        JPanel tabs = new JPanel();
        tabs.setLayout(new BoxLayout(tabs, BoxLayout.Y_AXIS));
        tabs.setBackground(Color.WHITE);
        tabs.setBorder(new EmptyBorder(20, 15, 20, 15));
        addTabButton(tabs, "Accounts", "accounts");
        addTabButton(tabs, "Transactions", "transactions");
        addTabButton(tabs, getBillsTabLabel(), "bills");
        addTabButton(tabs, "Standing Orders", "orders");
        sidebar.add(tabs, BorderLayout.CENTER);

        // logout button at the bottom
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

    public void addTabButton(JPanel panel, String text, String viewName) {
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

    public void updateTabState(String activeView) {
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


    public JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(25, 30, 0, 30));

        // welcome text and date
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        JLabel title = new JLabel("Welcome, " + getUserDisplayName());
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
        createAccountButton.setOpaque(true);
        createAccountButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createAccountButton.setBorder(new EmptyBorder(10, 20, 10, 20));
        createAccountButton.addActionListener(e -> showCreateAccount());
        createAccountBox.add(createAccountButton);
        header.add(createAccountBox, BorderLayout.EAST);
        return header;
    }

    public JPanel createAccountsView() {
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


    public void refreshAccountsPanel() {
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

    public JPanel createTransactionsView() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel title = new JLabel("Transactions");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.DARK_GRAY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(1000, 400));
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        grid.add(createActionCard("Deposit", "Add money to your accounts", e -> showDeposit()));
        grid.add(createActionCard("Withdraw", "Cash out from your accounts", e -> showWithdraw()));
        grid.add(createActionCard("Simple Transfer", "Move money between accounts", e -> showTransfer()));
        grid.add(createActionCard("Interbank Transfer", "Send money to other banks", e -> showInterbank()));
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(grid);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    public JPanel createActionCard(String title, String subtitle, ActionListener action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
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
        sLbl.setForeground(Color.GRAY);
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

    public JPanel createOrdersView() {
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

        ordersPanel = new JPanel();
        ordersPanel.setLayout(new BoxLayout(ordersPanel, BoxLayout.Y_AXIS));
        ordersPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(ordersPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scroll, BorderLayout.CENTER);
        refreshStandingOrdersPanel();
        return panel;
    }

    public void refreshStandingOrdersPanel() {
        ordersPanel.removeAll();
        List<StandingOrder> orders = bankService.getUserStandingOrders();

        if (orders.isEmpty()) {
            JLabel empty = new JLabel("No active standing orders.");
            empty.setFont(new Font("Segoe UI", Font.BOLD, 18));
            empty.setForeground(Color.GRAY);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            ordersPanel.add(Box.createVerticalGlue());
            ordersPanel.add(empty);
            ordersPanel.add(Box.createVerticalGlue());
        } 
        else {
            for (StandingOrder order : orders) {
                ordersPanel.add(createOrderItem(order));
                ordersPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        ordersPanel.revalidate();
        ordersPanel.repaint();
    }

    public void refreshView(String viewName) {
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
    
    public JPanel createAccountRow(Account account) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel left = new JPanel(new GridLayout(3, 1, 0, 5));
        left.setOpaque(false);
        
        // Account number
        JLabel accountNumber = new JLabel(account.getAccountNumber());
        accountNumber.setFont(new Font("Segoe UI", Font.BOLD, 15));
        accountNumber.setForeground(Color.DARK_GRAY);
        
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
            } else if (owner instanceof Business) {
                ownersText.append(((Business) owner).getBusinessName());
            }
            if (i < owners.size() - 1) {
                ownersText.append(", ");
            }
        }
        JLabel ownersLabel = new JLabel(ownersText.toString());
        ownersLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ownersLabel.setForeground(new Color(107, 114, 128));
        
        left.add(accountNumber);
        left.add(balance);
        left.add(ownersLabel);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        JButton statementsBtn = new JButton("Statements");
        statementsBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statementsBtn.setForeground(Color.BLUE.darker());
        statementsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        statementsBtn.addActionListener(e -> showStatements(account));
        right.add(statementsBtn);
        row.add(left, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }
    
    public void showCreateAccount() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel lblAmount = new JLabel("Initial Deposit:");
        lblAmount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField fieldAmount = new JTextField();
        fieldAmount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel lblInterest = new JLabel("Interest Rate (% per year):");
        lblInterest.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField fieldInterest = new JTextField();
        fieldInterest.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel lblFee = new JLabel("Maintenance Fee (€/month):");
        lblFee.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField fieldFee = new JTextField();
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
                double interestRate = Double.parseDouble(fieldInterest.getText()) / 100.0;
                double maintenanceFee = Double.parseDouble(fieldFee.getText());
                
                Account account = bankService.createUserAccount(amount, interestRate, maintenanceFee);
                if (account != null) {
                    // bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Account created: " + account.getAccountNumber());
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid input values", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void showStatements(Account account) {
        JDialog dialog = new JDialog(controller.getMainPanel(), "Statements - " + account.getAccountNumber(), true);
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
        header.setBackground(Color.LIGHT_GRAY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dialog.add(new JScrollPane(table));
        dialog.setVisible(true);
    }

    public void cancelOrder(StandingOrder order) {
        if(JOptionPane.showConfirmDialog(this, "Cancel Order?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            order.cancelOrder();
            // bankService.getStandingOrderDAO().save();
            refreshStandingOrdersPanel();
        }
    }
    
    public void showDeposit() {
        List<Account> accounts = bankService.getUserAccounts();
        if(accounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts available");
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        JLabel accLbl = new JLabel("Select Account:");
        accLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JComboBox<String> accCombo = new JComboBox<>();
        accounts.forEach(a -> accCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
        accCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel amountLbl = new JLabel("Amount:");
        amountLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel descLbl = new JLabel("Description:");
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField descField = new JTextField("Deposit");
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(accLbl);
        panel.add(accCombo);
        panel.add(amountLbl);
        panel.add(amountField);
        panel.add(descLbl);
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
                    // bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Success!");
                }
            } 
            catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Invalid input"); 
            }
        }
    }
    
    public void showWithdraw() {
        List<Account> accounts = bankService.getUserAccounts();
        if(accounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts available");
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        
        JLabel accLbl = new JLabel("Select Account:");
        accLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JComboBox<String> accCombo = new JComboBox<>();
        accounts.forEach(a -> accCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
        accCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel amountLbl = new JLabel("Amount:");
        amountLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel descLbl = new JLabel("Description:");
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField descField = new JTextField("Withdrawal");
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(accLbl);
        panel.add(accCombo);
        panel.add(amountLbl);
        panel.add(amountField);
        panel.add(descLbl);
        panel.add(descField);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Withdraw", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(res == JOptionPane.OK_OPTION) {
            try {
                String accNum = ((String)accCombo.getSelectedItem()).split(" ")[0];
                Account acc = bankService.getUserAccountById(accNum);
                double amount = Double.parseDouble(amountField.getText());
                
                if(amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if(bankService.initiateWithdrawal(acc, amount, descField.getText())) {
                    // bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Success!");
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient funds", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } 
            catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Invalid input"); 
            }
        }
    }
    
    public void showTransfer() {
        List<Account> userAccounts = bankService.getUserAccounts();
        if(userAccounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts available");
            return;
        }
        
        List<Account> allAccounts = bankService.getAccountDAO().getEntities();
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        JLabel fromLbl = new JLabel("From Account:");
        fromLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JComboBox<String> fromCombo = new JComboBox<>();
        fromCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel toLbl = new JLabel("To Account:");
        toLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JComboBox<String> toCombo = new JComboBox<>();
        toCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel amountLbl = new JLabel("Amount:");
        amountLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel descLbl = new JLabel("Description:");
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField descField = new JTextField("Internal Transfer");
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // only user's accounts
        for (Account a : userAccounts) {
            String item = a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")";
            fromCombo.addItem(item);
        }
        
        // all accounts except selected source
        String selectedFrom = (String)fromCombo.getSelectedItem();
        String selectedFromAccNum = selectedFrom != null ? selectedFrom.split(" ")[0] : null;
        for (Account a : allAccounts) {
            if (!a.getAccountNumber().equals(selectedFromAccNum)) {
                toCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")");
            }
        }

        // Update destination dropdown when source changes
        fromCombo.addActionListener(e -> {
            String from = (String)fromCombo.getSelectedItem();
            if(from != null) {
                String fromAccNum = from.split(" ")[0];
                toCombo.removeAllItems();
                for (Account a : allAccounts) {
                    if (!a.getAccountNumber().equals(fromAccNum)) {
                        toCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")");
                    }
                }
            }
        });
        
        panel.add(fromLbl);
        panel.add(fromCombo);
        panel.add(toLbl);
        panel.add(toCombo);
        panel.add(amountLbl);
        panel.add(amountField);
        panel.add(descLbl);
        panel.add(descField);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Simple Transfer", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(res == JOptionPane.OK_OPTION) {
            try {
                String fromAccNum = ((String)fromCombo.getSelectedItem()).split(" ")[0];
                String toAccNum = ((String)toCombo.getSelectedItem()).split(" ")[0];
                
                Account source = bankService.getUserAccountById(fromAccNum);
                Account dest = bankService.getAccountDAO().getEntity(toAccNum);
                double amount = Double.parseDouble(amountField.getText());
                
                if(amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if(bankService.initiateSimpleTransfer(source, dest, amount, descField.getText())) {
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Transfer Successful!");
                } else {
                    JOptionPane.showMessageDialog(this, "Transfer Failed - Insufficient funds", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } 
            catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    public void showInterbank() {
        List<Account> accounts = bankService.getUserAccounts();
        if(accounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts available");
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        JComboBox<String> accCombo = new JComboBox<>();
        accounts.forEach(a -> accCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
        accCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField ibanField = new JTextField();
        ibanField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField descField = new JTextField("Interbank Transfer");
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel from = new JLabel("From Account:");
        from.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel to = new JLabel("To IBAN:");
        to.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JLabel amountLbl = new JLabel("Amount:");
        amountLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JLabel descLbl = new JLabel("Description:");
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        panel.add(from);
        panel.add(accCombo);
        panel.add(to);
        panel.add(ibanField);
        panel.add(amountLbl);
        panel.add(amountField);
        panel.add(descLbl);
        panel.add(descField);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Interbank Transfer", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(res == JOptionPane.OK_OPTION) {
            try {
                String accountNum = ((String)accCombo.getSelectedItem()).split(" ")[0];
                Account source = bankService.getUserAccountById(accountNum);
                double amount = Double.parseDouble(amountField.getText());
                
                if(amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if(bankService.initiateInterBankTransfer(source, ibanField.getText(), amount, descField.getText())) {
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Transfer Successful!");
                } 
                else {
                    JOptionPane.showMessageDialog(this, "Transfer Failed - Insufficient funds", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } 
            catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

} 