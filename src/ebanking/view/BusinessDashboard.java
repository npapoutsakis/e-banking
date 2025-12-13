package ebanking.view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import ebanking.controllers.Controller;
import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.orders.StandingOrder;
import ebanking.model.services.BankService;
import ebanking.model.statement.Statement;
import ebanking.model.users.Business;
import java.time.format.DateTimeFormatter;

/**
 * Main Business Dashboard View
 */
public class BusinessDashboard extends JPanel {
    // controller and model
    private Controller controller;
    private BankService bankService;
    private Business currentUser;

    // main layout components
    private Map<String, JButton> navButtons = new HashMap<>();
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JPanel accountsPanel;
    private JPanel billsPanel;
    private JPanel ordersPanel;

    public BusinessDashboard(Controller controller) {
        this.controller = controller;
        this.bankService = controller.getBankService();
        this.currentUser = (Business) bankService.getCurrentUser();
        
        // show main frame
        this.setLayout(new BorderLayout());
        
        JPanel main = new JPanel(new BorderLayout());
        cardLayout = new CardLayout();
        
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        contentPanel.add(createAccountsView(), "accounts");
        contentPanel.add(createTransactionsView(), "transactions");
        contentPanel.add(createBillsView(), "bills");
        contentPanel.add(createOrdersView(), "orders");
        
        main.add(createHeader(), BorderLayout.NORTH);
        main.add(contentPanel, BorderLayout.CENTER);
        this.add(createSidebar(), BorderLayout.WEST);
        this.add(main, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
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

        addNavButton(navPanel, "Accounts", "accounts");
        addNavButton(navPanel, "Transactions", "transactions");
        addNavButton(navPanel, "Issued Bills", "bills");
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

        // Navigation action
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
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(25, 30, 0, 30));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        JLabel title = new JLabel("Welcome, " + currentUser.getBusinessName());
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
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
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
        JPanel acounts_list = new JPanel(new BorderLayout());
        acounts_list.setOpaque(false);

        accountsPanel = new JPanel();
        accountsPanel.setLayout(new BoxLayout(accountsPanel, BoxLayout.Y_AXIS));
        accountsPanel.setOpaque(false);
        
        JScrollPane scroll = new JScrollPane(accountsPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        acounts_list.add(scroll, BorderLayout.CENTER);
        refreshAccountsPanel();
        return acounts_list;
    }

    private void refreshAccountsPanel() {
        accountsPanel.removeAll();
        List<Account> accounts = bankService.getUserAccounts();

        if (accounts.isEmpty()) {
            // create empty state if no accounts
            JLabel empty = new JLabel("No business accounts found.");
            empty.setFont(new Font("Segoe UI", Font.BOLD, 18));
            empty.setForeground(new Color(107, 114, 128));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);

            accountsPanel.add(Box.createVerticalGlue());
            accountsPanel.add(empty);
            accountsPanel.add(Box.createVerticalGlue());
        } 
        else {
            for (Account acc : accounts) {
                accountsPanel.add(createAccountRow(acc));
                accountsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        accountsPanel.revalidate();
        accountsPanel.repaint();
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

        JPanel left = new JPanel(new GridLayout(3, 1, 0, 5));
        left.setOpaque(false);
        
        // Account number
        JLabel acountNumber = new JLabel(account.getAccountNumber());
        acountNumber.setFont(new Font("Segoe UI", Font.BOLD, 15));
        acountNumber.setForeground(new Color(17, 24, 39));
        
        // Balance
        JLabel balanceLbl = new JLabel(String.format("Balance: €%.2f", account.getBalance()));
        balanceLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        balanceLbl.setForeground(new Color(79, 70, 229));

        left.add(acountNumber);
        left.add(balanceLbl);

        row.add(left, BorderLayout.CENTER);

        // Right side - Statements button
        JButton statementsButton = new JButton("Statements") {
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
        statementsButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statementsButton.setBackground(new Color(79, 70, 229));
        statementsButton.setForeground(Color.WHITE);
        statementsButton.setFocusPainted(false);
        statementsButton.setBorderPainted(false);
        statementsButton.setContentAreaFilled(false);
        statementsButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        statementsButton.setBorder(new EmptyBorder(10, 20, 10, 20));
        statementsButton.addActionListener(e -> showStatements(account));
        row.add(statementsButton, BorderLayout.EAST);
        return row;
    }

    private JPanel createTransactionsView() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel title = new JLabel("Transactions");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(17, 24, 39));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(1000, 400));
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        grid.add(createActionCard("Deposit", "Add funds to accounts", e -> showDeposit()));
        grid.add(createActionCard("Withdraw", "Withdraw for expenses", e -> showWithdraw()));
        grid.add(createActionCard("Simple Transfer", "Move funds between accounts", e -> showTransfer()));
        grid.add(createActionCard("Interbank Transfer", "Transfer to external account", e -> showInterbank()));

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
                public Insets getBorderInsets(Component c) { return new Insets(16, 16, 17, 15); }
                public boolean isBorderOpaque() { return true; }
                public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(229, 231, 235));
                    g2.drawRoundRect(x, y, w-1, h-1, 15, 15);
                }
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
                        public Insets getBorderInsets(Component c) { return new Insets(16, 16, 17, 15); }
                        public boolean isBorderOpaque() { return true; }
                        public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
                            Graphics2D g2 = (Graphics2D) g;
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(new Color(79, 70, 229));
                            g2.drawRoundRect(x, y, w-1, h-1, 15, 15);
                        }
                    },
                    new EmptyBorder(20, 20, 20, 20)
                ));
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                    new Border() {
                        public Insets getBorderInsets(Component c) { return new Insets(16, 16, 17, 15); }
                        public boolean isBorderOpaque() { return true; }
                        public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
                            Graphics2D g2 = (Graphics2D) g;
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(new Color(229, 231, 235));
                            g2.drawRoundRect(x, y, w-1, h-1, 15, 15);
                        }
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
        
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JLabel title = new JLabel("Issued Bills");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(17, 24, 39));
        
        JButton createBtn = new JButton("+ New Bill") {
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
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createBtn.setBackground(new Color(79, 70, 229));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFocusPainted(false);
        createBtn.setBorderPainted(false);
        createBtn.setContentAreaFilled(false);
        createBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createBtn.setBorder(new EmptyBorder(10, 20, 10, 20));
        createBtn.addActionListener(e -> showCreateBillDialog());
        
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

    private void refreshBillsPanel() {
        billsPanel.removeAll();
        List<Bill> allBills = bankService.getBillDAO().getEntities();
        List<Bill> myIssuedBills = allBills.stream()
            .filter(b -> b.getIssuer().getUserId().equals(currentUser.getUserId()))
            .sorted((b1, b2) -> b2.getDueDate().compareTo(b1.getDueDate())) // Sort by due date, latest first
            .collect(Collectors.toList());

        if (myIssuedBills.isEmpty()) {
            JLabel empty = new JLabel("No bills issued yet.");
            empty.setFont(new Font("Segoe UI", Font.BOLD, 18));
            empty.setForeground(new Color(107, 114, 128));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            billsPanel.add(Box.createVerticalGlue());
            billsPanel.add(empty);
            billsPanel.add(Box.createVerticalGlue());
        } else {
            for (Bill bill : myIssuedBills) {
                billsPanel.add(createBillItem(bill));
                billsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        billsPanel.revalidate();
        billsPanel.repaint();
    }

    private JPanel createBillItem(Bill bill) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        item.setBorder(BorderFactory.createCompoundBorder(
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

        JPanel left = new JPanel(new GridLayout(3, 1, 0, 5));
        left.setOpaque(false);
        
        JLabel idLabel = new JLabel("Bill #" + bill.getBillId());
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        idLabel.setForeground(new Color(17, 24, 39));
        
        JLabel amountLabel = new JLabel(String.format("€%.2f", bill.getAmount()));
        amountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        amountLabel.setForeground(new Color(79, 70, 229));
        
        JLabel payerLabel = new JLabel("Payer: " + bill.getPayerUserId());
        payerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        payerLabel.setForeground(new Color(107, 114, 128));
        
        left.add(idLabel);
        left.add(amountLabel);
        left.add(payerLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        right.setOpaque(false);
        
        JLabel statusLabel = new JLabel(bill.isPaid() ? "● PAID" : "● PENDING");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusLabel.setForeground(bill.isPaid() ? new Color(34, 197, 94) : new Color(234, 179, 8));
        right.add(statusLabel);

        item.add(left, BorderLayout.CENTER);
        item.add(right, BorderLayout.EAST);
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
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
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

    private void refreshStandingOrdersPanel() {
        ordersPanel.removeAll();
        List<StandingOrder> orders = bankService.getUserStandingOrders();

        if (orders.isEmpty()) {
            JLabel empty = new JLabel("No active standing orders.");
            empty.setFont(new Font("Segoe UI", Font.BOLD, 18));
            empty.setForeground(new Color(107, 114, 128));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            ordersPanel.add(Box.createVerticalGlue());
            ordersPanel.add(empty);
            ordersPanel.add(Box.createVerticalGlue());
        } else {
            for (StandingOrder order : orders) {
                ordersPanel.add(createOrderItem(order));
                ordersPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        ordersPanel.revalidate();
        ordersPanel.repaint();
    }

    private JPanel createOrderItem(StandingOrder order) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        item.setBorder(BorderFactory.createCompoundBorder(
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
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    super.paintComponent(g);
                    g2.dispose();
                }
            };
            cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            cancelBtn.setBackground(Color.WHITE);
            cancelBtn.setForeground(new Color(239, 68, 68));
            cancelBtn.setFocusPainted(false);
            cancelBtn.setBorderPainted(false);
            cancelBtn.setContentAreaFilled(false);
            cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            cancelBtn.setBorder(BorderFactory.createLineBorder(new Color(239, 68, 68)));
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

    private void showStatements(Account account) {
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
        
        javax.swing.table.JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(243, 244, 246));
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        dialog.add(new JScrollPane(table));
        dialog.setVisible(true);
    }
    
    private void showCreateBillDialog() {
        // Get all person users (not businesses or admins)
        List<ebanking.model.users.Person> persons = bankService.getUserDAO().getEntities().stream()
            .filter(u -> u instanceof ebanking.model.users.Person)
            .map(u -> (ebanking.model.users.Person) u)
            .collect(Collectors.toList());
        
        if(persons.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No person users available to issue bill", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        
        JLabel payerLbl = new JLabel("Select Client/Payer:");
        payerLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JComboBox<String> payerCombo = new JComboBox<>();
        persons.forEach(p -> payerCombo.addItem(p.getUserId() + " - " + p.getFirstName() + " " + p.getLastName() + " (@" + p.getUsername() + ")"));
        payerCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel amountLbl = new JLabel("Amount (€):");
        amountLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel dueLbl = new JLabel("Due Date (YYYY-MM-DD):");
        dueLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField dueField = new JTextField(bankService.getSystemDate().plusDays(30).toString());
        dueField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(payerLbl);
        panel.add(payerCombo);
        panel.add(amountLbl);
        panel.add(amountField);
        panel.add(dueLbl);
        panel.add(dueField);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Issue Bill", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(res == JOptionPane.OK_OPTION) {
            try {
                String selected = (String)payerCombo.getSelectedItem();
                String payerId = selected.split(" - ")[0];
                double amount = Double.parseDouble(amountField.getText());
                
                if(amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Bill bill = bankService.createNewBill(amount, payerId, dueField.getText());
                if (bill != null) {
                    bankService.getBillDAO().save();
                    refreshBillsPanel();
                    JOptionPane.showMessageDialog(this, "Bill Issued: #" + bill.getBillId());
                } else { 
                    JOptionPane.showMessageDialog(this, "Failed to issue bill", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } 
            catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showCreateOrderDialog() {
        JPanel contentPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        String[] types = {"Simple Transfer", "Interbank Transfer"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        
        JComboBox<String> fromBox = new JComboBox<>();
        List<Account> userAccounts = bankService.getUserAccounts();
        userAccounts.forEach(a -> fromBox.addItem(a.getAccountNumber()));
        
        // Dynamic target field
        JPanel targetPanel = new JPanel(new BorderLayout());
        JComboBox<String> toCombo = new JComboBox<>();
        JTextField toField = new JTextField();
        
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
        JTextField startField = new JTextField(bankService.getSystemDate().toString());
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
            } else { // Interbank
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
        contentPanel.add(new JLabel("Every (days):")); 
        contentPanel.add(freqField);
        contentPanel.add(new JLabel("Start Date:")); 
        contentPanel.add(startField);
        contentPanel.add(new JLabel("End Date (optional):")); 
        contentPanel.add(endField);
        
        int result = JOptionPane.showConfirmDialog(this, contentPanel, "New Standing Order", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if(result == JOptionPane.OK_OPTION) {
            try {
                String fromAcc = (String)fromBox.getSelectedItem();
                if(fromAcc == null) {
                    JOptionPane.showMessageDialog(this, "Please select source account", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Account from = bankService.getUserAccountById(fromAcc);
                double amount = Double.parseDouble(amountField.getText());
                
                if(amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                int freq = Integer.parseInt(freqField.getText());
                if(freq <= 0) {
                    JOptionPane.showMessageDialog(this, "Frequency must be positive", "Invalid Frequency", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                LocalDate startDate = LocalDate.parse(startField.getText());
                LocalDate endDate = endField.getText().isEmpty() ? null : LocalDate.parse(endField.getText());
                
                String type = (String)typeBox.getSelectedItem();
                String description = descField.getText().isEmpty() ? "Standing Order" : descField.getText();
                
                StandingOrder order = null;
                
                if(type.contains("Simple")) {
                    String selectedTo = (String)toCombo.getSelectedItem();
                    if(selectedTo == null) {
                        JOptionPane.showMessageDialog(this, "Please select destination account", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    String toAcc = selectedTo.split(" ")[0];
                    Account to = bankService.getUserAccountById(toAcc);
                    if(to == null) {
                        JOptionPane.showMessageDialog(this, "Destination account not found", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    order = bankService.createNewStandingOrder(from, to, amount, description, startDate, freq, endDate);
                } else { // Interbank
                    String iban = toField.getText().trim();
                    if(iban.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter IBAN", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    order = bankService.createInterbankStandingOrder(from, iban, amount, description, startDate, freq, endDate);
                }
                
                if(order != null) {
                    bankService.getStandingOrderDAO().save();
                    refreshStandingOrdersPanel();
                    JOptionPane.showMessageDialog(this, "Standing Order Created Successfully");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to create standing order", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid amount or frequency", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
        JTextField descField = new JTextField("Business Deposit");
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(accLbl);
        panel.add(accCombo);
        panel.add(amountLbl);
        panel.add(amountField);
        panel.add(descLbl);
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
    
    private void showWithdraw() {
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
        JTextField descField = new JTextField("Business Withdrawal");
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(accLbl);
        panel.add(accCombo);
        panel.add(amountLbl);
        panel.add(amountField);
        panel.add(descLbl);
        panel.add(descField);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Withdraw Funds", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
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
                    bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Success!");
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient funds", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Invalid input"); }
        }
    }
    
    private void showTransfer() {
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
        
        JLabel amountLbl = new JLabel("Amount:");
        amountLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel descLbl = new JLabel("Description:");
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField descField = new JTextField("Internal Transfer");
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(fromLbl);
        panel.add(fromCombo);
        panel.add(toLbl);
        panel.add(toCombo);
        panel.add(amountLbl);
        panel.add(amountField);
        panel.add(descLbl);
        panel.add(descField);
        
        int res = JOptionPane.showConfirmDialog(this, panel, "Internal Transfer", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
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
                    bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Transfer Successful!");
                } else {
                    JOptionPane.showMessageDialog(this, "Transfer Failed - Insufficient funds", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showInterbank() {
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
                
                if(amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if(bankService.initiateInterBankTransfer(source, ibanField.getText(), amount, descField.getText())) {
                    bankService.getAccountDAO().save();
                    refreshAccountsPanel();
                    JOptionPane.showMessageDialog(this, "Transfer Successful!");
                } else {
                    JOptionPane.showMessageDialog(this, "Transfer Failed - Insufficient funds", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) { 
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}