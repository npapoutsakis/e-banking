package ebanking.view.cli;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.statement.Statement;
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Αυτή είναι η "χαζή" κλάση View (V) για το CLI.
 * Η δουλειά της είναι ΜΟΝΟ να τυπώνει και να διαβάζει.
 * Δεν ξέρει τίποτα για το BankingService.
 */
public class MainMenuViewCLI {

    private final Scanner scanner;

    public MainMenuViewCLI() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Τυπώνει το κυρίως μενού και επιστρέφει την επιλογή του χρήστη.
     */
    public String showMainMenu(User currentUser) {
        System.out.println("\n--- ΚΥΡΙΩΣ ΜΕΝΟΥ (Χρήστης: " + currentUser.getUsername() + ") ---");
        System.out.println("1. Προβολή Λογαριασμών & Κινήσεων");
        System.out.println("2. Κατάθεση");
        System.out.println("3. Ανάληψη");
        System.out.println("4. Μεταφορά Εντός Τράπεζας");
        System.out.println("5. Έμβασμα (Σε άλλη τράπεζα)");

        // Δείχνει διαφορετικές επιλογές ανάλογα με τον τύπο χρήστη
        if (currentUser instanceof Person) {
            System.out.println("P1. Πληρωμή Λογαριασμού");
            System.out.println("P2. Δημιουργία Πάγιας Εντολής");
            System.out.println("P3. Άνοιγμα Νέου Λογαριασμού");
        }
        else if (currentUser instanceof Business) {
            System.out.println("B1. Ανάρτηση Νέου Λογαριασμού (Bill)");
        }

        System.out.println("--- (Σύστημα) ---");
        System.out.println("S1. Προσομοίωση Χρόνου");
        System.out.println("9. Logout");
        System.out.println("0. Έξοδος");
        System.out.print("Επιλογή: ");

        return scanner.nextLine().toUpperCase();
    }

    // --- Βοηθητικές Μέθοδοι Εμφάνισης (Display) ---

        public void showAccounts(List<Account> accounts) {
        System.out.println("\n--- Οι Λογαριασμοί σας ---");
        if (accounts.isEmpty()) {
            System.out.println("Δεν βρέθηκαν λογαριασμοί.");
        }
        for (Account acc : accounts) {
            System.out.printf("  > IBAN: %s | Υπόλοιπο: %.2f EUR\n", acc.getAccountNumber(), acc.getBalance());
        }
    }

    public void showStatements(List<Statement> statements) {
        System.out.println("\n--- Κινήσεις Λογαριασμού ---");
        if (statements.isEmpty()) {
            System.out.println("(Δεν υπάρχουν κινήσεις)");
        }
        for (Statement s : statements) {
            System.out.printf("  > %s | %-30s | %10.2f EUR | Υπόλοιπο: %.2f EUR\n",
                    s.getDate(), s.getDescription(), s.getAmount(), s.getBalanceAfter());
        }
    }

    public void showUnpaidBills(List<Bill> bills) {
        System.out.println("Ανεξόφλητοι Λογαριασμοί:");
        if (bills.isEmpty()) {
            System.out.println("(Δεν βρέθηκαν)");
            return;
        }
        for (int i = 0; i < bills.size(); i++) {
            Bill b = bills.get(i);
            System.out.printf("  %d. [%s] %s (%.2f EUR) από %s\n",
                    (i + 1), b.getBillId(), b.getDueDate(), b.getAmount(), b.getIssuer().getBusinessName());
        }
    }

    // --- Βοηθητικές Μέθοδοι Εισόδου (Input) ---

    public String ask(String prompt) {
        System.out.print(prompt + " ");
        return scanner.nextLine();
    }

    public double askForDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt + " ");
                double amount = Double.parseDouble(scanner.nextLine());
                if (amount <= 0) {
                    System.out.println("! Το ποσό πρέπει να είναι θετικό.");
                } else {
                    return amount;
                }
            } catch (NumberFormatException e) {
                System.out.println("! Άκυρος αριθμός.");
            }
        }
    }

    public LocalDate askForDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt + " (YYYY-MM-DD): ");
                return LocalDate.parse(scanner.nextLine());
            } catch (Exception e) {
                System.out.println("! Άκυρη μορφή ημερομηνίας.");
            }
        }
    }

    public int askForChoice(String prompt, int maxChoice) {
        while (true) {
            try {
                System.out.print(prompt + " (1-" + maxChoice + "): ");
                int choice = Integer.parseInt(scanner.nextLine());
                if (choice >= 1 && choice <= maxChoice) {
                    return choice - 1; // Επιστρέφει 0-based index
                } else {
                    System.out.println("! Επιλογή εκτός ορίων.");
                }
            } catch (NumberFormatException e) {
                System.out.println("! Άκυρος αριθμός.");
            }
        }
    }



    public boolean askForConfirmation(String prompt) {
        System.out.print(prompt + " (Y/N): ");
        return scanner.nextLine().equalsIgnoreCase("Y");
    }

    // --- Βοηθητικές Μέθοδοι Εξόδου (Output) ---

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showError(String error) {
        System.out.println("! " + error);
    }

    public void showWelcome() {
        System.out.println("--- Καλώς ήρθατε στην Bank of TUC (CLI Mode) ---");
    }

    public void showGoodbye() {
        System.out.println("Έχετε αποσυνδεθεί.");
    }
}