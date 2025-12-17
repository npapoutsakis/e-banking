package ebanking.view;

import ebanking.controllers.Controller;
import ebanking.model.services.BankService;
import ebanking.model.users.User;
import ebanking.model.enums.UserType;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class AdminDashboard extends JPanel {

    private Controller controller;
    private BankService bankService;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Map<String, JButton> tabs = new HashMap<>();
    
    private JPanel overviewPanel;
    private JPanel usersPanel;
    private JPanel simPanel;

    public AdminDashboard(Controller controller) {
        this.controller = controller;
        this.bankService = controller.getBankService();
        
        this.setLayout(new BorderLayout());
        this.add(createSidebar(), BorderLayout.WEST);
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.add(createHeader(), BorderLayout.NORTH);
        
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        
        createOverviewPanel();
        createUsersPanel();
        createSimulationPanel();
        
        contentPanel.add(overviewPanel, "overview");
        contentPanel.add(usersPanel, "users");
        contentPanel.add(simPanel, "simulation");
        
        mainArea.add(contentPanel, BorderLayout.CENTER);
        this.add(mainArea, BorderLayout.CENTER);
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BorderLayout());
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(229, 231, 235)));

        JPanel title = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 25));
        title.setBackground(Color.WHITE);
        JLabel brandLabel = new JLabel("Admin Portal");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brandLabel.setForeground(new Color(79, 70, 229));
        title.add(brandLabel);
        sidebar.add(title, BorderLayout.NORTH);

        JPanel tabsPanel = new JPanel();
        tabsPanel.setLayout(new BoxLayout(tabsPanel, BoxLayout.Y_AXIS));
        tabsPanel.setBackground(Color.WHITE);
        tabsPanel.setBorder(new EmptyBorder(20, 15, 20, 15));
        addTabButton(tabsPanel, "System Overview", "overview");
        addTabButton(tabsPanel, "User Management", "users");
        addTabButton(tabsPanel, "System Simulation", "simulation");
        sidebar.add(tabsPanel, BorderLayout.CENTER);

        JPanel logoutBox = new JPanel(new BorderLayout());
        logoutBox.setBackground(new Color(249, 250, 251));
        logoutBox.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)));
        logoutBox.setPreferredSize(new Dimension(0, 50));
        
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
        btn.setForeground(viewName.equals("overview") ? new Color(79, 70, 229) : new Color(107, 114, 128));
        btn.setBackground(viewName.equals("overview") ? new Color(238, 242, 255) : Color.WHITE);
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
            if (viewName.equals("overview")) refreshOverview();
            if (viewName.equals("users")) refreshUsersPanel();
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
        JLabel title = new JLabel("Admin Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        JLabel date = new JLabel(bankService.getSystemDate().toString());
        date.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        date.setForeground(new Color(107, 114, 128));
        textPanel.add(title);
        textPanel.add(date);
        header.add(textPanel, BorderLayout.WEST);

        return header;
    }
    
    // ================= OVERVIEW PANEL =================
    
    private void createOverviewPanel() {
        overviewPanel = new JPanel(new BorderLayout());
        refreshOverview();
    }
    
    private void refreshOverview() {
        overviewPanel.removeAll();
        
        JPanel mainContainer = new JPanel();
        mainContainer.setLayout(new BoxLayout(mainContainer, BoxLayout.Y_AXIS));
        
        // Stats container
        JPanel gridContainer = new JPanel(new GridLayout(2, 2, 20, 20));
        
        int users = bankService.getUserDAO().getEntities().size();
        int accounts = bankService.getAccountDAO().getEntities().size();
        int bills = bankService.getBillDAO().getEntities().size();
        int orders = bankService.getStandingOrderDAO().getEntities().size();
        
        gridContainer.add(createStatCard("Total Users", String.valueOf(users)));
        gridContainer.add(createStatCard("Total Accounts", String.valueOf(accounts)));
        gridContainer.add(createStatCard("Active Bills", String.valueOf(bills)));
        gridContainer.add(createStatCard("Standing Orders", String.valueOf(orders)));
        
        mainContainer.add(gridContainer);
        mainContainer.add(Box.createVerticalStrut(30));
        mainContainer.add(createDangerZonePanel());
        
        JScrollPane scrollPane = new JScrollPane(mainContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        overviewPanel.add(scrollPane, BorderLayout.CENTER);
        overviewPanel.revalidate();
        overviewPanel.repaint();
    }
    
    private JPanel createStatCard(String label, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(79, 70, 229));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235)),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(Color.WHITE);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }
    
    private JPanel createDangerZonePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(239, 68, 68)),
            new EmptyBorder(20, 20, 20, 20)
        ));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        
        JLabel titleLabel = new JLabel("⚠️ Danger Zone");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(new Color(239, 68, 68));
        
        JLabel descLabel = new JLabel("Irreversible actions that will permanently delete data");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(new Color(107, 114, 128));
        
        JButton resetBtn = new JButton("Reset All Data");
        resetBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setBackground(new Color(239, 68, 68));
        resetBtn.setBorder(new EmptyBorder(10, 20, 10, 20));
        resetBtn.setFocusPainted(false);
        resetBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetBtn.addActionListener(e -> handleResetData());
        
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(descLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(resetBtn);
        
        return panel;
    }
    
    private void handleResetData() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "This will permanently delete:\n\n" +
            "• All non-admin users\n" +
            "• All accounts\n" +
            "• All bills\n" +
            "• All standing orders\n" +
            "• Reset system date to today\n\n" +
            "This action CANNOT be undone!\n\n" +
            "Are you absolutely sure?",
            "Confirm Data Reset",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            bankService.clearAllData();
            JOptionPane.showMessageDialog(this, "All data has been reset successfully.\n", "Reset Complete", JOptionPane.INFORMATION_MESSAGE);
            refreshOverview();
            refreshUsersPanel();
        }
    }
    
    // ================= USERS PANEL =================
    
    private void createUsersPanel() {
        usersPanel = new JPanel(new BorderLayout());
        refreshUsersPanel();
    }
    
    private void refreshUsersPanel() {
        usersPanel.removeAll();
        
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        JLabel title = new JLabel("User Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.add(title, BorderLayout.WEST);
        
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        
        for (User user : bankService.getUserDAO().getEntities()) {
            if (user.getUserType() != UserType.ADMIN) {
                listPanel.add(createUserCard(user));
                listPanel.add(Box.createVerticalStrut(10));
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        usersPanel.add(header, BorderLayout.NORTH);
        usersPanel.add(scrollPane, BorderLayout.CENTER);
        usersPanel.revalidate();
        usersPanel.repaint();
    }
    
    private JPanel createUserCard(User user) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235)),
            new EmptyBorder(15, 15, 15, 15)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        String name = user.getUserType() == UserType.PERSON ? 
            ((ebanking.model.users.Person) user).getFirstName() + " " + ((ebanking.model.users.Person) user).getLastName() :
            ((ebanking.model.users.Business) user).getBusinessName();
        
        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel typeLabel = new JLabel(user.getUserType().toString());
        typeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        typeLabel.setForeground(new Color(107, 114, 128));
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(Color.WHITE);
        textPanel.add(nameLabel);
        textPanel.add(typeLabel);
        
        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setBackground(new Color(239, 68, 68));
        deleteBtn.setBorder(new EmptyBorder(8, 15, 8, 15));
        deleteBtn.setFocusPainted(false);
        deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete " + name + "?", 
                "Confirm Delete", 
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (bankService.deleteUser(user.getUserId())) {
                    JOptionPane.showMessageDialog(this, "User deleted successfully");
                    refreshUsersPanel();
                    refreshOverview();
                } else {
                    JOptionPane.showMessageDialog(this, "Cannot delete user. Check console for details.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        card.add(textPanel, BorderLayout.WEST);
        card.add(deleteBtn, BorderLayout.EAST);
        return card;
    }
    
    // ================= SIMULATION PANEL =================
    
    private void createSimulationPanel() {
        simPanel = new JPanel(new BorderLayout());
        
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        JLabel title = new JLabel("System Simulation");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.add(title, BorderLayout.WEST);
        
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235)),
            new EmptyBorder(20, 20, 20, 20)
        ));
        card.setMaximumSize(new Dimension(600, 300));
        
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datePanel.setBackground(Color.WHITE);
        JLabel dateLabel = new JLabel("Current System Date: ");
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JLabel dateValue = new JLabel(bankService.getSystemDate().toString());
        dateValue.setFont(new Font("Segoe UI", Font.BOLD, 20));
        dateValue.setForeground(new Color(79, 70, 229));
        datePanel.add(dateLabel);
        datePanel.add(dateValue);
        
        JLabel daysLabel = new JLabel("Days to Simulate:");
        daysLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        daysLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextField daysField = new JTextField("30");
        daysField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        daysField.setMaximumSize(new Dimension(200, 40));
        daysField.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JButton runBtn = new JButton("Run Simulation");
        runBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        runBtn.setForeground(Color.WHITE);
        runBtn.setBackground(new Color(79, 70, 229));
        runBtn.setBorder(new EmptyBorder(12, 24, 12, 24));
        runBtn.setFocusPainted(false);
        runBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        runBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        runBtn.addActionListener(e -> {
            try {
                int days = Integer.parseInt(daysField.getText());
                bankService.runSimulation(bankService.getSystemDate(), days);
                dateValue.setText(bankService.getSystemDate().toString());
                JOptionPane.showMessageDialog(this, "Simulation completed! " + days + " days passed.");
                refreshOverview();
            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });
        
        card.add(datePanel);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(daysLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(daysField);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(runBtn);
        
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(card, BorderLayout.NORTH);
        
        simPanel.add(header, BorderLayout.NORTH);
        simPanel.add(wrapper, BorderLayout.CENTER);
    }
}
