package ebanking.controllers;

import ebanking.model.services.BankService;
import ebanking.model.users.User;
import ebanking.view.*;
import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main Controller
 */
public class Controller {
    
    private final BankService model;
    private JFrame mainPanel;
    private LoginPanel loginPanel;
    private PersonDashboard personDashboard;
    private BusinessDashboard businessDashboard;
    private AdminDashboard adminDashboard;
    
    public Controller() {
        this.model = BankService.getInstance();
        initializeFrame();
    }
    
    private void initializeFrame() {
        mainPanel = new JFrame("Bank Of TUC - E-Banking System");
        mainPanel.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainPanel.setSize(1200, 800);
        mainPanel.setLocationRelativeTo(null);
        
        // window listeenr to handle shutdown
        mainPanel.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent windowEvent) {
                model.shutdownSystem();
            }
        });
    }
    
    public void start() {
        showLoginScreen();
        mainPanel.setVisible(true);
    }
    
    public void showLoginScreen() {
        loginPanel = new LoginPanel(this);
        mainPanel.getContentPane().removeAll();
        mainPanel.getContentPane().add(loginPanel);
        mainPanel.revalidate();
        mainPanel.repaint();
    }
    
    public void handleLogin(String username, String password) {
        boolean success = model.login(username, password);
        if (success) {
            User currentUser = model.getCurrentUser();
            showDashboard(currentUser);
        } 
        else {
            JOptionPane.showMessageDialog(mainPanel, "Invalid username or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showDashboard(User user) {
        mainPanel.getContentPane().removeAll();
        
        switch (user.getUserType()) {
            case PERSON:
                personDashboard = new PersonDashboard(this);
                mainPanel.getContentPane().add(personDashboard);
                break;
                
            case BUSINESS:
                businessDashboard = new BusinessDashboard(this);
                mainPanel.getContentPane().add(businessDashboard);
                break;
                
            case ADMIN:
                adminDashboard = new AdminDashboard(this);
                mainPanel.getContentPane().add(adminDashboard);
                break;
        }
        
        mainPanel.revalidate();
        mainPanel.repaint();
    }
    
    public void handleLogout() {
        model.logout();
        showLoginScreen();
    }
    
    // Model
    public BankService getModel() {
        return model;
    }
    
    // View
    public JFrame getMainPanel() {
        return mainPanel;
    }
}