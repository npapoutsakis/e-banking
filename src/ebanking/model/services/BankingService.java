package ebanking.model.services;

import ebanking.model.accounts.Account;
import ebanking.model.accounts.PersonalAccount;
import ebanking.model.bill.Bill;
import ebanking.model.bill.BillBuilder;
import ebanking.model.dao.AccountDAO;
import ebanking.model.dao.BillDAO;
import ebanking.model.dao.StandingOrderDAO;
import ebanking.model.dao.UserDAO;
import ebanking.model.orders.StandingOrder;
import ebanking.model.statement.Statement;
import ebanking.model.transactions.Transaction;
import ebanking.model.transactions.TransactionFactory;
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;
import ebanking.model.utils.IdGenerator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * (ΤΕΛΙΚΗ ΕΚΔΟΣΗ)
 * Υλοποιεί το μοτίβο "Πρόσοψη" (Facade).
 * Αυτή είναι η *μοναδική* κλάση με την οποία θα επικοινωνεί
 * ο Controller (GUI/CLI).
 *
 * Φορτώνει τα πάντα 1 φορά στην αρχή (μέσω των Singleton DAO).
 * Αποθηκεύει τα πάντα 1 φορά στο τέλος, όταν κληθεί η .shutdown().
 */
public class BankingService {

    private static BankingService instance;

    // Οι "κρυμμένες" υπηρεσίες
    private final UserDAO userDAO;
    private final AccountDAO accountDAO;
    private final BillDAO billDAO;
    private final StandingOrderDAO standingOrderDAO;
    private final IdGenerator idGenerator;
    private final AuthenticationService authService;
    private final SimulationService simulationService;

    // Private constructor (Singleton)
    private BankingService() {
        this.userDAO = UserDAO.getInstance();
        this.accountDAO = AccountDAO.getInstance();
        this.billDAO = BillDAO.getInstance();
        this.standingOrderDAO = StandingOrderDAO.getInstance();
        this.idGenerator = IdGenerator.getInstance();
        this.authService = AuthenticationService.getInstance();
        this.simulationService = new SimulationService();
    }

    public static synchronized BankingService getInstance() {
        if (instance == null) {
            instance = new BankingService();
        }
        return instance;
    }

    // --- 1. ΥΠΗΡΕΣΙΕΣ ΤΑΥΤΟΠΟΙΗΣΗΣ ---

    public boolean login(String username, String password) {
        return this.authService.login(username, password);
    }
    public void logout() {
        this.authService.logout();
    }
    public User getCurrentUser() {
        return this.authService.getCurrentUser();
    }
    public boolean isUserLoggedIn() {
        return this.authService.isUserLoggedIn();
    }

    // --- 2. ΥΠΗΡΕΣΙΕΣ ΑΝΑΚΤΗΣΗΣ ΔΕΔΟΜΕΝΩΝ (Getters) ---

    public List<Account> getAccountsForCurrentUser() {
        User currentUser = this.authService.getCurrentUser();
        if (currentUser == null) return new ArrayList<>();

        List<Account> userAccounts = new ArrayList<>();
        for (Account acc : this.accountDAO.getEntities()) {
            if (acc.getOwner().getUserId().equals(currentUser.getUserId())) {
                userAccounts.add(acc);
            }
        }
        return userAccounts;
    }

    public List<Bill> getUnpaidBillsForCurrentUser() {
        List<Account> userAccounts = getAccountsForCurrentUser();
        List<Bill> unpaidBills = new ArrayList<>();
        for (Account acc : userAccounts) {
            unpaidBills.addAll(this.billDAO.getUnpaidBillsByPayerIban(acc.getAccountNumber()));
        }
        return unpaidBills;
    }

    public List<Statement> getStatementsForAccount(Account account) {
        return account.getStatements();
    }

    // --- 3. ΥΠΗΡΕΣΙΕΣ ΣΥΝΑΛΛΑΓΩΝ (Client Actions) ---

    public boolean makeDeposit(Account account, double amount, String description) {
        Transaction tx = TransactionFactory.createDeposit(account, amount, description);
        return tx.execute(); // Αλλάζει μόνο τη μνήμη
    }

    public boolean makeWithdrawal(Account account, double amount, String description) {
        Transaction tx = TransactionFactory.createWithdrawal(account, amount, description);
        return tx.execute(); // Αλλάζει μόνο τη μνήμη
    }

    public boolean makeSimpleTransfer(Account source, Account destination, double amount, String description) {
        Transaction tx = TransactionFactory.createTransfer(source, destination, amount, description);
        return tx.execute(); // Αλλάζει μόνο τη μνήμη
    }

    public boolean makeInterbankTransfer(Account source, String externalIban, double amount, String description) {
        Transaction tx = TransactionFactory.createInterBankTransfer(source, externalIban, amount, description);
        return tx.execute(); // Αλλάζει μόνο τη μνήμη (θα χρεώσει και το fee 1.50€)
    }

    public boolean payBill(Bill billToPay, Account accountToPayFrom) {
        Account billerAccount = null;
        for (Account acc : accountDAO.getEntities()) {
            // Βρίσκουμε τον λογαριασμό που ανήκει στην επιχείρηση-εκδότη
            if (acc.getOwner().getUserId().equals(billToPay.getIssuer().getUserId())) {
                billerAccount = acc;
                break;
            }
        }
        if (billerAccount == null) {
            System.err.println("Service Error: Δεν βρέθηκε ο λογαριασμός της επιχείρησης.");
            return false;
        }

        Transaction tx = TransactionFactory.createPayment(
                billToPay, accountToPayFrom, billerAccount,
                "Πληρωμή Λογαριασμού: " + billToPay.getBillId()
        );

        return tx.execute(); // Αλλάζει μνήμη (υπόλοιπα, fee 0.50€, και isPaid=true)
    }

    // --- 4. ΥΠΗΡΕΣΙΕΣ ΔΗΜΙΟΥΡΓΙΑΣ (Creation Actions) ---

    public Account createNewPersonalAccount(Person owner, double initialBalance) {
        String newIban = this.idGenerator.generatePersonalAccountID();
        Account newAccount = new PersonalAccount(newIban, owner, initialBalance);
        this.accountDAO.insert(newAccount);
        return newAccount;
    }

    // Λειτουργία Επιχείρησης
    public Bill createNewBill(double amount, String payerIban, String dueDate) {
        User currentUser = this.authService.getCurrentUser();
        // Έλεγχος αν ο χρήστης είναι επιχείρηση
        if (!(currentUser instanceof Business)) {
            System.err.println("Service Error: Μόνο οι επιχειρήσεις μπορούν να εκδώσουν λογαριασμούς.");
            return null;
        }

        Bill bill = new BillBuilder(idGenerator.generateBillID())
                .withAmount(amount)
                .fromBusiness((Business) currentUser) // Ο εκδότης είναι ο συνδεδεμένος χρήστης
                .toPerson(payerIban)
                .withDueDate(dueDate)
                .build();

        this.billDAO.insert(bill);
        return bill;
    }

    // Λειτουργία Πελάτη
    public StandingOrder createNewStandingOrder(Account source, Account destination, double amount, String description, LocalDate startDate, int frequencyDays) {
        // 1. Φτιάξε το Command
        Transaction txCommand = TransactionFactory.createTransfer(source, destination, amount, description);

        // 2. Φτιάξε την Πάγια Εντολή
        String newId = idGenerator.generateOrderID();
        StandingOrder order = new StandingOrder(newId, txCommand, startDate, frequencyDays);

        this.standingOrderDAO.insert(order);
        return order;
    }

    // --- 5. ΥΠΗΡΕΣΙΕΣ ΣΥΣΤΗΜΑΤΟΣ (Simulation & Shutdown) ---

    // Λειτουργία Προσομοίωσης
    public void runSimulation(LocalDate startDate, int daysToRun) {
        this.simulationService.runSimulation(startDate, daysToRun);
    }

    /**
     * Αποθηκεύει ΟΛΗ την κατάσταση της εφαρμογής στα αρχεία .json.
     * Καλείται 1 φορά όταν κλείνει το πρόγραμμα.
     */
    public void shutdown() {
        System.out.println("BankingService: Saving all data to disk...");
        this.userDAO.save();
        this.accountDAO.save();
        this.billDAO.save();
        this.standingOrderDAO.save();
        System.out.println("BankingService: Save complete.");
    }
}