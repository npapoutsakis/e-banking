package ebanking.view.gui;

import ebanking.controllers.SwingController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Modern Login Panel with gradient background and smooth animations
 */
public class LoginPanel extends JPanel {

    private final SwingController controller;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    // Modern color scheme
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);      // Blue
    private static final Color DARK_COLOR = new Color(44, 62, 80);           // Dark Blue
    private static final Color LIGHT_COLOR = new Color(236, 240, 241);       // Light Gray

    public LoginPanel(SwingController controller) {
        this.controller = controller;
        setLayout(new GridBagLayout());
        initializeComponents();
    }

    /**
     * Initialize all components
     */
    private void initializeComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Create main login card
        JPanel loginCard = createLoginCard();

        gbc.gridx = 0;
        gbc.gridy = 0;
        add(loginCard, gbc);
    }

    /**
     * Create the main login card with rounded corners
     */
    private JPanel createLoginCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw rounded rectangle background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // Draw subtle shadow
                g2d.setColor(new Color(0, 0, 0, 20));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            }
        };

        card.setOpaque(false);
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(450, 450));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 30, 15, 30);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        // Title
        JLabel titleLabel = new JLabel("Bank of TUC", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(PRIMARY_COLOR);
        gbc.gridy = 0;
        card.add(titleLabel, gbc);

        // Subtitle
        JLabel subtitleLabel = new JLabel("E-Banking System", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(DARK_COLOR);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 30, 30, 30);
        card.add(subtitleLabel, gbc);

        // Username label
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        usernameLabel.setForeground(DARK_COLOR);
        gbc.gridy = 2;
        gbc.insets = new Insets(15, 30, 5, 30);
        card.add(usernameLabel, gbc);

        // Username field
        usernameField = createStyledTextField();
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 30, 15, 30);
        card.add(usernameField, gbc);

        // Password label
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passwordLabel.setForeground(DARK_COLOR);
        gbc.gridy = 4;
        gbc.insets = new Insets(15, 30, 5, 30);
        card.add(passwordLabel, gbc);

        // Password field
        passwordField = createStyledPasswordField();
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 30, 25, 30);
        card.add(passwordField, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setOpaque(false);
        
        // Login button
        loginButton = createPrimaryButton("LOGIN");
        loginButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                handleLogin();
            }
        });
        buttonPanel.add(loginButton);

        // Exit button
        JButton exitButton = createPrimaryButton("EXIT");
        exitButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.exitApplication();
            }
        });
        buttonPanel.add(exitButton);
        
        gbc.gridy = 6;
        gbc.insets = new Insets(10, 30, 30, 30);
        card.add(buttonPanel, gbc);

        // Add Enter key listener to password field
        passwordField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                handleLogin();
            }
        });

        return card;
    }

    /**
     * Create styled text field
     */
    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(0, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LIGHT_COLOR, 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // Add focus listener for border color change
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(LIGHT_COLOR, 2),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            }
        });

        return field;
    }

    /**
     * Create styled password field
     */
    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(0, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LIGHT_COLOR, 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // Add focus listener
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(LIGHT_COLOR, 2),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            }
        });

        return field;
    }

    /**
     * Create primary button (blue)
     */
    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(0, 45));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    /**
     * Paint gradient background
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Gradient background
        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(116, 185, 255),
                0, getHeight(), new Color(52, 138, 199)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }

    /**
     * Handle login button click
     */
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password");
            return;
        }

        // Disable button during login
        loginButton.setEnabled(false);
        loginButton.setText("Logging in...");

        // Use SwingWorker for non-blocking login
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return controller.login(username, password);
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (!success) {
                        showError("Invalid credentials. Please try again.");
                        passwordField.setText("");
                        loginButton.setEnabled(true);
                        loginButton.setText("LOGIN");
                    }
                    // If success, controller handles navigation
                } catch (Exception e) {
                    showError("Login error: " + e.getMessage());
                    loginButton.setEnabled(true);
                    loginButton.setText("LOGIN");
                }
            }
        };

        worker.execute();
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Login Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}