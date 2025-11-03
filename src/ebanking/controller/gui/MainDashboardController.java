package ebanking.controller.gui;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.services.BankingService;
import ebanking.model.statement.Statement;
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;
import ebanking.view.gui.MainDashboardView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors; // <-- WΧΡΕΙΑΖΕΤΑΙ ΓΙΑ ΤΟ ΦΙΛΤΡΑΡΙΣΜΑ

/**
 * (Διορθωμένη Έκδοση 2.0)
 * Ο "Εγκέφαλος" (Controller) για την Κύρια Οθόνη.
 * Χειρίζεται ΟΛΕΣ τις λειτουργίες μετά το Login.
 */
public class MainDashboardController {

    private final BankingService bankingService;
    private final MainDashboardView view;

    public MainDashboardController() {
        this.bankingService = BankingService.getInstance();
        this.view = new MainDashboardView(this);
    }

    public void start() {
        User currentUser = bankingService.getCurrentUser();
        view.setWelcomeMessage("Καλώς όρισες, " + currentUser.getUsername());

        refreshAllData(); // Φορτώνει λογαριασμούς

        if (currentUser instanceof Person) {
            view.buildPersonTabs();
            refreshPersonData(); // Φορτώνει τα Bills
        } else if (currentUser instanceof Business) {
            view.buildBusinessTabs();
        }

        // Απενεργοποίηση κουμπιού "Άνοιγμα Λογαριασμού" αν είναι Business
        if (currentUser instanceof Business) {
            // (Θα έπρεπε να το κάνουμε στο View, αλλά για απλότητα
            //  θα έπρεπε να του δώσουμε το κουμπί)
            // view.getNewAccountButton().setEnabled(false);
        }

        view.setVisible(true);
    }

    // --- HANDLERS - ΚΑΛΟΥΝΤΑΙ ΑΠΟ ΤΟ VIEW ---

    public void handleAccountSelection(Account selected) {
        if (selected == null) {
            view.displayStatements(new ArrayList<>());
            return;
        }
        List<Statement> statements = bankingService.getStatementsForAccount(selected);
        view.displayStatements(statements);
    }

    public void handleDeposit(Account selectedAccount) {
        String amountString = view.askForInput("Ποσό κατάθεσης για τον " + selectedAccount.getAccountNumber() + ":");
        if (amountString == null) return;
        try {
            double amount = Double.parseDouble(amountString);
            if (amount <= 0) {
                view.showError("Το ποσό πρέπει να είναι θετικό.");
                return;
            }
            boolean success = bankingService.makeDeposit(selectedAccount, amount, "Κατάθεση από GUI");
            if (success) {
                view.showMessage("Η κατάθεση ολοκληρώθηκε.");
                refreshAllData();
            } else {
                view.showError("Η κατάθεση απέτυχε.");
            }
        } catch (NumberFormatException e) {
            view.showError("Μη έγκυρο ποσό.");
        }
    }

    public void handleWithdrawal(Account selectedAccount) {
        String amountString = view.askForInput("Ποσό ανάληψης από τον " + selectedAccount.getAccountNumber() + ":");
        if (amountString == null) return;
        try {
            double amount = Double.parseDouble(amountString);
            boolean success = bankingService.makeWithdrawal(selectedAccount, amount, "Ανάληψη από GUI");
            if (success) {
                view.showMessage("Η ανάληψη ολοκληρώθηκε.");
                refreshAllData();
            } else {
                view.showError("Η ανάληψη απέτυχε (Πιθανώς ανεπαρκές υπόλοιπο).");
            }
        } catch (NumberFormatException e) {
            view.showError("Μη έγκυρο ποσό.");
        }
    }

    // --- ΔΙΟΡΘΩΜΕΝΟΣ HANDLER (ΜΕ ΤΗ ΣΩΣΤΗ ΛΟΓΙΚΗ ΦΙΛΤΡΑΡΙΣΜΑΤΟΣ) ---
    public void handleSimpleTransfer(Account sourceAccount) {
        // 1. Ο Controller παίρνει ΟΛΟΥΣ τους λογαριασμούς
        List<Account> allAccounts = bankingService.getAccountsForCurrentUser();

        // 2. Ο Controller ΦΙΛΤΡΑΡΕΙ τη λίστα (όπως ζήτησες)
        List<Account> destinationOptions = allAccounts.stream()
                .filter(acc -> !acc.getAccountNumber().equals(sourceAccount.getAccountNumber()))
                .collect(Collectors.toList());

        // 3. Ο Controller δίνει εντολή στο View να ρωτήσει με τη *φιλτραρισμένη* λίστα
        Account destAccount = view.showAccountSelectionDialog(destinationOptions, "Επιλέξτε Λογαριασμό Πίστωσης");
        if (destAccount == null) return; // Ο χρήστης πάτησε Cancel

        String amountString = view.askForInput("Ποσό μεταφοράς:");
        if (amountString == null) return;

        try {
            double amount = Double.parseDouble(amountString);
            boolean success = bankingService.makeSimpleTransfer(sourceAccount, destAccount, amount, "Μεταφορά από GUI");
            if (success) {
                view.showMessage("Η μεταφορά ολοκληρώθηκε.");
                refreshAllData();
            } else {
                view.showError("Η μεταφορά απέτυχε (Πιθανώς ανεπαρκές υπόλοιπο).");
            }
        } catch (NumberFormatException e) {
            view.showError("Μη έγκυρο ποσό.");
        }
    }

    public void handleInterbankTransfer(Account sourceAccount) {
        String externalIban = view.askForInput("IBAN Παραλήπτη (π.χ. GR... ή DE...):");
        if (externalIban == null || externalIban.trim().isEmpty()) return;

        String amountString = view.askForInput("Ποσό:");
        if (amountString == null) return;

        try {
            double amount = Double.parseDouble(amountString);
            if (!view.askForConfirmation(String.format("Προμήθεια: 1.50 EUR. Συνολική χρέωση: %.2f EUR. Επιβεβαίωση;", amount + 1.50))) {
                return;
            }

            boolean success = bankingService.makeInterbankTransfer(sourceAccount, externalIban, amount, "Έμβασμα από GUI");
            if (success) {
                view.showMessage("Το έμβασμα εκτελέστηκε! (Θα δείτε 2 κινήσεις)");
                refreshAllData();
            } else {
                view.showError("Το έμβασμα απέτυχε (Πιθανώς ανεπαρκές υπόλοιπο).");
            }
        } catch (NumberFormatException e) {
            view.showError("Μη έγκυρο ποσό.");
        }
    }

    public void handlePayBill(Bill selectedBill, Account selectedAccount) {
        boolean confirmed = view.askForConfirmation(
                String.format("Πληρωμή %.2f EUR για %s; (Προμήθεια: 0.50 EUR)",
                        selectedBill.getAmount(), selectedBill.getBillId())
        );
        if (!confirmed) return;

        boolean success = bankingService.payBill(selectedBill, selectedAccount);
        if (success) {
            view.showMessage("Η πληρωμή ολοκληρώθηκε. (Θα δείτε 2 κινήσεις)");
            refreshAllData();
            refreshPersonData();
        } else {
            view.showError("Η πληρωμή απέτυχε (Πιθανώς ανεπαρκές υπόλοιπο).");
        }
    }

    public void handleCreateNewAccount() {
        // Έλεγχος αν είναι Person (μόνο αυτοί μπορούν να φτιάξουν PersonalAccount)
        if (!(bankingService.getCurrentUser() instanceof Person)) {
            view.showError("Αυτή η λειτουργία είναι μόνο για Πελάτες.");
            return;
        }

        String balanceString = view.askForInput("Αρχική Κατάθεση:");
        if (balanceString == null) return;

        try {
            double initialBalance = Double.parseDouble(balanceString);
            bankingService.createNewPersonalAccount((Person) bankingService.getCurrentUser(), initialBalance);
            view.showMessage("Ο νέος λογαριασμός δημιουργήθηκε!");
            refreshAllData();
        } catch (NumberFormatException e) {
            view.showError("Μη έγκυρο ποσό.");
        }
    }

    public void handleCreateBill() {
        String payerIban = view.askForInput("IBAN Πελάτη (π.χ. PTUC...):");
        if (payerIban == null) return;
        String amountStr = view.askForInput("Ποσό:");
        if (amountStr == null) return;
        String dueDateStr = view.askForInput("Ημερομηνία Λήξης (YYYY-MM-DD):");
        if (dueDateStr == null) return;

        try {
            double amount = Double.parseDouble(amountStr);
            Bill newBill = bankingService.createNewBill(amount, payerIban, dueDateStr);
            if (newBill != null) {
                view.showMessage("Ο λογαριασμός " + newBill.getBillId() + " εκδόθηκε.");
            } else {
                view.showError("Η έκδοση απέτυχε.");
            }
        } catch (Exception e) {
            view.showError("Λάθος δεδομένα: " + e.getMessage());
        }
    }

    // --- ΔΙΟΡΘΩΜΕΝΟΣ HANDLER (ΜΕ ΤΗ ΣΩΣΤΗ ΛΟΓΙΚΗ ΦΙΛΤΡΑΡΙΣΜΑΤΟΣ) ---
    public void handleCreateStandingOrder(Account sourceAccount) {
        List<Account> allAccounts = bankingService.getAccountsForCurrentUser();
        List<Account> destinationOptions = allAccounts.stream()
                .filter(acc -> !acc.getAccountNumber().equals(sourceAccount.getAccountNumber()))
                .collect(Collectors.toList());

        Account destAccount = view.showAccountSelectionDialog(destinationOptions, "Επιλέξτε Λογαριασμό Πίστωσης (Εντός Τράπεζας)");
        if (destAccount == null) return;

        String amountStr = view.askForInput("Ποσό:");
        if (amountStr == null) return;
        String desc = view.askForInput("Περιγραφή:");
        if (desc == null) return;
        String dateStr = view.askForInput("Ημερομηνία 1ης Εκτέλεσης (YYYY-MM-DD):");
        if (dateStr == null) return;
        String freqStr = view.askForInput("Συχνότητα (σε ημέρες, π.χ. 30):");
        if (freqStr == null) return;

        try {
            double amount = Double.parseDouble(amountStr);
            LocalDate startDate = LocalDate.parse(dateStr);
            int freqDays = Integer.parseInt(freqStr);

            bankingService.createNewStandingOrder(sourceAccount, destAccount, amount, desc, startDate, freqDays);
            view.showMessage("Η πάγια εντολή δημιουργήθηκε επιτυχώς!");
            // Δεν χρειάζεται refresh, η εντολή θα τρέξει με την προσομοίωση
        } catch (Exception e) {
            view.showError("Λάθος δεδομένα: " + e.getMessage());
        }
    }


    // --- ΒΟΗΘΗΤΙΚΕΣ ΜΕΘΟΔΟΙ ΑΝΑΝΕΩΣΗΣ ---

    private void refreshAllData() {
        List<Account> accounts = bankingService.getAccountsForCurrentUser();
        view.displayAccounts(accounts);
        view.displayStatements(new ArrayList<>()); // Καθάρισμα
    }

    private void refreshPersonData() {
        if (!(bankingService.getCurrentUser() instanceof Person)) return;
        List<Bill> bills = bankingService.getUnpaidBillsForCurrentUser();
        view.displayUnpaidBills(bills);
    }
}