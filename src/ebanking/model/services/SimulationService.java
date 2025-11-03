package ebanking.model.services; // (Ή ebanking.model)

import ebanking.model.accounts.Account;
import ebanking.model.dao.AccountDAO;
import ebanking.model.dao.StandingOrderDAO;
import ebanking.model.orders.StandingOrder;
import java.time.LocalDate;
import java.util.List;

/**
 * Υλοποιεί την κεντρική λογική προσομοίωσης (ο "Μαέστρος")
 *.
 */
public class SimulationService {

    private final StandingOrderDAO standingOrderDAO;
    private final AccountDAO accountDAO;
    public SimulationService() {
        this.standingOrderDAO = StandingOrderDAO.getInstance();
        this.accountDAO = AccountDAO.getInstance();
    }

    /**
     * "Τρέχει" την προσομοίωση μέρα-μέρα.
     * @param startDate Η ημερομηνία έναρξης
     * @param daysToRun Πόσες μέρες θα "τρέξει"
     */
    public void runSimulation(LocalDate startDate, int daysToRun) {

        LocalDate currentDate = startDate;

        System.out.println("--- SIMULATION STARTING ---");
        System.out.println("Start Date: " + startDate + " | Simulating for " + daysToRun + " days.");

        // Ο Κύριος Βρόχος Προσομοίωσης (Loop "μέρα-μέρα")
        for (int i = 0; i < daysToRun; i++) {

            System.out.println("\n--- SIM DAY " + (i + 1) + " | DATE: " + currentDate + " ---");

            // --- 1. Εκτέλεση Πάγιων Εντολών ---
            executeStandingOrders(currentDate);

            // --- 2. Εκτέλεση Τοκισμού (Προσεχώς) ---
             executeInterestCalculation(currentDate);

            // --- 3. Προχώρα στην επόμενη μέρα ---
            currentDate = currentDate.plusDays(1);
        }

        System.out.println("\n--- SIMULATION FINISHED ---");
    }

    // -----------------------------------------------------------------
    // --- ΝΕΑ ΜΕΘΟΔΟΣ ΓΙΑ ΤΟΝ ΤΟΚΙΣΜΟ (ΒΗΜΑ 2) ---
    // -----------------------------------------------------------------

    /**
     * Εκτελεί τον ημερήσιο τοκισμό για ΟΛΟΥΣ τους λογαριασμούς,
     * καλώντας την .applyInterest() σε κάθε λογαριασμό.
     * @param currentDate Η τρέχουσα ημερομηνία
     */
    private void executeInterestCalculation(LocalDate currentDate) {
        System.out.println("  > Applying daily interest for all accounts...");

        // Παίρνουμε ΟΛΟΥΣ τους λογαριασμούς από το DAO
        List<Account> allAccounts = accountDAO.getEntities();

        for (Account acc : allAccounts) {
            // Καλεί την μέθοδο applyInterest() που φτιάξαμε
            // η οποία υπολογίζει τον ΗΜΕΡΗΣΙΟ τόκο.
            acc.applyInterest();
        }
    }

    /**
     * Η λογική που "τρέχει" τις πάγιες εντολές κάθε μέρα.
     */
    private void executeStandingOrders(LocalDate currentDate) {
        List<StandingOrder> allOrders = standingOrderDAO.getEntities();

        if (allOrders.isEmpty()) {
            return;
        }

        System.out.println("  > Checking " + allOrders.size() + " standing order(s)...");

        for (StandingOrder order : allOrders) {
            // Καλεί τη λογική της ίδιας της εντολής!
            order.checkAndExecute(currentDate);
        }
    }
}