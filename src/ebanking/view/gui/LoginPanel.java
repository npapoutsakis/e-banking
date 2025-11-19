package ebanking.view.gui;

import ebanking.controllers.SwingController;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {

    private final SwingController controller;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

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
        JPanel card = new JPanel();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 30, 15, 30);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        // Title
        JLabel titleLabel = new JLabel("Bank of TUC", SwingConstants.CENTER);
        gbc.gridy = 0;
        card.add(titleLabel, gbc);

        // Subtitle
        JLabel subtitleLabel = new JLabel("E-Banking System", SwingConstants.CENTER);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 30, 30, 30);
        card.add(subtitleLabel, gbc);

        // Username label
        JLabel usernameLabel = new JLabel("Username");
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
        return new JTextField(20);
    }

    /**
     * Create styled password field
     */
    private JPasswordField createStyledPasswordField() {
        return new JPasswordField(20);
    }

    /**
     * Create primary button (blue)
     */
    private JButton createPrimaryButton(String text) {
        return new JButton(text);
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