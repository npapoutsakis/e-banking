package ebanking.view;

import ebanking.controllers.Controller;
import ebanking.model.services.BankService;
import ebanking.model.users.User;
import ebanking.model.enums.UserType;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

/**
 * Fixed Admin Dashboard
 * Fixes: Solved rendering artifacts in sidebar by correctly handling transparency.
 */
public class AdminDashboard extends JPanel {
    
    // Modern Color Palette (matching PersonDashboard)
    private static final Color BG_COLOR = new Color(243, 244, 246);
    private static final Color SIDEBAR_BG = Color.WHITE;
    
    private static final Color PRIMARY_COLOR = new Color(79, 70, 229); // Indigo
    private static final Color ACCENT_COLOR = new Color(99, 102, 241);
    
    private static final Color TEXT_DARK = new Color(17, 24, 39);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color DANGER_COLOR = new Color(239, 68, 68);

    // Fonts
    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    private Controller controller;
    private BankService bankService;
    
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Map<String, JButton> navButtons = new HashMap<>();
    
    // Panels
    private JPanel overviewPanel;
    private JPanel usersPanel;
    private JPanel simPanel;

    public AdminDashboard(Controller controller) {
        this.controller = controller;
        this.bankService = controller.getBankService();
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);
        
        // --- Sidebar ---
        add(createSidebar(), BorderLayout.WEST);
        
        // --- Main Content Area ---
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(BG_COLOR);
        
        // Top Header
        mainArea.add(createHeader(), BorderLayout.NORTH);
        
        // --- Content Area ---
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_COLOR);
        contentPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        
        // Initialize Views
        createOverviewPanel();
        createUsersPanel();
        createSimulationPanel();
        
        contentPanel.add(overviewPanel, "overview");
        contentPanel.add(usersPanel, "users");
        contentPanel.add(simPanel, "simulation");
        
        mainArea.add(contentPanel, BorderLayout.CENTER);
        add(mainArea, BorderLayout.CENTER);
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR));
        
        // Brand Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 25));
        header.setOpaque(false);
        JLabel logoIcon = new JLabel(new VectorIcon(VectorIcon.Symbol.SHIELD, 24, PRIMARY_COLOR));
        JLabel titleLabel = new JLabel("Admin Portal");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(PRIMARY_COLOR);
        header.add(logoIcon);
        header.add(titleLabel);
        sidebar.add(header, BorderLayout.NORTH);
        
        // Navigation
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setOpaque(false);
        nav.setBorder(new EmptyBorder(20, 10, 0, 10));
        
        addNavButton(nav, "System Overview", "overview", VectorIcon.Symbol.GRID);
        addNavButton(nav, "User Management", "users", VectorIcon.Symbol.USERS);
        addNavButton(nav, "System Simulation", "simulation", VectorIcon.Symbol.CLOCK);
        
        sidebar.add(nav, BorderLayout.CENTER);
        
        // Logout Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Custom painting for the glassy logout button
        JButton logoutBtn = new JButton("Sign Out") {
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
        logoutBtn.setFont(FONT_BODY);
        logoutBtn.setForeground(TEXT_MUTED);
        logoutBtn.setBackground(new Color(249, 250, 251));
        logoutBtn.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(8, new Color(255, 255, 255, 20)),
            new EmptyBorder(10, 15, 10, 15)
        ));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setOpaque(false); // CRITICAL FIX
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setIcon(new VectorIcon(VectorIcon.Symbol.POWER, 16, new Color(229, 231, 235)));
        logoutBtn.setIconTextGap(10);
        
        logoutBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { logoutBtn.setForeground(DANGER_COLOR); }
            public void mouseExited(MouseEvent e) { logoutBtn.setForeground(new Color(229, 231, 235)); }
        });
        logoutBtn.addActionListener(e -> controller.handleLogout());
        
        footer.add(logoutBtn, BorderLayout.SOUTH);
        sidebar.add(footer, BorderLayout.SOUTH);
        
        return sidebar;
    }
    
    private void addNavButton(JPanel panel, String text, String viewName, VectorIcon.Symbol symbol) {
        // CRITICAL FIX: Custom button to handle transparency properly
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                // If background has alpha, paint it manually
                if (getBackground().getAlpha() < 255 && getBackground().getAlpha() > 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setComposite(AlphaComposite.SrcOver);
                    g2.setColor(getBackground());
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(viewName.equals("overview") ? PRIMARY_COLOR : TEXT_MUTED);
        btn.setBackground(viewName.equals("overview") ? new Color(238, 242, 255) : SIDEBAR_BG);
        btn.setIcon(new VectorIcon(symbol, 18, viewName.equals("overview") ? PRIMARY_COLOR : TEXT_MUTED));
        btn.setIconTextGap(15);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 15, 12, 15));
        btn.setMaximumSize(new Dimension(240, 50));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false); // CRITICAL FIX: We handle painting
        btn.setOpaque(false);            // CRITICAL FIX: Tell Swing we are transparent
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("symbol", symbol);
        
        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, viewName);
            updateNavState(viewName);
            if(viewName.equals("overview")) refreshOverview();
            if(viewName.equals("users")) refreshUsers();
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
                btn.setIcon(new VectorIcon(sym, 18, PRIMARY_COLOR));
            } else {
                btn.setForeground(TEXT_MUTED);
                btn.setBackground(SIDEBAR_BG);
                btn.setIcon(new VectorIcon(sym, 18, TEXT_MUTED));
            }
            btn.repaint();
        });
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_COLOR);
        header.setBorder(new EmptyBorder(25, 30, 0, 30));

        JLabel title = new JLabel("Admin Overview");
        title.setFont(FONT_HEADER);
        title.setForeground(TEXT_DARK);
        
        JLabel dateLabel = new JLabel(bankService.getSystemDate().toString());
        dateLabel.setFont(FONT_BODY);
        dateLabel.setForeground(TEXT_MUTED);

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(BG_COLOR);
        textPanel.add(title);
        textPanel.add(dateLabel);

        header.add(textPanel, BorderLayout.WEST);

        return header;
    }
    
    // ================= OVERVIEW PANEL =================
    
    private void createOverviewPanel() {
        overviewPanel = new JPanel(new BorderLayout());
        overviewPanel.setOpaque(false);
        refreshOverview();
    }
    
    private void refreshOverview() {
        overviewPanel.removeAll();
        
        // Container for grid with proper sizing
        JPanel gridContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        gridContainer.setOpaque(false);
        
        int users = bankService.getUserDAO().getEntities().size();
        int accounts = bankService.getAccountDAO().getEntities().size();
        int bills = bankService.getBillDAO().getEntities().size();
        int orders = bankService.getStandingOrderDAO().getEntities().size();
        
        gridContainer.add(createStatCard("Total Users", String.valueOf(users), VectorIcon.Symbol.USERS, PRIMARY_COLOR));
        gridContainer.add(createStatCard("Total Accounts", String.valueOf(accounts), VectorIcon.Symbol.CARD, PRIMARY_COLOR));
        gridContainer.add(createStatCard("Active Bills", String.valueOf(bills), VectorIcon.Symbol.DOC, PRIMARY_COLOR));
        gridContainer.add(createStatCard("Standing Orders", String.valueOf(orders), VectorIcon.Symbol.CLOCK, PRIMARY_COLOR));
        
        JScrollPane scrollPane = new JScrollPane(gridContainer);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        overviewPanel.add(scrollPane, BorderLayout.CENTER);
        overviewPanel.revalidate();
        overviewPanel.repaint();
    }
    
    private JPanel createStatCard(String label, String value, VectorIcon.Symbol icon, Color themeColor) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PRIMARY_COLOR);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            }
        };
        card.setPreferredSize(new Dimension(240, 160));
        card.setMaximumSize(new Dimension(240, 160));
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel iconLabel = new JLabel(new VectorIcon(icon, 30, Color.WHITE));
        top.add(titleLabel, BorderLayout.WEST);
        top.add(iconLabel, BorderLayout.EAST);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setHorizontalAlignment(SwingConstants.LEFT);
        
        card.add(top, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }
    
    // ================= USERS PANEL =================
    
    private void createUsersPanel() {
        usersPanel = new JPanel(new BorderLayout(0, 20));
        usersPanel.setOpaque(false);
        refreshUsers();
    }
    
    private void refreshUsers() {
        usersPanel.removeAll();
        
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("User Management");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_DARK);
        ModernButton createBtn = new ModernButton("+ Create User", ACCENT_COLOR);
        createBtn.addActionListener(e -> showCreateUserDialog());
        header.add(title, BorderLayout.WEST);
        header.add(createBtn, BorderLayout.EAST);
        
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);
        
        for (User user : bankService.getUserDAO().getEntities()) {
            if (user.getUserType() != UserType.ADMIN) {
                listPanel.add(createUserRow(user));
                listPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        
        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        
        usersPanel.add(header, BorderLayout.NORTH);
        usersPanel.add(scroll, BorderLayout.CENTER);
        
        usersPanel.revalidate();
        usersPanel.repaint();
    }
    
    private JPanel createUserRow(User user) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        row.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(10, BORDER_COLOR),
            new EmptyBorder(15, 20, 15, 20)
        ));
        
        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        JLabel nameLabel = new JLabel(user.getUsername());
        nameLabel.setFont(FONT_TITLE);
        nameLabel.setForeground(TEXT_DARK);
        JLabel typeLabel = new JLabel(user.getUserType().toString() + " • ID: " + user.getUserId());
        typeLabel.setFont(FONT_SMALL);
        typeLabel.setForeground(TEXT_MUTED);
        info.add(nameLabel);
        info.add(typeLabel);
        
        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setFont(FONT_BODY);
        deleteBtn.setForeground(DANGER_COLOR);
        deleteBtn.setContentAreaFilled(false);
        deleteBtn.setBorder(BorderFactory.createLineBorder(DANGER_COLOR));
        deleteBtn.setFocusPainted(false);
        deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteBtn.setPreferredSize(new Dimension(80, 35));
        deleteBtn.addActionListener(e -> deleteUser(user));
        
        row.add(info, BorderLayout.WEST);
        row.add(deleteBtn, BorderLayout.EAST);
        return row;
    }
    
    // ================= SIMULATION PANEL =================
    
    private void createSimulationPanel() {
        simPanel = new JPanel(new BorderLayout(0, 25));
        simPanel.setOpaque(false);
        
        JLabel title = new JLabel("System Simulation");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_DARK);
        simPanel.add(title, BorderLayout.NORTH);
        
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(12, BORDER_COLOR),
            new EmptyBorder(30, 30, 30, 30)
        ));
        
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datePanel.setOpaque(false);
        JLabel dateLabel = new JLabel("Current System Date: ");
        dateLabel.setFont(FONT_BODY);
        JLabel dateValue = new JLabel(bankService.getSystemDate().toString());
        dateValue.setFont(new Font("Segoe UI", Font.BOLD, 24));
        dateValue.setForeground(ACCENT_COLOR);
        datePanel.add(dateLabel);
        datePanel.add(dateValue);
        
        JLabel daysLabel = new JLabel("Days to Simulate:");
        daysLabel.setFont(FONT_BODY);
        daysLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextField daysField = new JTextField("30");
        daysField.setFont(FONT_BODY);
        daysField.setMaximumSize(new Dimension(200, 40));
        daysField.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        ModernButton runBtn = new ModernButton("Run Simulation", new Color(79, 70, 229));
        runBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        runBtn.addActionListener(e -> {
            try {
                int days = Integer.parseInt(daysField.getText());
                bankService.runSimulation(bankService.getSystemDate(), days);
                dateValue.setText(bankService.getSystemDate().toString());
                JOptionPane.showMessageDialog(this, "Simulation completed! " + days + " days passed.");
                refreshOverview();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });
        
        card.add(datePanel);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(daysLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(daysField);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(runBtn);
        card.add(Box.createVerticalGlue());
        
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.NORTH);
        simPanel.add(wrapper, BorderLayout.CENTER);
    }
    
    // ================= ACTIONS =================
    
    private void showCreateUserDialog() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Person", "Business"});
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JTextField nameField = new JTextField(); 
        JTextField lastField = new JTextField(); 
        
        panel.add(new JLabel("User Type:")); panel.add(typeBox);
        panel.add(new JLabel("Username:")); panel.add(userField);
        panel.add(new JLabel("Password:")); panel.add(passField);
        panel.add(new JLabel("Name / Business Name:")); panel.add(nameField);
        panel.add(new JLabel("Last Name (Person only):")); panel.add(lastField);
        
        if (JOptionPane.showConfirmDialog(this, panel, "Create New User", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                String type = (String) typeBox.getSelectedItem();
                UserType userType = type.equals("Person") ? UserType.PERSON : UserType.BUSINESS;
                
                if (userType == UserType.PERSON) {
                    bankService.createUser(userField.getText(), new String(passField.getPassword()), userType, nameField.getText(), lastField.getText());
                } else {
                    bankService.createUser(userField.getText(), new String(passField.getPassword()), userType, nameField.getText());
                }
                bankService.getUserDAO().save();
                refreshUsers();
                refreshOverview();
                JOptionPane.showMessageDialog(this, "User created successfully!");
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }
    
    private void deleteUser(User user) {
        if (JOptionPane.showConfirmDialog(this, "Delete user " + user.getUsername() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (bankService.deleteUser(user.getUserId())) {
                refreshUsers();
                refreshOverview();
            } else { JOptionPane.showMessageDialog(this, "Could not delete user."); }
        }
    }

    // ================= COMPONENTS =================
    
    /** Modern Rounded Button with proper transparency handling */
    private static class ModernButton extends JButton {
        public ModernButton(String text, Color bg) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setBackground(bg);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false); // CRITICAL
            setOpaque(false);            // CRITICAL
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 20, 10, 20));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            super.paintComponent(g);
            g2.dispose();
        }
    }
    
    private static class RoundedBorder implements Border {
        int radius; Color borderColor;
        RoundedBorder(int r, Color c) { this.radius=r; this.borderColor=c; }
        public Insets getBorderInsets(Component c) { return new Insets(radius,radius,radius,radius); }
        public boolean isBorderOpaque() { return true; }
        public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(borderColor);
            g2.drawRoundRect(x, y, w-1, h-1, radius, radius);
            g2.dispose();
        }
    }
    
    private static class VectorIcon implements Icon {
        enum Symbol { SHIELD, GRID, USERS, CLOCK, POWER, CARD, DOC }
        Symbol s; int size; Color c;
        VectorIcon(Symbol s, int size, Color c) { this.s=s; this.size=size; this.c=c; }
        public void paintIcon(Component cmp, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(c);
            g2.translate(x, y);
            double sc = size/24.0; g2.scale(sc, sc);
            switch(s) {
                case SHIELD: g2.drawLine(4,4,20,4); g2.drawLine(20,4,20,10); g2.drawArc(4,4,16,16,180,180); break;
                case GRID: g2.drawRect(3,3,8,8); g2.drawRect(13,3,8,8); g2.drawRect(3,13,8,8); g2.drawRect(13,13,8,8); break;
                case USERS: g2.drawOval(8,4,8,8); g2.drawArc(4,14,16,10,0,180); break;
                case CLOCK: g2.drawOval(2,2,20,20); g2.drawLine(12,6,12,12); g2.drawLine(12,12,16,12); break;
                case POWER: g2.drawArc(6,6,12,12,-60,300); g2.drawLine(12,4,12,10); break;
                case CARD: g2.drawRoundRect(2,6,20,12,2,2); g2.drawLine(2,10,22,10); break;
                case DOC: g2.drawRect(6,2,12,20); g2.drawLine(9,6,15,6); g2.drawLine(9,10,15,10); break;
            }
            g2.dispose();
        }
        public int getIconWidth() { return size; }
        public int getIconHeight() { return size; }
    }
}