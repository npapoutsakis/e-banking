package ebanking.model.accounts;

import ebanking.model.services.BankService;
import ebanking.model.statement.Statement;
import ebanking.model.transactions.Transaction;
import ebanking.model.transactions.TransactionFactory;
import ebanking.model.users.User;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public abstract class Account {
    protected String accountNumber;
    protected User owner;
    protected double balance;
    private final List<Statement> statements;
    private static final double ANNUAL_INTEREST_RATE = 0.10; // 10%
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    public Account(String accountNumber, User owner, double initialBalance) {
        this.owner = owner;
        this.balance = initialBalance;
        this.accountNumber = accountNumber;
        this.statements = new ArrayList<>();
        
        // Create opening balance statement if initial deposit is positive
        if (initialBalance > 0) {
            String date = BankService.getInstance().getSystemDate().toString();
            String time = LocalTime.now().format(TIME_FORMATTER);
            Statement openingStatement = new Statement(
                date,
                time,
                "Opening Balance",
                initialBalance,
                initialBalance
            );
            this.statements.add(openingStatement);
        }
    }

    // Getters and Setters
    public String getAccountNumber() {
        return this.accountNumber;
    }
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public User getOwner() {
        return this.owner;
    }
    public void setOwner(User owner) {
        this.owner = owner;
    }

    public double getBalance() {
        return this.balance;
    }
    public void setBalance(double balance) {
        this.balance = balance;
    }


    public void addStatement(Statement statement) {
        this.statements.add(statement);
    }

    public List<Statement> getStatements() {
        return (ArrayList<Statement>) this.statements;
    }

    // Methods
    public boolean addBalance(double amount) {
        if (amount > 0) {
            this.balance += amount;
            return true;
        }
        return false;
    }

    public boolean removeBalance(double amount) {
        if (amount > 0 && this.balance >= amount) {
            this.balance -= amount;
            return true;
        }
        return false;
    }

    /**
     * Υπολογίζει και εφαρμόζει τον ημερήσιο τόκο στον λογαριασμό.
     * Αυτή η μέθοδος καλείται από τον SimulationService.
     */
    public void applyInterest() {
        // 1. Υπολογισμός ημερήσιου τόκου
        // (Απλοποιημένος υπολογισμός, δεν λαμβάνει υπόψη σύνθετο τοκισμό)
        double dailyInterest = (this.balance * ANNUAL_INTEREST_RATE) / 365.0;

        // 2. Εκτέλεση μόνο αν το υπόλοιπο είναι θετικό και ο τόκος > 0
        if (this.balance > 0 && dailyInterest > 0) {

            // 3. Χρήση του Factory και του Command pattern
            // Δεν αλλάζουμε το balance απευθείας.
            // Δημιουργούμε μια συναλλαγή "Κατάθεσης Τόκου".
            Transaction interestDeposit = TransactionFactory.createDeposit(
                    this,
                    dailyInterest,
                    "Απόδοση Τόκων"
            );

            // 4. Η .execute() θα προσθέσει τα χρήματα ΚΑΙ
            // θα δημιουργήσει το Statement
            interestDeposit.execute();
        }
    }

    @Override
    public String toString() {
        return accountNumber + " (" + String.format("%.2f €", balance) + ")";
    }
}
