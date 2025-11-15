package ebanking.view.gui;

import ebanking.controllers.SwingController;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class SimulationPanel extends JPanel {

    private final SwingController controller;
    private JTextArea outputArea;

    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color LIGHT_BG = new Color(245, 247, 250);
    private static final Color DARK_COLOR = new Color(44, 62, 80);

    public SimulationPanel(SwingController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        initializeComponents();
    }

    private void initializeComponents() {
        add(createTopBar(), BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(LIGHT_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        mainPanel.add(createInputPanel(), BorderLayout.NORTH);
        mainPanel.add(createOutputPanel(), BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LIGHT_BG),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel title = new JLabel("Standing Orders Simulation");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(DARK_COLOR);

        JButton backButton = createButton("Back", PRIMARY_COLOR);
        backButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.showAdminDashboard();
            }
        });

        topBar.add(title, BorderLayout.WEST);
        topBar.add(backButton, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Simulation Parameters"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Start Date:"), gbc);
        gbc.gridx = 1;
        JTextField dateField = new JTextField(controller.getBankService().getSystemDate().toString(), 15);
        dateField.setPreferredSize(new Dimension(200, 35));
        panel.add(dateField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Days to Simulate:"), gbc);
        gbc.gridx = 1;
        JSpinner daysSpinner = new JSpinner(new SpinnerNumberModel(30, 1, 365, 1));
        daysSpinner.setPreferredSize(new Dimension(200, 35));
        panel.add(daysSpinner, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        JButton runButton = createStyledButton("Run Simulation", SUCCESS_COLOR);
        runButton.addActionListener(e -> {
            try {
                LocalDate startDate = LocalDate.parse(dateField.getText());
                LocalDate systemDate = controller.getBankService().getSystemDate();
                int days = (int) daysSpinner.getValue();
                
                // Validate start date is not in the past
                if (startDate.isBefore(systemDate)) {
                    JOptionPane.showMessageDialog(this,
                        "Start date cannot be before current system date (" + systemDate + ").",
                        "Invalid Date",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }

                outputArea.setText("Starting simulation...\n");

                // Redirect System.out temporarily
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                java.io.PrintStream ps = new java.io.PrintStream(baos);
                java.io.PrintStream old = System.out;
                System.setOut(ps);

                controller.getBankService().runSimulation(startDate, days);

                System.out.flush();
                System.setOut(old);

                outputArea.setText(baos.toString());
                controller.refreshAllPanels(); // Refresh all panels to show updated balances and transactions
                
                // Update start date field to current system date
                dateField.setText(controller.getBankService().getSystemDate().toString());
                
                controller.showSuccessMessage("Simulation completed!");

            } catch (Exception ex) {
                controller.showErrorMessage("Error: " + ex.getMessage());
            }
        });
        panel.add(runButton, gbc);

        return panel;
    }

    private JPanel createOutputPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Output"));

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        outputArea.setText("Simulation output will appear here...\n");

        JScrollPane scrollPane = new JScrollPane(outputArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(200, 40));
        return button;
    }
}