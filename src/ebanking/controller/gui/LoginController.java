package ebanking.controller.gui;

import ebanking.model.services.BankingService;
import ebanking.view.gui.LoginView;

/**
 * Ο "Έξυπνος" Controller (C) για την οθόνη Login.
 * Μιλάει με το BankingService.
 */
public class LoginController {

    private final BankingService bankingService;
    private final LoginView view;

    public LoginController() {
        this.bankingService = BankingService.getInstance();
        this.view = new LoginView(this);
    }

    /**
     * Η Main.java καλεί αυτή τη μέθοδο για να ξεκινήσει το GUI.
     */
    public void start() {
        this.view.setVisible(true);
    }

    /**
     * Καλείται από το LoginView όταν ο χρήστης πατάει "Login".
     */
    public void handleLoginAttempt(String username, String password) {

        // 1. Μίλα στο Model
        boolean success = bankingService.login(username, password);

        // 2. Αποφάσισε
        if (success) {
            // Πέτυχε! Κλείσε το LoginView...
            view.closeWindow();

            // ...και "Δώσε τη Σκυτάλη" στον επόμενο Controller
            MainDashboardController dashboardController = new MainDashboardController();
            dashboardController.start();

        } else {
            // Απέτυχε! Διάταξε το View να δείξει σφάλμα
            view.showError("Λάθος Username ή Password. Προσπαθήστε ξανά.");
        }
    }
}