package ebanking.controllers;

import ebanking.model.services.BankService;
import ebanking.model.users.User;
import ebanking.view.*;
import javax.swing.*;

/**
 * Main Controller - manages GUI interface and navigation
 */
public class Controller {
    
    private final BankService bankService;
    private JFrame mainFrame;
    private LoginPanel loginPanel;
    private PersonDashboard personDashboard;
    private BusinessDashboard businessDashboard;
    private AdminDashboard adminDashboard;
    
    public Controller() {
        this.bankService = BankService.getInstance();
        initializeFrame();
    }
    
    /**
     * Initialize main application frame
     */
    private void initializeFrame() {
        mainFrame = new JFrame("Bank Of TUC - E-Banking System");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1200, 800);
        mainFrame.setLocationRelativeTo(null);
        
        // Add window closing handler to save data
        mainFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                bankService.shutdownSystem();
            }
        });
    }
    
    /**
     * Start the application
     */
    public void start() {
        showLoginScreen();
        mainFrame.setVisible(true);
    }
    
    /**
     * Show login screen
     */
    public void showLoginScreen() {
        loginPanel = new LoginPanel(this);
        mainFrame.getContentPane().removeAll();
        mainFrame.getContentPane().add(loginPanel);
        mainFrame.revalidate();
        mainFrame.repaint();
    }
    
    /**
     * Handle login attempt
     */
    public void handleLogin(String username, String password) {
        boolean success = bankService.login(username, password);
        
        if (success) {
            User currentUser = bankService.getCurrentUser();
            showDashboard(currentUser);
        } else {
            JOptionPane.showMessageDialog(mainFrame,
                "Invalid username or password",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Show appropriate dashboard based on user type
     */
    private void showDashboard(User user) {
        mainFrame.getContentPane().removeAll();
        
        switch (user.getUserType()) {
            case PERSON:
                personDashboard = new PersonDashboard(this);
                mainFrame.getContentPane().add(personDashboard);
                break;
                
            case BUSINESS:
                businessDashboard = new BusinessDashboard(this);
                mainFrame.getContentPane().add(businessDashboard);
                break;
                
            case ADMIN:
                adminDashboard = new AdminDashboard(this);
                mainFrame.getContentPane().add(adminDashboard);
                break;
        }
        
        mainFrame.revalidate();
        mainFrame.repaint();
    }
    
    /**
     * Handle logout
     */
    public void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(mainFrame,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            bankService.logout();
            showLoginScreen();
        }
    }
    
    /**
     * Get bank service instance
     */
    public BankService getBankService() {
        return bankService;
    }
    
    /**
     * Get main frame
     */
    public JFrame getMainFrame() {
        return mainFrame;
    }
}