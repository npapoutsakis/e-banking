package ebanking.controller.cli;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.services.BankService;
import ebanking.model.statement.Statement;
import ebanking.model.users.Admin;
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;
import ebanking.view.cli.MainMenuViewCLI; // <-- Import το "Χαζό" View

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * (Πλήρης Έκδοση)
 * Υλοποιεί τον Controller
 * για το Command Line Interface (CLI).
 * Μιλάει *αποκλειστικά* με το BankService (Model)
 * και δίνει εντολές στο MainMenuViewCLI (View).
 */
public class MainCliController {

    private final BankService bankService;
    private final MainMenuViewCLI view;

    public MainCliController() {
        this.bankService = BankService.getInstance();
        this.view = new MainMenuViewCLI();
    }

    public void start() {
        view.showWelcome();
        boolean appIsRunning = true;

        while (appIsRunning) {
            while (!bankService.isLoggedIn()) {
                String username = view.ask("Username:");
                String password = view.ask("Password:");

                boolean success = bankService.login(username, password);
                if (!success) {
                    view.showError("Λάθος στοιχεία. Προσπαθήστε ξανά.");
                }
            }
            appIsRunning = mainMenuLoop();
        }

        view.showMessage("Έξοδος από την εφαρμογή...");
    }

    /**
     * Ο κεντρικός βρόχος (loop) του κυρίως μενού.
     * @return true (Logout) ή false (Exit)
     */
    private boolean mainMenuLoop() {
        while (true) {
            User currentUser = bankService.getCurrentUser();
            String choice = view.showMainMenu(currentUser);

            // --- Ο Controller "σκέφτεται" και αποφασίζει ---
            switch (choice) {
                // Κοινές
                case "1": handleShowAccountsAndStatements(); break;

                // Person
                case "P1": if (currentUser instanceof Person) handleDeposit(); break;
                case "P2": if (currentUser instanceof Person) handleWithdrawal(); break;
                case "P3": if (currentUser instanceof Person) handleSimpleTransfer(); break;
                case "P4": if (currentUser instanceof Person) handleInterbankTransfer(); break;
                case "P5": if (currentUser instanceof Person) handlePayBill(); break;
                case "P6": if (currentUser instanceof Person) handleCreateStandingOrder(); break;
                case "P7": if (currentUser instanceof Person) handleCreateNewAccount(); break;

                // Business
                case "B1": if (currentUser instanceof Business) handleCreateBill(); break;

                // Admin
                case "A1": if (currentUser instanceof Admin) handleRunSimulation(); break;

                case "9": // 9. Logout (Επιστροφή στο Login)
                    bankService.logout();
                    view.showGoodbye();
                    return true; // Σπάει το mainMenuLoop, αλλά το appIsRunning = true

                default:
                    view.showError("Άκυρη επιλογή.");
            }
        }
    }

    // --- HANDLERS ΓΙΑ ΟΛΕΣ ΤΙΣ ΛΕΙΤΟΥΡΓΙΕΣ ---

    private void handleShowAccountsAndStatements() {
        List<Account> accounts = bankService.getUserAccounts();
        view.showAccounts(accounts);
        if (accounts.isEmpty()) return;

        int choice = view.askForChoice("Επιλέξτε λογαριασμό για κινήσεις (0 για έξοδο):", accounts.size() + 1);
        if (choice == -1) return; // (Αν ο χρήστης επιλέξει 0)

        Account selectedAccount = accounts.get(choice);
        List<Statement> statements = bankService.getStatementsForAccount(selectedAccount);
        view.showStatements(statements);
    }

    private void handleDeposit() {
        Account targetAccount = selectAccount(bankService.getUserAccounts(), "Επιλέξτε λογαριασμό κατάθεσης:");
        if (targetAccount == null) return;
        double amount = view.askForDouble("Ποσό κατάθεσης:");

        boolean success = bankService.initiateDeposit(targetAccount, amount, "Κατάθεση από CLI");
        if (success) {
            view.showMessage("Επιτυχής κατάθεση! Νέο υπόλοιπο: " + targetAccount.getBalance() + " EUR");
        } else {
            view.showError("Η κατάθεση απέτυχε.");
        }
    }

    private void handleWithdrawal() {
        Account sourceAccount = selectAccount(bankService.getUserAccounts(), "Επιλέξτε λογαριασμό ανάληψης:");
        if (sourceAccount == null) return;
        double amount = view.askForDouble("Ποσό ανάληψης:");

        boolean success = bankService.initiateWithdrawal(sourceAccount, amount, "Ανάληψη από CLI");
        if (success) {
            view.showMessage("Επιτυχής ανάληψη! Νέο υπόλοιπο: " + sourceAccount.getBalance() + " EUR");
        } else {
            view.showError("Η ανάληψη απέτυχε (Πιθανώς ανεπαρκές υπόλοιπο).");
        }
    }

    private void handleSimpleTransfer() {
        List<Account> allAccounts = bankService.getUserAccounts();
        Account sourceAccount = selectAccount(allAccounts, "Από (Λογαριασμός Χρέωσης):");
        if (sourceAccount == null) return;

        // Φιλτράρουμε τη λίστα (όπως ζήτησες)
        List<Account> destinationOptions = allAccounts.stream()
                .filter(acc -> !acc.getAccountNumber().equals(sourceAccount.getAccountNumber()))
                .collect(Collectors.toList());

        Account destAccount = selectAccount(destinationOptions, "Προς (Λογαριασμός Πίστωσης):");
        if (destAccount == null) {
            view.showError("Δεν υπάρχουν άλλοι διαθέσιμοι λογαριασμοί για μεταφορά.");
            return;
        }

        double amount = view.askForDouble("Ποσό:");

        boolean success = bankService.initiateSimpleTransfer(sourceAccount, destAccount, amount, "Μεταφορά από CLI");
        if (success) {
            view.showMessage("Επιτυχής μεταφορά! Νέο υπόλοιπο: " + sourceAccount.getBalance() + " EUR");
        } else {
            view.showError("! Η μεταφορά απέτυχε (Πιθανώς ανεπαρκές υπόλοιπο).");
        }
    }

    private void handleInterbankTransfer() {
        Account sourceAccount = selectAccount(bankService.getUserAccounts(), "Από:");
        if (sourceAccount == null) return;

        String externalIban = view.ask("IBAN Παραλήπτη (π.χ. GR... ή DE...):");
        double amount = view.askForDouble("Ποσό:");

        if (view.askForConfirmation("Προσοχή: Προμήθεια 1.50 EUR. Επιβεβαίωση; (Y/N):")) {
            view.showMessage("Ακύρωση.");
            return;
        }

        boolean success = bankService.initiateInterBankTransfer(sourceAccount, externalIban, amount, "Έμβασμα από CLI");
        if (success) {
            view.showMessage("Το έμβασμα εκτελέστηκε! Νέο υπόλοιπο: " + sourceAccount.getBalance() + " EUR");
        } else {
            view.showError("! Το έμβασμα απέτυχε (Πιθανώς ανεπαρκές υπόλοιπο).");
        }
    }

    private void handlePayBill() {
        List<Bill> bills = bankService.getUserBills();
        if (bills.isEmpty()) {
            view.showMessage("Δεν έχετε ανεξόφλητους λογαριασμούς.");
            return;
        }
        view.showUnpaidBills(bills);
        int choice = view.askForChoice("Επιλέξτε λογαριασμό για πληρωμή:", bills.size());
        Bill selectedBill = bills.get(choice);

        Account payerAccount = selectAccount(bankService.getUserAccounts(), "Επιλέξτε λογαριασμό χρέωσης:");
        if (payerAccount == null) return;

        if (view.askForConfirmation("Προσοχή: Προμήθεια 0.50 EUR. Επιβεβαίωση; (Y/N):")) {
            view.showMessage("Ακύρωση.");
            return;
        }

        boolean success = bankService.initiateBillPayment(selectedBill, payerAccount);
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

        Bill newBill = bankService.createNewBill(amount, payerIban, dueDate.toString());
        if (newBill != null) {
            view.showMessage("Επιτυχής δημιουργία! Νέο ID Λογαριασμού: " + newBill.getBillId());
        } else {
            view.showError("! Η δημιουργία απέτυχε.");
        }
    }

    private void handleCreateStandingOrder() {
        List<Account> allAccounts = bankService.getUserAccounts();
        Account sourceAccount = selectAccount(allAccounts, "Από:");
        if (sourceAccount == null) return;

        List<Account> destinationOptions = allAccounts.stream()
                .filter(acc -> !acc.getAccountNumber().equals(sourceAccount.getAccountNumber()))
                .collect(Collectors.toList());
        Account destAccount = selectAccount(destinationOptions, "Προς (Εντός Τράπεζας):");
        if (destAccount == null) {
            view.showError("Δεν υπάρχουν άλλοι διαθέσιμοι λογαριασμοί για μεταφορά.");
            return;
        }

        double amount = view.askForDouble("Ποσό:");
        String desc = view.ask("Περιγραφή:");
        LocalDate startDate = view.askForDate("Ημερομηνία 1ης Εκτέλεσης");
        int freq = (int) view.askForDouble("Συχνότητα (σε ημέρες, π.χ. 30):");

        bankService.createNewStandingOrder(sourceAccount, destAccount, amount, desc, startDate, freq);
        view.showMessage("Η πάγια εντολή δημιουργήθηκε επιτυχώς!");
    }

    private void handleRunSimulation() {
        int days = (int) view.askForDouble("Πόσες μέρες να τρέξει η προσομοίωση:");
        bankService.runSimulation(LocalDate.now(), days);
        view.showMessage("\n--- Η ΠΡΟΣΟΜΟΙΩΣΗ ΟΛΟΚΛΗΡΩΘΗΚΕ ---");
        handleShowAccountsAndStatements(); // Δείξε τα νέα υπόλοιπα
    }

    private void handleCreateNewAccount() {
        double initialBalance = view.askForDouble("Αρχική Κατάθεση (π.χ. 50.0):");
        Person currentUser = (Person) bankService.getCurrentUser();

        Account newAccount = bankService.createUserAccount(initialBalance);

        view.showMessage("Επιτυχία! Ο νέος λογαριασμός δημιουργήθηκε:");
        view.showMessage("  > IBAN: " + newAccount.getAccountNumber());
        view.showMessage("  > Υπόλοιπο: " + newAccount.getBalance() + " EUR");
    }

    // --- ΒΟΗΘΗΤΙΚΗ ΜΕΘΟΔΟΣ (Controller Helper) ---
    private Account selectAccount(List<Account> accounts, String prompt) {
        if (accounts.isEmpty()) {
            view.showError("! Δεν βρέθηκαν διαθέσιμοι λογαριασμοί.");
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