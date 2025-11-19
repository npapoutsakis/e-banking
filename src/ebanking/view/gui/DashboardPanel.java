package ebanking.view.gui;

import ebanking.controllers.SwingController;
import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.users.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final SwingController controller;
    private final User user;

    private JPanel statisticsPanel;
    private JPanel recentActivityPanel;

    public DashboardPanel(SwingController controller, User user) {
        this.controller = controller;
        this.user = user;
        setLayout(new BorderLayout());
        initializeComponents();
    }

    public void refresh() {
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

    private void initializeComponents() {
        add(createTopBar(), BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new BorderLayout(10, 10));
        mainContent.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statisticsPanel = createStatisticsPanel();
        mainContent.add(statisticsPanel, BorderLayout.NORTH);

        recentActivityPanel = createRecentActivityPanel();
        JSplitPane centerSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                createQuickActionsPanel(),
                recentActivityPanel
        );
        centerSplit.setResizeWeight(0.4);
        mainContent.add(centerSplit, BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel welcomeLabel = new JLabel("Welcome, " + user.getUsername());

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> controller.logout());

        topBar.add(welcomeLabel, BorderLayout.WEST);
        topBar.add(logoutButton, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 0));

        List<Account> accounts = controller.getBankService().getUserAccounts();
        
        double totalBalance = 0;
        for (Account account : accounts) {
            totalBalance += account.getBalance();
        }
        int accountCount = accounts.size();

        int unpaidBills = 0;
        if (user.getUserType() == ebanking.model.enums.UserType.PERSON) {
            List<Bill> bills = controller.getBankService().getUserBills();
            unpaidBills = bills.size();
        }

        int transactionCount = 0;
        for (Account account : accounts) {
            transactionCount += account.getStatements().size();
        }

        panel.add(createStatCard("Total Balance", String.format("€%.2f", totalBalance)));
        panel.add(createStatCard("Accounts", String.valueOf(accountCount)));

        if (user.getUserType() == ebanking.model.enums.UserType.PERSON) {
            panel.add(createStatCard("Unpaid Bills", String.valueOf(unpaidBills)));
        } else {
            panel.add(createStatCard("Business", "Active"));
        }

        panel.add(createStatCard("Transactions", String.valueOf(transactionCount)));

        return panel;
    }

    private JPanel createStatCard(String title, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel valueLabel = new JLabel(value);
        JLabel titleLabel = new JLabel(title);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(valueLabel);
        textPanel.add(titleLabel);

        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Quick Actions");
        panel.add(title);
        panel.add(Box.createVerticalStrut(10));

        JButton accountsBtn = new JButton("Manage Accounts");
        accountsBtn.addActionListener(e -> controller.showAccountPanel());

        JButton transactionsBtn = new JButton("Transactions");
        transactionsBtn.addActionListener(e -> controller.showTransactionPanel());

        JButton billsBtn = new JButton("Bills");
        billsBtn.addActionListener(e -> controller.showBillPanel());

        JButton ordersBtn = new JButton("Standing Orders");
        ordersBtn.addActionListener(e -> controller.showStandingOrderPanel());

        panel.add(accountsBtn);
        panel.add(Box.createVerticalStrut(5));
        panel.add(transactionsBtn);
        panel.add(Box.createVerticalStrut(5));
        panel.add(billsBtn);
        panel.add(Box.createVerticalStrut(5));
        panel.add(ordersBtn);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createRecentActivityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Recent Activity");
        panel.add(title, BorderLayout.NORTH);

        JPanel activityList = new JPanel();
        activityList.setLayout(new BoxLayout(activityList, BoxLayout.Y_AXIS));

        List<Account> accounts = controller.getBankService().getUserAccounts();
        List<ebanking.model.statement.Statement> allStatements = new java.util.ArrayList<>();
        
        for (Account account : accounts) {
            allStatements.addAll(account.getStatements());
        }
        
        allStatements.sort(new java.util.Comparator<ebanking.model.statement.Statement>() {
            public int compare(ebanking.model.statement.Statement s1, ebanking.model.statement.Statement s2) {
                int dateCompare = s2.getDate().compareTo(s1.getDate());
                if (dateCompare != 0) {
                    return dateCompare;
                }
                return s2.getTime().compareTo(s1.getTime());
            }
        });
        
        int limit = Math.min(10, allStatements.size());
        for (int i = 0; i < limit; i++) {
            activityList.add(createActivityItem(allStatements.get(i)));
        }

        if (allStatements.isEmpty()) {
            activityList.add(new JLabel("No recent activity"));
        }

        JScrollPane scrollPane = new JScrollPane(activityList);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActivityItem(ebanking.model.statement.Statement statement) {
        JPanel item = new JPanel(new BorderLayout(5, 0));
        item.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel descLabel = new JLabel(statement.getDescription());
        JLabel dateLabel = new JLabel(statement.getDateTime());
        JLabel amountLabel = new JLabel(String.format("€%.2f", statement.getAmount()));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(descLabel);
        textPanel.add(dateLabel);

        item.add(textPanel, BorderLayout.CENTER);
        item.add(amountLabel, BorderLayout.EAST);

        return item;
    }
}
