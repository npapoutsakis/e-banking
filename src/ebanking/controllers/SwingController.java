package ebanking.controllers;

import ebanking.model.services.BankService;
import ebanking.model.users.User;
import ebanking.model.enums.UserType;
import ebanking.view.gui.*;
import javax.swing.*;

/**
 * Swing Controller - MVC Pattern
 * Manages the GUI application flow and coordinates between Model and View
 */
public class SwingController {

    private final BankService bankService;
    private JFrame mainFrame;
    private LoginPanel loginPanel;
    private DashboardPanel dashboardPanel;
    private AccountPanel accountPanel;
    private TransactionPanel transactionPanel;
    private BillPanel billPanel;
    private StandingOrderPanel standingOrderPanel;
    private AdminPanel adminPanel;
    private SimulationPanel simulationPanel;

    public SwingController() {
        this.bankService = BankService.getInstance();
        initializeGUI();
    }

    /**
     * Initialize the main GUI frame and all panels
     */
    private void initializeGUI() {
        // Set modern Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } 
        catch (Exception e) {
            System.err.println("Could not set Look and Feel");
        }

        // Create main frame
        mainFrame = new JFrame("Bank of TUC - E-Banking System");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1200, 800);
        mainFrame.setLocationRelativeTo(null); // Center on screen
        mainFrame.setIconImage(new ImageIcon("icons/TUC_logo.png").getImage());

        loginPanel = new LoginPanel(this);

        // Start with login panel
        showLoginPanel();

        // Make frame visible
        mainFrame.setVisible(true);

        // Add window listener to save data on close
        mainFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                shutdown();
            }
        });
    }

    /**
     * Show the login panel
     */
    public void showLoginPanel() {
        // Recreate login panel to reset state
        loginPanel = new LoginPanel(this);
        mainFrame.getContentPane().removeAll();
        mainFrame.getContentPane().add(loginPanel);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    /**
     * Attempt to login with provided credentials
     */
    public boolean login(String username, String password) {
        if (bankService.login(username, password)) {
            User currentUser = bankService.getCurrentUser();
            initializeUserPanels(currentUser);
            showDashboard();
            return true;
        }
        return false;
    }

    /**
     * Initialize panels based on user type
     */
    private void initializeUserPanels(User user) {
        UserType userType = user.getUserType();

        // Common panels for all non-admin users
        if (userType != UserType.ADMIN) {
            dashboardPanel = new DashboardPanel(this, user);
            accountPanel = new AccountPanel(this, user);
            transactionPanel = new TransactionPanel(this, user);
            standingOrderPanel = new StandingOrderPanel(this, user);
        }

        // Person-specific panels
        if (userType == UserType.PERSON) {
            billPanel = new BillPanel(this, user, false); // false = payer view
        }

        // Business-specific panels
        if (userType == UserType.BUSINESS) {
            billPanel = new BillPanel(this, user, true); // true = issuer view
        }

        // Admin-specific panels
        if (userType == UserType.ADMIN) {
            adminPanel = new AdminPanel(this);
            simulationPanel = new SimulationPanel(this);
        }
    }

    /**
     * Show the dashboard (main screen after login)
     */
    public void showDashboard() {
        User currentUser = bankService.getCurrentUser();

        if (currentUser.getUserType() == UserType.ADMIN) {
            showAdminDashboard();
        } else {
            mainFrame.getContentPane().removeAll();
            mainFrame.getContentPane().add(dashboardPanel);
            mainFrame.revalidate();
            mainFrame.repaint();
        }
    }

    /**
     * Refresh the dashboard data without changing the view
     */
    public void refreshDashboard() {
        if (dashboardPanel != null) {
            dashboardPanel.refresh();
        }
    }
    
    /**
     * Refresh all panels to show updated data
     */
    public void refreshAllPanels() {
        if (dashboardPanel != null) {
            dashboardPanel.refresh();
        }
        if (accountPanel != null) {
            accountPanel.refreshData();
        }
        if (transactionPanel != null) {
            transactionPanel.refreshData();
        }
        if (billPanel != null) {
            billPanel.refreshData();
        }
        if (standingOrderPanel != null) {
            standingOrderPanel.refreshData();
        }
        if (adminPanel != null) {
            adminPanel.refreshData();
        }
    }

    /**
     * Show admin dashboard
     */
    public void showAdminDashboard() {
        mainFrame.getContentPane().removeAll();
        mainFrame.getContentPane().add(adminPanel);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    /**
     * Show account management panel
     */
    public void showAccountPanel() {
        mainFrame.getContentPane().removeAll();
        mainFrame.getContentPane().add(accountPanel);
        accountPanel.refreshData(); // Refresh account list
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    /**
     * Show transaction panel
     */
    public void showTransactionPanel() {
        mainFrame.getContentPane().removeAll();
        mainFrame.getContentPane().add(transactionPanel);
        transactionPanel.refreshData();
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    /**
     * Show bill panel
     */
    public void showBillPanel() {
        mainFrame.getContentPane().removeAll();
        mainFrame.getContentPane().add(billPanel);
        billPanel.refreshData();
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    /**
     * Show standing order panel
     */
    public void showStandingOrderPanel() {
        mainFrame.getContentPane().removeAll();
        mainFrame.getContentPane().add(standingOrderPanel);
        standingOrderPanel.refreshData();
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    /**
     * Show simulation panel (admin only)
     */
    public void showSimulationPanel() {
        mainFrame.getContentPane().removeAll();
        mainFrame.getContentPane().add(simulationPanel);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    /**
     * Logout current user
     */
    public void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                mainFrame,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            bankService.logout();

            // Clear all panels
            dashboardPanel = null;
            accountPanel = null;
            transactionPanel = null;
            billPanel = null;
            standingOrderPanel = null;
            adminPanel = null;
            simulationPanel = null;

            // Show login panel
            showLoginPanel();
        }
    }

    /**
     * Shutdown application
     */
    private void shutdown() {
        bankService.shutdownSystem();
        System.exit(0);
    }
    
    /**
     * Exit application (public method for EXIT button)
     */
    public void exitApplication() {
        shutdown();
    }

    /**
     * Get the BankService instance
     */
    public BankService getBankService() {
        return bankService;
    }

    /**
     * Get the main frame
     */
    public JFrame getMainFrame() {
        return mainFrame;
    }

    /**
     * Show success message dialog
     */
    public void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(
                mainFrame,
                message,
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Show error message dialog
     */
    public void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(
                mainFrame,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Show warning message dialog
     */
    public void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(
                mainFrame,
                message,
                "Warning",
                JOptionPane.WARNING_MESSAGE
        );
    }

    /**
     * Show confirmation dialog
     */
    public boolean showConfirmDialog(String message) {
        int result = JOptionPane.showConfirmDialog(
                mainFrame,
                message,
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );
        return result == JOptionPane.YES_OPTION;
    }

    /**
     * Start the GUI application
     */
    public void start() {
        SwingUtilities.invokeLater(() -> {
            mainFrame.setVisible(true);
            mainFrame.toFront();
            mainFrame.requestFocus();
        });
    }

    /**
     * Main entry point for GUI mode
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SwingController controller = new SwingController();
            controller.start();
        });
    }
}