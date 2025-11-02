package ebanking;

import ebanking.model.accounts.Account;
import ebanking.model.accounts.BusinessAccount;
import ebanking.model.accounts.PersonalAccount;
import ebanking.model.dao.AccountDAO;
import ebanking.model.dao.BillDAO;
import ebanking.model.dao.StandingOrderDAO;
import ebanking.model.dao.UserDAO;
import ebanking.model.orders.StandingOrder;
import ebanking.model.services.SimulationService; // Import τον "Μαέστρο"
import ebanking.model.transactions.Transaction;
import ebanking.model.transactions.TransactionFactory;
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;
import java.time.LocalDate;

/**
 * Κλάση Main για να τεστάρουμε τη StandingOrder
 * σε μια προσομοίωση 4 ημερών, με *καθημερινή* εκτέλεση.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("--- E-BANKING 4-DAY CONSECUTIVE TEST ---");

        // [PHASE 1] Αρχικοποίηση όλων των DAO
        System.out.println("[PHASE 1] Initializing all DAOs...");
        UserDAO userDAO = UserDAO.getInstance();
        AccountDAO accountDAO = AccountDAO.getInstance();
        BillDAO billDAO = BillDAO.getInstance();
        StandingOrderDAO standingOrderDAO = StandingOrderDAO.getInstance();

        // [PHASE 2] Καθαρισμός παλιών δεδομένων
        System.out.println("[PHASE 2] Clearing all data from memory...");
        userDAO.getEntities().clear();
        accountDAO.getEntities().clear();
        billDAO.getEntities().clear();
        standingOrderDAO.getEntities().clear();

        // [PHASE 3] Δημιουργία test data
        System.out.println("[PHASE 3] Creating new test data...");

        // Users & Accounts
        Person user1 = new Person("papou", "pass123", "Nikos", "Papoutsakis");
        Business user2 = new Business("tuc_market", "pass456", "TUC Market");
        userDAO.insert(user1);
        userDAO.insert(user2);

        // Ο Nikos ξεκινά με 1000€
        Account acc1 = new PersonalAccount("GR12345", user1, 1000.0);
        Account acc2 = new BusinessAccount("GR98765", user2, 5000.0);
        accountDAO.insert(acc1);
        accountDAO.insert(acc2);

        // --- ΡΥΘΜΙΣΗ ΤΟΥ TEST ---
        // Συναλλαγή: 150€ από Nikos -> TUC Market
        Transaction txCommand = TransactionFactory.createTransfer(
                acc1,
                acc2,
                150.0,
                "Daily Payment"
        );

        // Ημερομηνία έναρξης: ΣΗΜΕΡΑ
        LocalDate startDate = LocalDate.now();

        // **Συχνότητα: 1 ΗΜΕΡΑ (ΚΑΘΗΜΕΡΙΝΑ)**
        int frequency = 1;

        StandingOrder order1 = new StandingOrder(
                "so-daily",
                txCommand,
                startDate,
                frequency
        );
        standingOrderDAO.insert(order1);
        // --- ΤΕΛΟΣ ΡΥΘΜΙΣΗΣ ---

        System.out.println("Test data created successfully.");
        System.out.println("  > StandingOrder scheduled for: " + startDate + " (Today)");
        System.out.println("  > Frequency set to: " + frequency + " day(s)");

        // [PHASE 4] Αποθήκευση της κατάστασης "ΠΡΙΝ"
        System.out.println("[PHASE 4] Saving 'BEFORE' state to JSON files...");
        userDAO.save();
        accountDAO.save();
        billDAO.save(); // (Κενό)
        standingOrderDAO.save();
        System.out.println("SAVE COMPLETE.");

        // [PHASE 5] Εκτέλεση της Προσομοίωσης
        System.out.println("\n[PHASE 5] Executing 4-DAY Simulation...");

        // Τυπώνουμε υπόλοιπα ΠΡΙΝ
        System.out.println("  --- Balances BEFORE simulation ---");
        System.out.println("    > " + acc1.getOwner().getUsername() + ": " + acc1.getBalance() + " EUR"); // 1000.0
        System.out.println("    > " + acc2.getOwner().getUsername() + ": " + acc2.getBalance() + " EUR"); // 5000.0

        // Δημιουργούμε τον "Μαέστρο"
        SimulationService sim = new SimulationService();

        // **ΤΡΕΧΟΥΜΕ ΤΗΝ ΠΡΟΣΟΜΟΙΩΣΗ ΓΙΑ 4 ΜΕΡΕΣ**
        sim.runSimulation(LocalDate.now(), 4);

        // --- ΤΥΠΩΝΟΥΜΕ ΚΑΤΑΣΤΑΣΗ ΜΕΤΑ ---
        // (4 πληρωμές * 150€ = 600€)
        System.out.println("\n  --- Balances AFTER 4-day simulation ---");
        System.out.println("    > FINAL " + acc1.getOwner().getUsername() + ": " + acc1.getBalance() + " EUR"); // 1000 - 600 = 400.0
        System.out.println("    > FINAL " + acc2.getOwner().getUsername() + ": " + acc2.getBalance() + " EUR"); // 5000 + 600 = 5600.0

        // Έλεγχος της ίδιας της εντολής
        StandingOrder loadedOrder = standingOrderDAO.getEntity("so-daily");
        System.out.println("  > FINAL Order 'so-daily' next run: " + loadedOrder.getNextExecutionDate()); // Πρέπει να είναι 4 μέρες μετά από σήμερα
        System.out.println("  > FINAL Order 'so-daily' isActive: " + loadedOrder.isActive()); // true

        // [PHASE 6] Τελική Αποθήκευση (Η κατάσταση "ΜΕΤΑ")
        System.out.println("\n[PHASE 6] Saving 'AFTER' state to JSON files...");
        accountDAO.save(); // Σώζει τα νέα υπόλοιπα (400.0 / 5600.0)
        standingOrderDAO.save(); // Σώζει τη νέα 'nextExecutionDate'

        System.out.println("FINAL SAVE COMPLETE. Check 'accounts.json' and 'standingOrders.json' to see the changes!");
        System.out.println("\n--- 4-DAY SIMULATION TEST COMPLETE ---");
    }
}