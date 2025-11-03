package ebanking.view.gui;

import ebanking.controller.gui.LoginController;
import javax.swing.*;
import java.awt.*;

/**
 * Το "Χαζό" View (V) για την οθόνη Login.
 * Ειδοποιεί τον Controller για τα events.
 */
public class LoginView extends JFrame {

    private final JTextField usernameField;
    private final JPasswordField passwordField;

    public LoginView(LoginController controller) {

        setTitle("Bank of TUC - Σύνδεση");
        setSize(350, 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        JButton loginButton = new JButton("Σύνδεση");

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(passwordField, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(loginButton, gbc);

        add(panel);

        // Σύνδεση του Event με τον Controller
        loginButton.addActionListener(e -> {
            controller.handleLoginAttempt(
                    usernameField.getText(),
                    new String(passwordField.getPassword())
            );
        });
    }

    // Μέθοδοι που "διατάζει" ο Controller
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Σφάλμα Σύνδεσης", JOptionPane.ERROR_MESSAGE);
    }

    public void closeWindow() {
        this.dispose();
    }
}