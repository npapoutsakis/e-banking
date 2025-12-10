package ebanking.view;

import ebanking.controllers.Controller;
import javax.swing.*;
import java.awt.*;

/**
 * Login screen panel
 */
public class LoginPanel extends JPanel {
    
    private Controller controller;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    
    public LoginPanel(Controller controller) {
        this.controller = controller;
        initializeUI();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        // Create gradient from blue-purple to lighter purple
        int width = getWidth();
        int height = getHeight();
        Color color1 = new Color(88, 101, 182);  // Blue-purple
        Color color2 = new Color(165, 110, 180); // Lighter purple
        GradientPaint gp = new GradientPaint(0, 0, color1, width, height, color2);
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, width, height);
    }
    
    private void initializeUI() {
        setLayout(new GridBagLayout());
        setOpaque(false); // Make transparent for gradient
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 0);
        
        // Create white login card with rounded corners
        JPanel loginCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        loginCard.setLayout(new GridBagLayout());
        loginCard.setOpaque(false);
        loginCard.setPreferredSize(new Dimension(530, 480));
        loginCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.gridx = 0;
        cardGbc.fill = GridBagConstraints.HORIZONTAL;
        cardGbc.insets = new Insets(8, 40, 8, 40);
        
        // Title - "Bank Of TUC" centered
        JLabel titleLabel = new JLabel("Bank Of TUC", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.BLACK);
        cardGbc.gridy = 0;
        cardGbc.insets = new Insets(30, 40, 30, 40);
        loginCard.add(titleLabel, cardGbc);
        
        // Username Label
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        usernameLabel.setForeground(new Color(150, 150, 150));
        usernameLabel.setHorizontalAlignment(SwingConstants.LEFT);
        cardGbc.gridy = 1;
        cardGbc.insets = new Insets(5, 40, 3, 40);
        cardGbc.anchor = GridBagConstraints.WEST;
        loginCard.add(usernameLabel, cardGbc);
        
        // Username Field - Minimalist style
        usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setForeground(Color.BLACK);
        usernameField.setBackground(Color.WHITE);
        usernameField.setCaretColor(Color.BLACK);
        usernameField.setPreferredSize(new Dimension(300, 35));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        cardGbc.gridy = 2;
        cardGbc.insets = new Insets(0, 40, 20, 40);
        cardGbc.anchor = GridBagConstraints.CENTER;
        loginCard.add(usernameField, cardGbc);
        
        // Password Label
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordLabel.setForeground(new Color(150, 150, 150));
        passwordLabel.setHorizontalAlignment(SwingConstants.LEFT);
        cardGbc.gridy = 3;
        cardGbc.insets = new Insets(5, 40, 3, 40);
        cardGbc.anchor = GridBagConstraints.WEST;
        loginCard.add(passwordLabel, cardGbc);
        
        // Password Field - Minimalist style
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setForeground(Color.BLACK);
        passwordField.setBackground(Color.WHITE);
        passwordField.setCaretColor(Color.BLACK);
        passwordField.setPreferredSize(new Dimension(300, 35));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        cardGbc.gridy = 4;
        cardGbc.insets = new Insets(0, 40, 10, 40);
        cardGbc.anchor = GridBagConstraints.CENTER;
        loginCard.add(passwordField, cardGbc);
        
        // Add Enter key listener to password field
        passwordField.addActionListener(e -> performLogin());
        
        // Login Button - Rounded, clean style
        loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(300, 45));
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setForeground(Color.BLACK);
        loginButton.setBackground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(true);
        loginButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        loginButton.setOpaque(true);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> performLogin());
        
        // Hover effect for login button
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(245, 245, 245));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(Color.WHITE);
            }
        });
        
        cardGbc.gridy = 5;
        cardGbc.insets = new Insets(10, 40, 20, 40);
        cardGbc.anchor = GridBagConstraints.CENTER;
        loginCard.add(loginButton, cardGbc);
        
        // Exit Button - Subtle at bottom
        JButton exitButton = new JButton("Exit Application");
        exitButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        exitButton.setForeground(new Color(150, 150, 150));
        exitButton.setBackground(Color.WHITE);
        exitButton.setFocusPainted(false);
        exitButton.setBorderPainted(false);
        exitButton.setOpaque(false);
        exitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exitButton.addActionListener(e -> {
            controller.getBankService().shutdownSystem();
            System.exit(0);
        });
        
        exitButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                exitButton.setForeground(Color.BLACK);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                exitButton.setForeground(new Color(150, 150, 150));
            }
        });
        
        cardGbc.gridy = 6;
        cardGbc.insets = new Insets(5, 40, 20, 40);
        loginCard.add(exitButton, cardGbc);
        
        // Add login card to main panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(loginCard, gbc);
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter both username and password",
                "Invalid Input",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        controller.handleLogin(username, password);
    }
}
