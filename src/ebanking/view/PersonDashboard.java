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
import java.awt.geom.Path2D;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Redesigned Dashboard for Person users
 * Fixed: Uses Java 2D Vector Icons instead of Emojis for cross-platform compatibility.
 */
public class PersonDashboard extends JPanel {

    // Modern Color Palette
    private static final Color BG_COLOR = new Color(243, 244, 246);
    private static final Color SIDEBAR_BG = Color.WHITE;
    private static final Color CONTENT_BG = new Color(243, 244, 246);
    
    private static final Color PRIMARY_COLOR = new Color(79, 70, 229); // Indigo
    private static final Color ACCENT_COLOR = new Color(99, 102, 241);
    
    private static final Color TEXT_DARK = new Color(17, 24, 39);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color DANGER_COLOR = new Color(239, 68, 68);

    // Fonts
    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 14);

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
        setBackground(BG_COLOR);

        // --- Sidebar ---
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // --- Main Content Area ---
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(CONTENT_BG);
        
        // Top Header
        mainArea.add(createHeader(), BorderLayout.NORTH);

        // Content Cards
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(CONTENT_BG);
        contentPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Add Views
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
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR));

        // Brand
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 25));
        brandPanel.setBackground(SIDEBAR_BG);
        
        JLabel brandIcon = new JLabel(new VectorIcon(VectorIcon.Symbol.BANK, 24, PRIMARY_COLOR));
        JLabel brandLabel = new JLabel("Bank Of TUC");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brandLabel.setForeground(PRIMARY_COLOR);
        
        brandPanel.add(brandIcon);
        brandPanel.add(brandLabel);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Navigation
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(SIDEBAR_BG);
        navPanel.setBorder(new EmptyBorder(20, 15, 20, 15));

        addNavButton(navPanel, "Dashboard", "accounts", VectorIcon.Symbol.DASHBOARD);
        addNavButton(navPanel, "Transactions", "transactions", VectorIcon.Symbol.LIGHTNING);
        addNavButton(navPanel, "Pay Bills", "bills", VectorIcon.Symbol.DOC);
        addNavButton(navPanel, "Standing Orders", "orders", VectorIcon.Symbol.REFRESH);

        sidebar.add(navPanel, BorderLayout.CENTER);

        // User Profile / Bottom
        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setBackground(new Color(249, 250, 251));
        userPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));
        userPanel.setPreferredSize(new Dimension(0, 80));
        
        JPanel userInfo = new JPanel(new GridLayout(2, 1, 0, 0));
        userInfo.setBackground(userPanel.getBackground());
        userInfo.setBorder(new EmptyBorder(0, 20, 0, 0));
        
        String fullName = currentUser != null ? currentUser.getFirstName() + " " + currentUser.getLastName() : "User";
        JLabel nameLabel = new JLabel(fullName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(TEXT_DARK);
        
        JLabel idLabel = new JLabel("Personal Account");
        idLabel.setFont(FONT_SMALL);
        idLabel.setForeground(TEXT_MUTED);
        
        userInfo.add(nameLabel);
        userInfo.add(idLabel);

        userPanel.add(userInfo, BorderLayout.CENTER);
        
        sidebar.add(userPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addNavButton(JPanel panel, String text, String viewName, VectorIcon.Symbol symbol) {
        JButton btn = new JButton(text);
        btn.setIcon(new VectorIcon(symbol, 16, viewName.equals("accounts") ? PRIMARY_COLOR : TEXT_MUTED));
        btn.setIconTextGap(15);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(viewName.equals("accounts") ? PRIMARY_COLOR : TEXT_MUTED);
        btn.setBackground(viewName.equals("accounts") ? new Color(238, 242, 255) : SIDEBAR_BG);
        btn.setBorder(new EmptyBorder(12, 20, 12, 20));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(240, 50));
        
        // Store symbol for state updates
        btn.putClientProperty("symbol", symbol);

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
            VectorIcon.Symbol sym = (VectorIcon.Symbol) btn.getClientProperty("symbol");
            if (view.equals(activeView)) {
                btn.setForeground(PRIMARY_COLOR);
                btn.setBackground(new Color(238, 242, 255));
                btn.setIcon(new VectorIcon(sym, 16, PRIMARY_COLOR));
            } else {
                btn.setForeground(TEXT_MUTED);
                btn.setBackground(SIDEBAR_BG);
                btn.setIcon(new VectorIcon(sym, 16, TEXT_MUTED));
            }
        });
        this.currentView = activeView;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CONTENT_BG);
        header.setBorder(new EmptyBorder(25, 30, 0, 30));

        JLabel title = new JLabel("Overview");
        title.setFont(FONT_HEADER);
        title.setForeground(TEXT_DARK);
        
        JLabel dateLabel = new JLabel(LocalDate.now().toString());
        dateLabel.setFont(FONT_BODY);
        dateLabel.setForeground(TEXT_MUTED);

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(CONTENT_BG);
        textPanel.add(title);
        textPanel.add(dateLabel);

        header.add(textPanel, BorderLayout.WEST);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        
        ModernButton createAccBtn = new ModernButton("+ New Account", PRIMARY_COLOR);
        createAccBtn.addActionListener(e -> showCreateAccountDialog());
        
        ModernButton logoutBtn = new ModernButton("Logout", DANGER_COLOR);
        logoutBtn.addActionListener(e -> controller.handleLogout());
        
        buttonPanel.add(createAccBtn);
        buttonPanel.add(logoutBtn);
        
        header.add(buttonPanel, BorderLayout.EAST);

        return header;
    }

    // ================= VIEWS =================

    private JPanel createAccountsView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        accountsGrid = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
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
            JPanel emptyState = new JPanel();
            emptyState.setOpaque(false);
            emptyState.setLayout(new BoxLayout(emptyState, BoxLayout.Y_AXIS));
            JLabel lbl = new JLabel("No accounts found.");
            lbl.setFont(FONT_TITLE);
            lbl.setForeground(TEXT_MUTED);
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            emptyState.add(Box.createVerticalGlue());
            emptyState.add(lbl);
            emptyState.add(Box.createVerticalGlue());
            accountsGrid.add(emptyState);
        } else {
            for (Account acc : accounts) {
                accountsGrid.add(createAccountCard(acc));
            }
        }
        accountsGrid.revalidate();
        accountsGrid.repaint();
    }

    private JPanel createAccountCard(Account account) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PRIMARY_COLOR);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(240, 160));
        card.setMaximumSize(new Dimension(240, 160));
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel typeLbl = new JLabel(account.getAccountNumber().startsWith("PA") ? "CHECKING" : "SAVINGS");
        typeLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        typeLbl.setForeground(Color.WHITE);
        
        // Add close button if balance is zero
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setOpaque(false);
        
        if (account.getBalance() == 0.0) {
            JButton closeBtn = new JButton("×");
            closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 24));
            closeBtn.setForeground(DANGER_COLOR);
            closeBtn.setContentAreaFilled(false);
            closeBtn.setBorderPainted(false);
            closeBtn.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            closeBtn.setFocusPainted(false);
            closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            closeBtn.setToolTipText("Close Account");
            
            closeBtn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    closeBtn.setForeground(Color.WHITE);
                    closeBtn.setContentAreaFilled(true);
                    closeBtn.setBackground(DANGER_COLOR);
                    closeBtn.setOpaque(true);
                }
                public void mouseExited(MouseEvent e) {
                    closeBtn.setForeground(DANGER_COLOR);
                    closeBtn.setContentAreaFilled(false);
                    closeBtn.setOpaque(false);
                }
            });
            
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
        } else {
            JLabel iconLbl = new JLabel(new VectorIcon(VectorIcon.Symbol.CARD, 30, Color.WHITE));
            rightPanel.add(iconLbl);
        }
        
        top.add(typeLbl, BorderLayout.WEST);
        top.add(rightPanel, BorderLayout.EAST);

        JLabel balanceLbl = new JLabel(String.format("€ %.2f", account.getBalance()));
        balanceLbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        balanceLbl.setForeground(Color.WHITE);
        balanceLbl.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel numLbl = new JLabel(formatAccountNumber(account.getAccountNumber()));
        numLbl.setFont(FONT_MONO);
        numLbl.setForeground(Color.WHITE);

        card.add(top, BorderLayout.NORTH);
        card.add(balanceLbl, BorderLayout.CENTER);
        card.add(numLbl, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    showStatementsDialog(account);
                }
            }
        });

        return card;
    }

    private String formatAccountNumber(String raw) {
        if (raw.length() > 4) {
            return "**** **** **** " + raw.substring(raw.length() - 4);
        }
        return raw;
    }

    private JPanel createTransactionsView() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel title = new JLabel("What would you like to do?");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(1000, 400));
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        grid.add(createActionCard("Deposit Funds", "Add money to your accounts", VectorIcon.Symbol.DEPOSIT, e -> showQuickDeposit()));
        grid.add(createActionCard("Withdraw Funds", "Cash out from your accounts", VectorIcon.Symbol.WITHDRAW, e -> showQuickWithdraw()));
        grid.add(createActionCard("Internal Transfer", "Move money between accounts", VectorIcon.Symbol.TRANSFER, e -> showQuickTransfer()));
        grid.add(createActionCard("Interbank Transfer", "Send money to other banks", VectorIcon.Symbol.BANK, e -> showQuickInterbank()));

        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(grid);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createActionCard(String title, String subtitle, VectorIcon.Symbol symbol, java.awt.event.ActionListener action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(15, BORDER_COLOR),
            new EmptyBorder(20, 20, 20, 20)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel iconLbl = new JLabel(new VectorIcon(symbol, 32, PRIMARY_COLOR));
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        JLabel tLbl = new JLabel(title);
        tLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tLbl.setForeground(TEXT_DARK);
        
        JLabel sLbl = new JLabel(subtitle);
        sLbl.setFont(FONT_SMALL);
        sLbl.setForeground(TEXT_MUTED);
        
        textPanel.add(tLbl);
        textPanel.add(sLbl);

        card.add(iconLbl, BorderLayout.WEST);
        card.add(Box.createRigidArea(new Dimension(15, 0)), BorderLayout.CENTER);
        card.add(textPanel, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(249, 250, 251));
                card.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(15, PRIMARY_COLOR),
                    new EmptyBorder(20, 20, 20, 20)
                ));
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(15, BORDER_COLOR),
                    new EmptyBorder(20, 20, 20, 20)
                ));
            }
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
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
            empty.setFont(FONT_TITLE);
            empty.setForeground(TEXT_MUTED);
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
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        item.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(10, BORDER_COLOR),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setOpaque(false);
        JLabel issuer = new JLabel(bill.getIssuer().getBusinessName());
        issuer.setFont(new Font("Segoe UI", Font.BOLD, 16));
        issuer.setForeground(TEXT_DARK);
        
        JLabel date = new JLabel("Due: " + bill.getDueDate());
        date.setFont(FONT_SMALL);
        date.setForeground(DANGER_COLOR);
        
        left.add(issuer);
        left.add(date);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        JLabel amount = new JLabel(String.format("$%.2f", bill.getAmount()));
        amount.setFont(new Font("Segoe UI", Font.BOLD, 18));
        amount.setForeground(TEXT_DARK);
        
        ModernButton payBtn = new ModernButton("Pay Now", PRIMARY_COLOR);
        payBtn.setPreferredSize(new Dimension(100, 35));
        payBtn.addActionListener(e -> showPayBillDialog(bill));

        right.add(amount);
        right.add(Box.createHorizontalStrut(15));
        right.add(payBtn);

        item.add(left, BorderLayout.WEST);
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
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_DARK);
        ModernButton createBtn = new ModernButton("+ New Order", ACCENT_COLOR);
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
            empty.setFont(FONT_TITLE);
            empty.setForeground(TEXT_MUTED);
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
            new RoundedBorder(10, BORDER_COLOR),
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
        type.setForeground(TEXT_DARK);
        
        JLabel desc = new JLabel(order.getDescription());
        desc.setFont(FONT_SMALL);
        desc.setForeground(TEXT_MUTED);
        
        JLabel detail = new JLabel(String.format("€%.2f every %d days", order.getAmount(), order.getFrequencyInDays()));
        detail.setFont(FONT_BODY);
        detail.setForeground(TEXT_MUTED);
        
        JLabel next = new JLabel("Next: " + order.getNextExecutionDate());
        next.setFont(FONT_SMALL);
        next.setForeground(PRIMARY_COLOR);

        left.add(type);
        left.add(desc);
        left.add(detail);
        left.add(next);

        item.add(left, BorderLayout.CENTER);

        if (order.isActive()) {
            ModernButton cancelBtn = new ModernButton("Cancel", Color.WHITE);
            cancelBtn.setForeground(DANGER_COLOR);
            cancelBtn.setBorder(BorderFactory.createLineBorder(DANGER_COLOR));
            cancelBtn.addActionListener(e -> cancelOrder(order));
            item.add(cancelBtn, BorderLayout.EAST);
        } else {
            JLabel status = new JLabel("Inactive");
            status.setForeground(TEXT_MUTED);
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
        lbl.setFont(FONT_BODY);
        JTextField field = new JTextField();
        field.setFont(FONT_BODY);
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
        table.setFont(FONT_BODY);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        
        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_COLOR);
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
        toHintLabel.setForeground(TEXT_MUTED);
        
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

    // ================= CUSTOM COMPONENTS =================

    /** Modern rounded button */
    private class ModernButton extends JButton {
        public ModernButton(String text, Color bg) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setBackground(bg);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 20, 10, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            super.paintComponent(g);
            g2.dispose();
        }
    }

    /** Rounded border implementation */
    private static class RoundedBorder implements Border {
        private int radius;
        private Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(this.radius + 1, this.radius + 1, this.radius + 2, this.radius);
        }

        public boolean isBorderOpaque() { return true; }

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        }
    }

    /** * Custom Vector Icon implementation replacing Emoji dependency
     * Draws shapes using Java 2D Graphics
     */
    private static class VectorIcon implements Icon {
        enum Symbol {
            DASHBOARD, LIGHTNING, DOC, REFRESH, BANK, CARD, DEPOSIT, WITHDRAW, TRANSFER
        }

        private Symbol symbol;
        private int size;
        private Color color;

        public VectorIcon(Symbol symbol, int size, Color color) {
            this.symbol = symbol;
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(Math.max(1.5f, size / 10f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(color);
            
            // Center scaling
            double s = size / 24.0; 
            g2.translate(x, y);
            g2.scale(s, s);

            switch (symbol) {
                case DASHBOARD: // Grid layout
                    g2.drawRect(3, 3, 8, 8);
                    g2.drawRect(13, 3, 8, 8);
                    g2.drawRect(3, 13, 8, 8);
                    g2.drawRect(13, 13, 8, 8);
                    break;
                case LIGHTNING: // Bolt
                    Path2D.Double bolt = new Path2D.Double();
                    bolt.moveTo(13, 2); bolt.lineTo(9, 11); bolt.lineTo(13, 11);
                    bolt.lineTo(11, 22); bolt.lineTo(15, 13); bolt.lineTo(11, 13);
                    bolt.closePath();
                    g2.draw(bolt);
                    break;
                case DOC: // Document with lines
                    g2.drawRect(5, 3, 14, 18);
                    g2.drawLine(8, 8, 16, 8);
                    g2.drawLine(8, 12, 16, 12);
                    g2.drawLine(8, 16, 12, 16);
                    break;
                case REFRESH: // Circular arrows
                    g2.drawArc(4, 4, 16, 16, 45, 270);
                    g2.drawLine(16, 4, 20, 8);
                    g2.drawLine(20, 8, 16, 12);
                    break;
                case BANK: // Building
                    g2.drawLine(4, 10, 12, 4); g2.drawLine(12, 4, 20, 10); // Roof
                    g2.drawRect(5, 10, 14, 10); // Base
                    g2.drawLine(9, 10, 9, 20); // Pillar 1
                    g2.drawLine(15, 10, 15, 20); // Pillar 2
                    break;
                case CARD: // Credit card
                    g2.drawRoundRect(2, 6, 20, 14, 3, 3);
                    g2.drawLine(2, 10, 22, 10); // Strip
                    g2.drawRoundRect(4, 15, 4, 2, 1, 1); // Chip
                    break;
                case DEPOSIT: // Arrow down into tray
                    g2.drawLine(12, 4, 12, 14);
                    g2.drawLine(8, 10, 12, 14); g2.drawLine(16, 10, 12, 14); // Arrow head
                    g2.drawLine(6, 18, 18, 18); // Tray
                    break;
                case WITHDRAW: // Arrow up from tray
                    g2.drawLine(12, 14, 12, 4);
                    g2.drawLine(8, 8, 12, 4); g2.drawLine(16, 8, 12, 4); // Arrow head
                    g2.drawLine(6, 18, 18, 18); // Tray
                    break;
                case TRANSFER: // Left/Right Arrows
                    g2.drawLine(4, 8, 14, 8); g2.drawLine(11, 5, 14, 8); g2.drawLine(11, 11, 14, 8);
                    g2.drawLine(10, 16, 20, 16); g2.drawLine(13, 13, 10, 16); g2.drawLine(13, 19, 10, 16);
                    break;
            }
            g2.dispose();
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }
}