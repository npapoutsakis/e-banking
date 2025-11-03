package ebanking.controller;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.services.BankService;
import ebanking.model.statement.Statement;
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;
import ebanking.view.cli.MainMenuViewCLI; // <-- 1. Import το "Χαζό" View

import java.time.LocalDate;
import java.util.List;

/**
 * (ΔΙΟΡΘΩΜΕΝΗ ΕΚΔΟΣΗ MVC)
 * Υλοποιεί τον Controller
 * για το Command Line Interface (CLI).
 * Αυτός είναι ο "εγκέφαλος" που μιλάει με το Model (BankingService)
 * και δίνει εντολές στο View (MainMenuViewCLI).
 */
public class CLIController {

    private final BankService model;
    private final MainMenuViewCLI view; // <-- 2. Ο Controller "κατέχει" το View

    public CLIController() {
        this.model = BankService.getInstance();
        this.view = new MainMenuViewCLI(); // <-- 3. Δημιουργεί το View
    }

    /**
     * Η κύρια μέθοδος που ξεκινά την εφαρμογή CLI.
     * Αυτός είναι ο ΚΕΝΤΡΙΚΟΣ ΒΡΟΧΟΣ (LOOP) της εφαρμογής.
     */
    public void start() {
        view.showWelcome();
        boolean appIsRunning = true;

        while (appIsRunning) {

            // --- 1. ΒΡΟΧΟΣ LOGIN ---
            // (Περιμένει εδώ μέχρι ο χρήστης να συνδεθεί)
            while (!model.isUserLoggedIn()) {
                String username = view.ask("Username:");
                String password = view.ask("Password:");

                boolean success = model.login(username, password);
                if (!success) {
                    view.showError("Λάθος στοιχεία. Προσπαθήστε ξανά.");
                }
            }

            // --- 2. ΒΡΟΧΟΣ ΚΥΡΙΩΣ ΜΕΝΟΥ ---
            // (Όταν ο χρήστης συνδεθεί, μπαίνει εδώ)
            // Η mainMenuLoop() επιστρέφει:
            // true = ο χρήστης έκανε Logout (επιστροφή στο Login)
            // false = ο χρήστης πάτησε Έξοδο (τέρμα η εφαρμογή)
            appIsRunning = mainMenuLoop();
        }

        view.showMessage("Έξοδος από την εφαρμογή...");
    }

    /**
     * Ο κεντρικός βρόχος (loop) του κυρίως μενού.
     * @return true (Logout) ή false (Exit)
     */
    private boolean mainMenuLoop() {
        while (true) { // Άπειρος βρόχος

            User currentUser = this.model.getCurrentUser();
            String choice = view.showMainMenu(currentUser); // Το View δείχνει το μενού

            switch (choice) {
                // Κοινές
                case "1": handleShowAccountsAndStatements(); break;
                case "2": handleDeposit(); break;
                case "3": handleWithdrawal(); break;
                case "4.": handleSimpleTransfer(); break;
                case "5": handleInterbankTransfer(); break;
                // Πελάτη
                case "P1": if (currentUser instanceof Person) handlePayBill(); break;
                case "P2": if (currentUser instanceof Person) handleCreateStandingOrder(); break;
                case "P3": if (currentUser instanceof Person) handleCreateNewAccount(); break;
                // Επιχείρησης
                case "B1": if (currentUser instanceof Business) handleCreateBill(); break;
                // Συστήματος
                case "S1": handleRunSimulation(); break;

                case "9": // 9. Logout (Επιστροφή στο Login)
                    this.model.logout();
                    view.showGoodbye();
                    return true; // Σπάει το mainMenuLoop, αλλά το appIsRunning = true

                case "0": // (Αν προσθέσουμε "0. Έξοδος")
                    return false;

                default:
                    view.showError("Άκυρη επιλογή.");
            }
        }
    }

    // --- HANDLERS ΓΙΑ ΟΛΕΣ ΤΙΣ ΛΕΙΤΟΥΡΓΙΕΣ ---
    // (Αυτά είναι καθαρή λογική Controller)

    private void handleShowAccountsAndStatements() {
        List<Account> accounts = model.getAccountsForCurrentUser();
        view.showAccounts(accounts); // Δώσε εντολή στο View
        if (accounts.isEmpty()) return;

        int choice = view.askForChoice("Επιλέξτε λογαριασμό για κινήσεις (0 για έξοδο):", accounts.size());
        if (choice == -1) return; // (Αν ο χρήστης επιλέξει 0)

        Account selectedAccount = accounts.get(choice);
        List<Statement> statements = model.getStatementsForAccount(selectedAccount);
        view.showStatements(statements); // Δώσε εντολή στο View
    }

    private void handleDeposit() {
        Account targetAccount = selectAccount("Επιλέξτε λογαριασμό κατάθεσης:");
        if (targetAccount == null) return;

        double amount = view.askForDouble("Ποσό κατάθεσης:");

        boolean success = model.makeDeposit(targetAccount, amount, "Κατάθεση από CLI");
        if (success) {
            view.showMessage("Επιτυχής κατάθεση! Νέο υπόλοιπο: " + targetAccount.getBalance() + " EUR");
        } else {
            view.showError("Η κατάθεση απέτυχε.");
        }
    }

    private void handleWithdrawal() {
        Account sourceAccount = selectAccount("Επιλέξτε λογαριασμό ανάληψης:");
        if (sourceAccount == null) return;

        double amount = view.askForDouble("Ποσό ανάληψης:");

        boolean success = model.makeWithdrawal(sourceAccount, amount, "Ανάληψη από CLI");
        if (success) {
            view.showMessage("Επιτυχής ανάληψη! Νέο υπόλοιπο: " + sourceAccount.getBalance() + " EUR");
        } else {
            view.showError("Η ανάληψη απέτυχε (Πιθανώς ανεπαρκές υπόλοιπο).");
        }
    }

    private void handleSimpleTransfer() {
        Account sourceAccount = selectAccount("Από (Λογαριασμός Χρέωσης):");
        if (sourceAccount == null) return;

        // (Η εύρεση του destAccount θα έπρεπε να γίνεται με AccountDAO.getEntity(iban))
        Account destAccount = selectAccount("Προς (Λογαριασμός Πίστωσης):");
        if (destAccount == null) return;

        double amount = view.askForDouble("Ποσό:");

        boolean success = model.makeSimpleTransfer(sourceAccount, destAccount, amount, "Μεταφορά από CLI");
        if (success) {
            view.showMessage("Επιτυχής μεταφορά! Νέο υπόλοιπο: " + sourceAccount.getBalance() + " EUR");
        } else {
            view.showError("! Η μεταφορά απέτυχε (Πιθανώς ανεπαρκές υπόλοιπο).");
        }
    }

    private void handleInterbankTransfer() {
        Account sourceAccount = selectAccount("Από:");
        if (sourceAccount == null) return;

        String externalIban = view.ask("IBAN Παραλήπτη (π.χ. GR... ή DE...):");
        double amount = view.askForDouble("Ποσό:");

        if (!view.askForConfirmation("Προσοχή: Προμήθεια 1.50 EUR. Επιβεβαίωση; (Y/N):")) {
            view.showMessage("Ακύρωση.");
            return;
        }

        boolean success = model.makeInterbankTransfer(sourceAccount, externalIban, amount, "Έμβασμα από CLI");
        if (success) {
            view.showMessage("Το έμβασμα εκτελέστηκε! Νέο υπόλοιπο: " + sourceAccount.getBalance() + " EUR");
        } else {
            view.showError("! Το έμβασμα απέτυχε (Πιθανώς ανεπαρκές υπόλοιπο).");
        }
    }

    private void handlePayBill() {
        List<Bill> bills = model.getUnpaidBillsForCurrentUser();
        if (bills.isEmpty()) {
            view.showMessage("Δεν έχετε ανεξόφλητους λογαριασμούς.");
            return;
        }
        view.showUnpaidBills(bills);
        int choice = view.askForChoice("Επιλέξτε λογαριασμό για πληρωμή:", bills.size());
        Bill selectedBill = bills.get(choice);

        Account payerAccount = selectAccount("Επιλέξτε λογαριασμό χρέωσης:");
        if (payerAccount == null) return;

        if (!view.askForConfirmation("Προσοχή: Προμήθεια 0.50 EUR. Επιβεβαίωση; (Y/N):")) {
            view.showMessage("Ακύρωση.");
            return;
        }

        boolean success = model.payBill(selectedBill, payerAccount);
        if (success) {
            view.showMessage("Η πληρωμή ολοκληρώθηκε! Νέο υπόλοιπο: " + payerAccount.getBalance() + " EUR");
        } else {
            view.showError("! Η πληρωμή απέτυχε (Πιθανώς ανεπαρκές υπόλοιπο).");
        }
    }

    private void handleCreateBill() {
        double amount = view.askForDouble("Ποσό:");
        String payerIban = view.ask("IBAN Πελάτη (π.χ. PTUC...):");
        LocalDate dueDate = view.askForDate("Ημερομηνία Λήξης");

        Bill newBill = model.createNewBill(amount, payerIban, dueDate.toString());
        if (newBill != null) {
            view.showMessage("Επιτυχής δημιουργία! Νέο ID Λογαριασμού: " + newBill.getBillId());
        } else {
            view.showError("! Η δημιουργία απέτυχε.");
        }
    }

    private void handleCreateStandingOrder() {
        Account sourceAccount = selectAccount("Από:");
        if (sourceAccount == null) return;
        Account destAccount = selectAccount("Προς (Εντός Τράπεζας):");
        if (destAccount == null) return;

        double amount = view.askForDouble("Ποσό:");
        String desc = view.ask("Περιγραφή:");
        LocalDate startDate = view.askForDate("Ημερομηνία 1ης Εκτέλεσης");
        int freq = (int) view.askForDouble("Συχνότητα (σε ημέρες, π.χ. 30):");

        model.createNewStandingOrder(sourceAccount, destAccount, amount, desc, startDate, freq);
        view.showMessage("Η πάγια εντολή δημιουργήθηκε επιτυχώς!");
    }

    private void handleRunSimulation() {
        int days = (int) view.askForDouble("Πόσες μέρες να τρέξει η προσομοίωση:");
        model.runSimulation(LocalDate.now(), days);
        view.showMessage("\n--- Η ΠΡΟΣΟΜΟΙΩΣΗ ΟΛΟΚΛΗΡΩΘΗΚΕ ---");
        handleShowAccountsAndStatements(); // Δείξε τα νέα υπόλοιπα
    }

    /**
     * Handler για το "Άνοιγμα Νέου Λογαριασμού" (Λειτουργία Person)
     *
     */
    private void handleCreateNewAccount() {
        view.showMessage("\n--- Άνοιγμα Νέου Προσωπικού Λογαριασμού ---");

        // 1. Ρωτάμε για την αρχική κατάθεση
        double initialBalance = view.askForDouble("Αρχική Κατάθεση (π.χ. 50.0):");
        if (initialBalance < 0) return; // (Το askForDouble χειρίζεται το <= 0)

        // 2. Παίρνουμε τον τρέχοντα χρήστη (που ξέρουμε ότι είναι Person)
        Person currentUser = (Person) model.getCurrentUser();

        // 3. Καλούμε το Model (BankingService)
        Account newAccount = model.createNewPersonalAccount(currentUser, initialBalance);

        // 4. Εμφάνισε αποτέλεσμα
        view.showMessage("Επιτυχία! Ο νέος λογαριασμός δημιουργήθηκε:");
        view.showMessage("  > IBAN: " + newAccount.getAccountNumber());
        view.showMessage("  > Υπόλοιπο: " + newAccount.getBalance() + " EUR");
    }
    // --- ΒΟΗΘΗΤΙΚΗ ΜΕΘΟΔΟΣ (Controller Helper) ---

    private Account selectAccount(String prompt) {
        List<Account> accounts = model.getAccountsForCurrentUser();
        if (accounts.isEmpty()) {
            view.showError("Δεν βρέθηκαν διαθέσιμοι λογαριασμοί.");
            return null;
        }
        view.showMessage(prompt);
        for (int i = 0; i < accounts.size(); i++) {
            view.showMessage(String.format("  %d. %s (Υπόλοιπο: %.2f EUR)",
                    (i + 1), accounts.get(i).getAccountNumber(), accounts.get(i).getBalance()));
        }
        int choice = view.askForChoice("Επιλογή:", accounts.size());
        return accounts.get(choice);
    }
}