package ebanking.view.gui;

import ebanking.controllers.SwingController;
import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.users.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Modern Dashboard Panel with statistics cards and quick actions
 */
public class DashboardPanel extends JPanel {

    private final SwingController controller;
    private final User user;

    // Color scheme
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color INFO_COLOR = new Color(52, 152, 219);
    private static final Color DARK_COLOR = new Color(44, 62, 80);
    private static final Color LIGHT_BG = new Color(245, 247, 250);

    // Components that need refreshing
    private JPanel statisticsPanel;
    private JPanel recentActivityPanel;

    public DashboardPanel(SwingController controller, User user) {
        this.controller = controller;
        this.user = user;

        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);

        initializeComponents();
    }

    /**
     * Refresh the dashboard data
     */
    public void refresh() {
        // Refresh statistics
        if (statisticsPanel != null) {
            Container parent = statisticsPanel.getParent();
            if (parent != null) {
                parent.remove(statisticsPanel);
                statisticsPanel = createStatisticsPanel();
                parent.add(statisticsPanel, BorderLayout.NORTH);
                parent.revalidate();
                parent.repaint();
            }
        }

        // Refresh recent activity
        if (recentActivityPanel != null) {
            Container parent = recentActivityPanel.getParent();
            if (parent != null) {
                int dividerLocation = -1;
                if (parent instanceof JSplitPane) {
                    dividerLocation = ((JSplitPane) parent).getDividerLocation();
                }
                
                parent.remove(recentActivityPanel);
                recentActivityPanel = createRecentActivityPanel();
                
                if (parent instanceof JSplitPane) {
                    ((JSplitPane) parent).setRightComponent(recentActivityPanel);
                    if (dividerLocation > 0) {
                        ((JSplitPane) parent).setDividerLocation(dividerLocation);
                    }
                }
                
                parent.revalidate();
                parent.repaint();
            }
        }
    }

    /**
     * Initialize all dashboard components
     */
    private void initializeComponents() {
        // Top bar with welcome message and logout
        add(createTopBar(), BorderLayout.NORTH);

        // Main content area
        JPanel mainContent = new JPanel(new BorderLayout(20, 20));
        mainContent.setBackground(LIGHT_BG);
        mainContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Statistics cards
        statisticsPanel = createStatisticsPanel();
        mainContent.add(statisticsPanel, BorderLayout.NORTH);

        // Quick actions and recent activity
        recentActivityPanel = createRecentActivityPanel();
        JSplitPane centerSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                createQuickActionsPanel(),
                recentActivityPanel
        );
        centerSplit.setResizeWeight(0.4);
        centerSplit.setBorder(null);
        centerSplit.setDividerSize(10);
        mainContent.add(centerSplit, BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }
    
    /**
     * Create footer with system date
     */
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

    /**
     * Create top bar with welcome and logout
     */
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LIGHT_BG),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        // Welcome message
        JLabel welcomeLabel = new JLabel("Welcome, " + getUserDisplayName());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLabel.setForeground(DARK_COLOR);

        // Logout button
        JButton logoutButton = createButton("Logout", DANGER_COLOR);
        logoutButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.logout();
            }
        });

        topBar.add(welcomeLabel, BorderLayout.WEST);
        topBar.add(logoutButton, BorderLayout.EAST);

        return topBar;
    }

    /**
     * Create statistics panel with cards
     */
    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 0));
        panel.setBackground(LIGHT_BG);

        // Get statistics
        List<Account> accounts = controller.getBankService().getUserAccounts();
        
        // Calculate total balance
        double totalBalance = 0;
        for (Account account : accounts) {
            totalBalance = totalBalance + account.getBalance();
        }
        int accountCount = accounts.size();

        // Count unpaid bills (for Person users)
        int unpaidBills = 0;
        if (user.getUserType() == ebanking.model.enums.UserType.PERSON) {
            List<Bill> bills = controller.getBankService().getUserBills();
            unpaidBills = bills.size();
        }

        // Count statements
        int transactionCount = 0;
        for (Account account : accounts) {
            transactionCount = transactionCount + account.getStatements().size();
        }

        // Create stat cards
        panel.add(createStatCard("Total Balance", String.format("€%.2f", totalBalance), SUCCESS_COLOR, "$"));
        panel.add(createStatCard("Accounts", String.valueOf(accountCount), INFO_COLOR, "#"));

        if (user.getUserType() == ebanking.model.enums.UserType.PERSON) {
            panel.add(createStatCard("Unpaid Bills", String.valueOf(unpaidBills), WARNING_COLOR, "!"));
        } else {
            panel.add(createStatCard("Business", "Active", PRIMARY_COLOR, "B"));
        }

        panel.add(createStatCard("Transactions", String.valueOf(transactionCount), PRIMARY_COLOR, "T"));

        return panel;
    }

    /**
     * Create a statistics card
     */
    private JPanel createStatCard(String title, String value, Color color, String icon) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };

        card.setOpaque(false);
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setPreferredSize(new Dimension(0, 120));

        // Value
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));

        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(100, 100, 100));

        // Layout
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(valueLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(titleLabel);

        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Create quick actions panel
     */
    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LIGHT_BG, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Title
        JLabel title = new JLabel("Quick Actions");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(DARK_COLOR);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(20));

        // Action buttons - using default system button style
        JButton accountsBtn = createActionButton("Manage Accounts", null);
        accountsBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.showAccountPanel();
            }
        });

        JButton transactionsBtn = createActionButton("Transactions", null);
        transactionsBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.showTransactionPanel();
            }
        });

        JButton billsBtn = createActionButton("Bills", null);
        billsBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.showBillPanel();
            }
        });

        JButton ordersBtn = createActionButton("Standing Orders", null);
        ordersBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.showStandingOrderPanel();
            }
        });

        panel.add(accountsBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(transactionsBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(billsBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(ordersBtn);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    /**
     * Create recent activity panel with transaction history
     */
    private JPanel createRecentActivityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LIGHT_BG, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Title
        JLabel title = new JLabel("Recent Activity");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(DARK_COLOR);
        panel.add(title, BorderLayout.NORTH);

        // Activity list
        JPanel activityList = new JPanel();
        activityList.setLayout(new BoxLayout(activityList, BoxLayout.Y_AXIS));
        activityList.setBackground(Color.WHITE);
        activityList.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        // Get recent transactions from all accounts and sort by date+time
        List<Account> accounts = controller.getBankService().getUserAccounts();
        List<ebanking.model.statement.Statement> allStatements = new java.util.ArrayList<>();
        
        // Collect all statements from all accounts
        for (Account account : accounts) {
            allStatements.addAll(account.getStatements());
        }
        
        // Sort by date and time (most recent first)
        allStatements.sort(new java.util.Comparator<ebanking.model.statement.Statement>() {
            public int compare(ebanking.model.statement.Statement s1, ebanking.model.statement.Statement s2) {
                int dateCompare = s2.getDate().compareTo(s1.getDate());
                if (dateCompare != 0) {
                    return dateCompare;
                }
                return s2.getTime().compareTo(s1.getTime());
            }
        });
        
        // Display up to 10 most recent
        int limit = Math.min(10, allStatements.size());
        for (int i = 0; i < limit; i++) {
            activityList.add(createActivityItem(allStatements.get(i)));
            activityList.add(Box.createVerticalStrut(8));
        }

        if (allStatements.isEmpty()) {
            JLabel noActivity = new JLabel("No recent activity");
            noActivity.setForeground(new Color(150, 150, 150));
            activityList.add(noActivity);
        }

        JScrollPane scrollPane = new JScrollPane(activityList);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Create an activity item
     */
    private JPanel createActivityItem(ebanking.model.statement.Statement statement) {
        JPanel item = new JPanel(new BorderLayout(10, 0));
        item.setBackground(LIGHT_BG);
        item.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        // Icon based on transaction type - analyze description
        String description = statement.getDescription().toLowerCase();
        String icon;
        Color iconColor;
        
        if (description.contains("deposit")) {
            icon = "+";
            iconColor = SUCCESS_COLOR;
        } else if (description.contains("withdrawal")) {
            icon = "-";
            iconColor = DANGER_COLOR;
        } else if (description.contains("transfer")) {
            icon = "↔";
            iconColor = PRIMARY_COLOR;
        } else if (description.contains("payment") || description.contains("bill")) {
            icon = "€";
            iconColor = WARNING_COLOR;
        } else if (description.contains("τόκ")) { // Interest in Greek
            icon = "%";
            iconColor = INFO_COLOR;
        } else {
            // Default: incoming (positive) or outgoing (negative)
            icon = statement.getAmount() >= 0 ? "+" : "-";
            iconColor = statement.getAmount() >= 0 ? SUCCESS_COLOR : DANGER_COLOR;
        }
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        iconLabel.setForeground(iconColor);

        // Description and date
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel descLabel = new JLabel(statement.getDescription());
        descLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        descLabel.setForeground(DARK_COLOR);

        JLabel dateLabel = new JLabel(statement.getDateTime());
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dateLabel.setForeground(new Color(120, 120, 120));

        textPanel.add(descLabel);
        textPanel.add(dateLabel);

        // Amount
        JLabel amountLabel = new JLabel(String.format("€%.2f", Math.abs(statement.getAmount())));
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        amountLabel.setForeground(statement.getAmount() >= 0 ? SUCCESS_COLOR : DANGER_COLOR);

        item.add(iconLabel, BorderLayout.WEST);
        item.add(textPanel, BorderLayout.CENTER);
        item.add(amountLabel, BorderLayout.EAST);

        return item;
    }

    /**
     * Create styled button
     */
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(100, 35));

        return button;
    }

    /**
     * Create action button
     */
    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setPreferredSize(new Dimension(0, 50));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    /**
     * Get user display name
     */
    private String getUserDisplayName() {
        // You may need to add getName() methods to User classes
        return user.getUsername();
    }
}