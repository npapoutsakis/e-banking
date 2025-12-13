package ebanking.view;

import ebanking.controllers.Controller;
import ebanking.model.accounts.Account;
import ebanking.model.accounts.BusinessAccount;
import ebanking.model.bill.Bill;
import ebanking.model.orders.StandingOrder;
import ebanking.model.services.BankService;
import ebanking.model.statement.Statement;
import ebanking.model.users.Person;

import javax.swing.*;
import javax.swing.border.Border;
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

public class PersonDashboard extends JPanel {

    private Controller controller;
    private BankService bankService;
    private Person currentUser;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Map<String, JButton> navButtons = new HashMap<>();
    String currentView = "accounts";

    // Panels that need refreshing
    private JPanel accountsGrid;
    private JPanel billsListPanel;
    private JPanel ordersListPanel;

    public PersonDashboard(Controller controller) {
        this.controller = controller;
        this.bankService = controller.getBankService();
        if (bankService.getCurrentUser() instanceof Person) {
            this.currentUser = (Person) bankService.getCurrentUser();
        }
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        add(createSidebar(), BorderLayout.WEST);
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
        add(mainArea, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BorderLayout());
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(229, 231, 235)));

        // Brand
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 25));
        brandPanel.setBackground(Color.WHITE);
        
        JLabel brandLabel = new JLabel("Bank Of TUC");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brandLabel.setForeground(new Color(79, 70, 229));
        
        brandPanel.add(brandLabel);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Navigation
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(Color.WHITE);
        navPanel.setBorder(new EmptyBorder(20, 15, 20, 15));
        addNavButton(navPanel, "Dashboard", "accounts");
        addNavButton(navPanel, "Transactions", "transactions");
        addNavButton(navPanel, "Pay Bills", "bills");
        addNavButton(navPanel, "Standing Orders", "orders");

        sidebar.add(navPanel, BorderLayout.CENTER);

        // User Profile with Logout Button
        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setBackground(new Color(249, 250, 251));
        userPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)));
        userPanel.setPreferredSize(new Dimension(0, 80));
        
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
        userPanel.add(logoutBtn, BorderLayout.CENTER);
        sidebar.add(userPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavButton(JPanel panel, String text, String viewName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(viewName.equals("accounts") ? new Color(79, 70, 229) : new Color(107, 114, 128));
        btn.setBackground(viewName.equals("accounts") ? new Color(238, 242, 255) : Color.WHITE);
        btn.setBorder(new EmptyBorder(12, 20, 12, 20));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(240, 50));
        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, viewName);
            updateNavState(viewName);
            refreshView(viewName);
        });
        navButtons.put(viewName, btn);
        panel.add(btn);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    private void updateNavState(String activeView) {
        navButtons.forEach((view, btn) -> {
            if (view.equals(activeView)) {
                btn.setForeground(new Color(79, 70, 229));
                btn.setBackground(new Color(238, 242, 255));
            } else {
                btn.setForeground(new Color(107, 114, 128));
                btn.setBackground(Color.WHITE);
            }
        });
        this.currentView = activeView;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(25, 30, 0, 30));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        String fullName = currentUser != null ? currentUser.getFirstName() + " " + currentUser.getLastName() : "User";
        JLabel title = new JLabel("Welcome, " + fullName);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(17, 24, 39));
        
        JLabel dateLabel = new JLabel(bankService.getSystemDate().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(new Color(107, 114, 128));
        textPanel.add(title);
        textPanel.add(dateLabel);

        header.add(textPanel, BorderLayout.WEST);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        
        JButton createAccountButton = new JButton("+ New Account") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        createAccountButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createAccountButton.setBackground(new Color(79, 70, 229));
        createAccountButton.setForeground(Color.WHITE);
        createAccountButton.setFocusPainted(false);
        createAccountButton.setBorderPainted(false);
        createAccountButton.setContentAreaFilled(false);
        createAccountButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createAccountButton.setBorder(new EmptyBorder(10, 20, 10, 20));
        createAccountButton.addActionListener(e -> showCreateAccountDialog());
        buttonPanel.add(createAccountButton);
        
        header.add(buttonPanel, BorderLayout.EAST);

        return header;
    }

    // ================= VIEWS =================

    private JPanel createAccountsView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        accountsGrid = new JPanel();
        accountsGrid.setLayout(new BoxLayout(accountsGrid, BoxLayout.Y_AXIS));
        accountsGrid.setOpaque(false);
        
        JScrollPane scroll = new JScrollPane(accountsGrid);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(scroll, BorderLayout.CENTER);
        refreshAccountsPanel();
        return panel;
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
        } else {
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
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        row.setBorder(BorderFactory.createCompoundBorder(
            new Border() {
                public Insets getBorderInsets(Component c) { return new Insets(11, 11, 12, 10); }
                public boolean isBorderOpaque() { return true; }
                public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(229, 231, 235));
                    g2.drawRoundRect(x, y, w-1, h-1, 10, 10);
                }
            },
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 5));
        left.setOpaque(false);
        
        // Account number
        JLabel accountNumLbl = new JLabel(account.getAccountNumber());
        accountNumLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        accountNumLbl.setForeground(new Color(17, 24, 39));
        
        // Balance
        JLabel balanceLbl = new JLabel(String.format("Balance: €%.2f", account.getBalance()));
        balanceLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        balanceLbl.setForeground(new Color(79, 70, 229));

        left.add(accountNumLbl);
        left.add(balanceLbl);

        row.add(left, BorderLayout.CENTER);

        // Right side - buttons
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightPanel.setOpaque(false);
        
        // Statements button
        JButton statementsBtn = new JButton("Statements") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        statementsBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statementsBtn.setBackground(new Color(79, 70, 229));
        statementsBtn.setForeground(Color.WHITE);
        statementsBtn.setFocusPainted(false);
        statementsBtn.setBorderPainted(false);
        statementsBtn.setContentAreaFilled(false);
        statementsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        statementsBtn.setBorder(new EmptyBorder(10, 20, 10, 20));
        statementsBtn.addActionListener(e -> showStatementsDialog(account));
        rightPanel.add(statementsBtn);
        
        // Close button if balance is zero
        if (account.getBalance() == 0.0) {
            JButton closeBtn = new JButton("Close") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    super.paintComponent(g);
                    g2.dispose();
                }
            };
            closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            closeBtn.setBackground(Color.WHITE);
            closeBtn.setForeground(new Color(239, 68, 68));
            closeBtn.setFocusPainted(false);
            closeBtn.setBorderPainted(true);
            closeBtn.setContentAreaFilled(false);
            closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            closeBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(239, 68, 68)),
                new EmptyBorder(10, 20, 10, 20)
            ));
            closeBtn.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(PersonDashboard.this, 
                    "Are you sure you want to close account " + account.getAccountNumber() + "?",
                    "Close Account",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                    
                if (confirm == JOptionPane.YES_OPTION) {
                    bankService.getAccountDAO().remove(account);
                    bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(PersonDashboard.this, "Account closed successfully");
                }
            });
            rightPanel.add(closeBtn);
        }
        
        row.add(rightPanel, BorderLayout.EAST);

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

        grid.add(createActionCard("Deposit Funds", "Add money to your accounts", e -> showQuickDeposit()));
        grid.add(createActionCard("Withdraw Funds", "Cash out from your accounts", e -> showQuickWithdraw()));
        grid.add(createActionCard("Internal Transfer", "Move money between accounts", e -> showQuickTransfer()));
        grid.add(createActionCard("Interbank Transfer", "Send money to other banks", e -> showQuickInterbank()));

        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(grid);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createActionCard(String title, String subtitle, java.awt.event.ActionListener action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new Border() {
                public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(229, 231, 235));
                    g2.drawRoundRect(x, y, width - 1, height - 1, 15, 15);
                    g2.dispose();
                }
                public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
                public boolean isBorderOpaque() { return false; }
            },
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
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(249, 250, 251));
                card.setBorder(BorderFactory.createCompoundBorder(
                    new Border() {
                        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(new Color(79, 70, 229));
                            g2.drawRoundRect(x, y, width - 1, height - 1, 15, 15);
                            g2.dispose();
                        }
                        public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
                        public boolean isBorderOpaque() { return false; }
                    },
                    new EmptyBorder(20, 20, 20, 20)
                ));
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                    new Border() {
                        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(new Color(229, 231, 235));
                            g2.drawRoundRect(x, y, width - 1, height - 1, 15, 15);
                            g2.dispose();
                        }
                        public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
                        public boolean isBorderOpaque() { return false; }
                    },
                    new EmptyBorder(20, 20, 20, 20)
                ));
            }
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
            JLabel empty = new JLabel("You're all caught up! No unpaid bills.");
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
            new Border() {
                public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(229, 231, 235));
                    g2.drawRoundRect(x, y, width - 1, height - 1, 10, 10);
                    g2.dispose();
                }
                public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
                public boolean isBorderOpaque() { return false; }
            },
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

        JButton payBtn = new JButton("Pay Now") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        payBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        payBtn.setBackground(new Color(79, 70, 229));
        payBtn.setForeground(Color.WHITE);
        payBtn.setFocusPainted(false);
        payBtn.setBorderPainted(false);
        payBtn.setContentAreaFilled(false);
        payBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        payBtn.setBorder(new EmptyBorder(10, 20, 10, 20));
        payBtn.addActionListener(e -> showPayBillDialog(bill));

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
        JButton createBtn = new JButton("+ New Order") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createBtn.setBackground(new Color(99, 102, 241));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFocusPainted(false);
        createBtn.setBorderPainted(false);
        createBtn.setContentAreaFilled(false);
        createBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createBtn.setBorder(new EmptyBorder(10, 20, 10, 20));
        createBtn.addActionListener(e -> showCreateOrderDialog());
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
        } else {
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
            new Border() {
                public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(229, 231, 235));
                    g2.drawRoundRect(x, y, width - 1, height - 1, 10, 10);
                    g2.dispose();
                }
                public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
                public boolean isBorderOpaque() { return false; }
            },
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel left = new JPanel(new GridLayout(4, 1, 0, 5));
        left.setOpaque(false);
        
        String typeStr = order.getOrderType().toString().replace("_", " ");
        String destination = order.getDestinationIdentifier();
        
        // Try to get the account owner name for display
        String displayText = typeStr + " → " + destination;
        Account destAccount = bankService.getAccountDAO().getEntity(destination);
        if (destAccount != null && destAccount.getOwner() != null) {
            String ownerName = destAccount.getOwner().getUsername();
            displayText = typeStr + " → " + destination + " (" + ownerName + ")";
        }
        
        JLabel type = new JLabel(displayText);
        type.setFont(new Font("Segoe UI", Font.BOLD, 15));
        type.setForeground(new Color(17, 24, 39));
        
        JLabel desc = new JLabel(order.getDescription());
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(new Color(107, 114, 128));
        
        JLabel detail = new JLabel(String.format("€%.2f every %d days", order.getAmount(), order.getFrequencyInDays()));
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
            JButton cancelBtn = new JButton("Cancel") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    super.paintComponent(g);
                    g2.dispose();
                }
            };
            cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            cancelBtn.setBackground(Color.WHITE);
            cancelBtn.setForeground(new Color(239, 68, 68));
            cancelBtn.setFocusPainted(false);
            cancelBtn.setBorderPainted(true);
            cancelBtn.setContentAreaFilled(false);
            cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            cancelBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(239, 68, 68)),
                new EmptyBorder(10, 20, 10, 20)
            ));
            cancelBtn.addActionListener(e -> cancelOrder(order));
            item.add(cancelBtn, BorderLayout.EAST);
        } else {
            JLabel status = new JLabel("Inactive");
            status.setForeground(new Color(107, 114, 128));
            item.add(status, BorderLayout.EAST);
        }

        return item;
    }

    // ================= ACTIONS & DIALOGS =================

    private void refreshView(String viewName) {
        switch (viewName) {
            case "accounts": refreshAccountsPanel(); break;
            case "bills": refreshBillsPanel(); break;
            case "orders": refreshStandingOrdersPanel(); break;
        }
    }

    private void showCreateAccountDialog() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));
        JLabel lbl = new JLabel("Initial Deposit:");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lbl);
        panel.add(field);

        int result = JOptionPane.showConfirmDialog(this, panel, "Create Account", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                double amount = Double.parseDouble(field.getText());
                if (amount < 0) throw new NumberFormatException();
                Account account = bankService.createUserAccount(amount);
                if (account != null) {
                    bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Account created: " + account.getAccountNumber());
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid amount", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showStatementsDialog(Account account) {
        JDialog dialog = new JDialog(controller.getMainFrame(), "Statements - " + account.getAccountNumber(), true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);
        
        String[] cols = {"Date", "Time", "Description", "Amount (€)", "Balance (€)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        
        List<Statement> statements = bankService.getStatementsForAccount(account);
        // Reverse order to show newest first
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

    private void showPayBillDialog(Bill bill) {
        List<Account> accounts = bankService.getUserAccounts();
        if(accounts.isEmpty()) { JOptionPane.showMessageDialog(this, "No accounts available"); return; }
        
        JComboBox<String> accCombo = new JComboBox<>();
        accounts.forEach(a -> accCombo.addItem(a.getAccountNumber() + " ($" + a.getBalance() + ")"));
        
        int res = JOptionPane.showConfirmDialog(this, accCombo, "Pay Bill ($" + bill.getAmount() + " + $0.50 Fee)", JOptionPane.OK_CANCEL_OPTION);
        if(res == JOptionPane.OK_OPTION) {
            String accNum = ((String)accCombo.getSelectedItem()).split(" ")[0];
            Account acc = bankService.getUserAccountById(accNum);
            if(bankService.initiateBillPayment(bill, acc)) {
                bankService.getBillDAO().save();
                bankService.getAccountDAO().save();
                refreshBillsPanel();
                refreshAccountsPanel();
                JOptionPane.showMessageDialog(this, "Paid!");
            } else {
                JOptionPane.showMessageDialog(this, "Payment failed");
            }
        }
    }

    private void showCreateOrderDialog() {
        JPanel contentPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        String[] types = {"Simple Transfer", "Interbank Transfer", "Bill Payment"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        
        JComboBox<String> fromBox = new JComboBox<>();
        List<Account> userAccounts = bankService.getUserAccounts();
        userAccounts.forEach(a -> fromBox.addItem(a.getAccountNumber()));
        
        // Dynamic target field
        JPanel targetPanel = new JPanel(new BorderLayout());
        JComboBox<String> toCombo = new JComboBox<>();
        JTextField toField = new JTextField();
        JLabel toHintLabel = new JLabel();
        toHintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        toHintLabel.setForeground(new Color(107, 114, 128));
        
        // Initial setup for Simple Transfer
        List<Account> allAccounts = bankService.getAccountDAO().getEntities();
        String selectedFrom = (String)fromBox.getSelectedItem();
        allAccounts.stream()
            .filter(a -> selectedFrom == null || !a.getAccountNumber().equals(selectedFrom))
            .forEach(a -> toCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
        targetPanel.add(toCombo, BorderLayout.CENTER);
        
        JTextField amountField = new JTextField();
        JTextField descField = new JTextField("Standing Order");
        JTextField freqField = new JTextField("30");
        JTextField startField = new JTextField(LocalDate.now().toString());
        JTextField endField = new JTextField(""); // Optional end date
        
        // Update target dropdown when source changes
        fromBox.addActionListener(e -> {
            String selected = (String)typeBox.getSelectedItem();
            String fromAcc = (String)fromBox.getSelectedItem();
            
            if(selected.contains("Simple")) {
                toCombo.removeAllItems();
                allAccounts.stream()
                    .filter(a -> fromAcc == null || !a.getAccountNumber().equals(fromAcc))
                    .forEach(a -> toCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
            } else if(selected.contains("Bill")) {
                toCombo.removeAllItems();
                allAccounts.stream()
                    .filter(a -> a instanceof BusinessAccount)
                    .filter(a -> fromAcc == null || !a.getAccountNumber().equals(fromAcc))
                    .forEach(a -> toCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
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
                    .forEach(a -> toCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
                targetPanel.add(toCombo, BorderLayout.CENTER);
            } else if(selected.contains("Interbank")) {
                toField.setText("");
                toHintLabel.setText("Enter IBAN (e.g., USXXX... or GRXXX...)");
                JPanel interbankPanel = new JPanel(new BorderLayout());
                interbankPanel.add(toField, BorderLayout.CENTER);
                interbankPanel.add(toHintLabel, BorderLayout.SOUTH);
                targetPanel.add(interbankPanel, BorderLayout.CENTER);
            } else if(selected.contains("Bill")) {
                toCombo.removeAllItems();
                allAccounts.stream()
                    .filter(a -> a instanceof BusinessAccount)
                    .filter(a -> fromAcc == null || !a.getAccountNumber().equals(fromAcc))
                    .forEach(a -> toCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
                targetPanel.add(toCombo, BorderLayout.CENTER);
            }
            
            targetPanel.revalidate();
            targetPanel.repaint();
        });
        
        contentPanel.add(new JLabel("Type:")); contentPanel.add(typeBox);
        contentPanel.add(new JLabel("From:")); contentPanel.add(fromBox);
        contentPanel.add(new JLabel("To IBAN:")); contentPanel.add(targetPanel);
        contentPanel.add(new JLabel("Amount:")); contentPanel.add(amountField);
        contentPanel.add(new JLabel("Description:")); contentPanel.add(descField);
        contentPanel.add(new JLabel("Every (days):")); contentPanel.add(freqField);
        contentPanel.add(new JLabel("Start Date:")); contentPanel.add(startField);
        contentPanel.add(new JLabel("End Date (optional):")); contentPanel.add(endField);
        
        // Wrap in scroll pane with fixed size
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setPreferredSize(new Dimension(500, 300));
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        int res = JOptionPane.showConfirmDialog(this, scrollPane, "New Standing Order", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(res == JOptionPane.OK_OPTION) {
            try {
                Account from = bankService.getUserAccountById((String)fromBox.getSelectedItem());
                double amount = Double.parseDouble(amountField.getText());
                
                // Validate positive amount
                if(amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                int freq = Integer.parseInt(freqField.getText());
                LocalDate startDate = LocalDate.parse(startField.getText());
                LocalDate endDate = endField.getText().trim().isEmpty() ? null : LocalDate.parse(endField.getText());
                
                // Validate end date if specified
                if(endDate != null) {
                    if(endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
                        JOptionPane.showMessageDialog(this, "End date must be after start date", "Invalid Date", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                
                String type = (String)typeBox.getSelectedItem();
                String to = "";
                
                if(type.contains("Simple") || type.contains("Bill")) {
                    String selected = (String)toCombo.getSelectedItem();
                    to = selected != null ? selected.split(" ")[0] : "";
                } else {
                    to = toField.getText();
                }
                
                String description = descField.getText();
                
                StandingOrder order = null;
                if(type.contains("Simple")) {
                    Account dest = bankService.getAccountDAO().getEntity(to);
                    if(dest!=null) order = bankService.createNewStandingOrder(from, dest, amount, description, startDate, freq, endDate);
                } else if(type.contains("Interbank")) {
                    order = bankService.createInterbankStandingOrder(from, to, amount, description, startDate, freq, endDate);
                }
                
                if(order != null) {
                    bankService.getStandingOrderDAO().save();
                    refreshStandingOrdersPanel();
                    JOptionPane.showMessageDialog(this, "Order Created");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to create order");
                }
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }

    private void cancelOrder(StandingOrder order) {
        if(JOptionPane.showConfirmDialog(this, "Cancel Order?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            order.cancelOrder();
            bankService.getStandingOrderDAO().save();
            refreshStandingOrdersPanel();
        }
    }

    private void showQuickDeposit() {
        List<Account> accounts = bankService.getUserAccounts();
        if(accounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts available");
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        JComboBox<String> accCombo = new JComboBox<>();
        accounts.forEach(a -> accCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
        JTextField amountField = new JTextField();
        JTextField descField = new JTextField("Deposit");
        
        panel.add(new JLabel("Select Account:"));
        panel.add(accCombo);
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Deposit Funds", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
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
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Invalid input"); }
        }
    }
    private void showQuickWithdraw() {
        List<Account> accounts = bankService.getUserAccounts();
        if(accounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts available");
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        JComboBox<String> accCombo = new JComboBox<>();
        accounts.forEach(a -> accCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
        JTextField amountField = new JTextField();
        JTextField descField = new JTextField("Withdrawal");
        
        panel.add(new JLabel("Select Account:"));
        panel.add(accCombo);
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Withdraw Funds", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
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
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Invalid input"); }
        }
    }
    private void showQuickTransfer() {
        List<Account> userAccounts = bankService.getUserAccounts();
        if(userAccounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts available");
            return;
        }
        
        List<Account> allAccounts = bankService.getAccountDAO().getEntities();
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        JComboBox<String> fromCombo = new JComboBox<>();
        JComboBox<String> toCombo = new JComboBox<>();
        
        // Populate source account dropdown (only user's accounts)
        userAccounts.forEach(a -> {
            String item = a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")";
            fromCombo.addItem(item);
        });
        
        // Initial population of destination dropdown (all accounts except selected source)
        String selectedFrom = (String)fromCombo.getSelectedItem();
        String selectedFromAccNum = selectedFrom != null ? selectedFrom.split(" ")[0] : null;
        allAccounts.stream()
            .filter(a -> !a.getAccountNumber().equals(selectedFromAccNum))
            .forEach(a -> toCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
        
        // Update destination dropdown when source changes
        fromCombo.addActionListener(e -> {
            String from = (String)fromCombo.getSelectedItem();
            if(from != null) {
                String fromAccNum = from.split(" ")[0];
                toCombo.removeAllItems();
                allAccounts.stream()
                    .filter(a -> !a.getAccountNumber().equals(fromAccNum))
                    .forEach(a -> toCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
            }
        });
        
        JTextField amountField = new JTextField();
        JTextField descField = new JTextField("Transfer");
        
        panel.add(new JLabel("From Account:"));
        panel.add(fromCombo);
        panel.add(new JLabel("To Account:"));
        panel.add(toCombo);
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);
        panel.add(new JLabel("Description:"));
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
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }
    private void showQuickInterbank() {
        List<Account> accounts = bankService.getUserAccounts();
        if(accounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts available");
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        JComboBox<String> accCombo = new JComboBox<>();
        accounts.forEach(a -> accCombo.addItem(a.getAccountNumber() + " (€" + String.format("%.2f", a.getBalance()) + ")"));
        JTextField ibanField = new JTextField();
        JTextField amountField = new JTextField();
        JTextField descField = new JTextField("Interbank Transfer");
        
        panel.add(new JLabel("From Account:"));
        panel.add(accCombo);
        panel.add(new JLabel("To IBAN:"));
        panel.add(ibanField);
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        panel.add(new JLabel("Fee: 1.50 €"));
        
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
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }
}