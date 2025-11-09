package ebanking;

import ebanking.controllers.SwingController;
import ebanking.controllers.TerminalController;

import javax.swing.*;

/**
 * Main Entry Point for Bank of TUC E-Banking System
 * PLH302 - Information Systems Design & Development
 * Technical University of Crete
 */
public class Main {
    public static void main(String[] args) {
        showModeSelectionDialog();
    }

    /**
     * Show a dialog to select between GUI and Terminal modes
     */
    private static void showModeSelectionDialog() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Continue with default look and feel
        }

        String[] options = {"GUI Mode", "Terminal Mode", "Cancel"};
        int choice = JOptionPane.showOptionDialog(
                null,
                "Choose Mode:",
                "Bank of TUC - Mode Selection",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        switch (choice) {
            case 0: // GUI Mode
                startGUI();
                break;
            case 1: // Terminal Mode
                startTerminal();
                break;
            default: // Cancel or close
                System.out.println("Application cancelled by user.");
                System.exit(0);
        }
    }

    /**
     * Start the application in GUI mode
     */
    private static void startGUI() {
        SwingUtilities.invokeLater(() -> {
            try {
                SwingController controller = new SwingController();
                controller.start();
                System.out.println("GUI mode started successfully.");
            } catch (Exception e) {
                System.err.println("Error starting GUI mode: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to start GUI mode:\n" + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }

    /**
     * Start the application in Terminal mode
     */
    private static void startTerminal() {
        try {
            TerminalController controller = new TerminalController();
            controller.start();
            System.out.println("Terminal mode started successfully.");
        } catch (Exception e) {
            System.err.println("Error starting Terminal mode: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

}