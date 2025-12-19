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
    protected List<User> owners;
    protected double balance;
    protected double interestRate;
    protected double maintenanceFee;
    private final List<Statement> statements;

    public Account(String accountNumber, User owner, double initialBalance, double interestRate, double maintenanceFee) {
        this.owners = new ArrayList<>();
        this.owners.add(owner);
        this.balance = initialBalance;
        this.accountNumber = accountNumber;
        this.interestRate = interestRate;
        this.maintenanceFee = maintenanceFee;
        this.statements = new ArrayList<>();
        
        // Create opening balance statement if initial deposit is positive
        if (initialBalance > 0) {
            String date = BankService.getInstance().getSystemDate().toString();
            String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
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

    public List<User> getOwners() {
        return this.owners;
    }
    public void setOwners(List<User> owners) {
        this.owners = owners;
    }
    
    public void addOwner(User owner) {
        if (!this.owners.contains(owner)) {
            this.owners.add(owner);
        }
    }
    
    public void removeOwner(User owner) {
        this.owners.remove(owner);
    }
    
    public User getOwner() {
        return this.owners.isEmpty() ? null : this.owners.get(0);
    }

    public void setOwner(User owner) {
        if (this.owners.isEmpty()) {
            this.owners.add(owner);
        } else {
            this.owners.set(0, owner);
        }
    }

    public double getBalance() {
        return this.balance;
    }
    public void setBalance(double balance) {
        this.balance = balance;
    }
    
    public double getInterestRate() {
        return this.interestRate;
    }
    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
    }
    
    public double getMaintenanceFee() {
        return this.maintenanceFee;
    }
    public void setMaintenanceFee(double maintenanceFee) {
        this.maintenanceFee = maintenanceFee;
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

    public void applyInterest() {
        double dailyInterest = (this.balance * this.interestRate) / 365.0;
        if (this.balance > 0 && dailyInterest > 0) {
            Transaction interestDeposit = TransactionFactory.createDeposit(
                this,
                dailyInterest,
                "Interest Applied"
            );
            interestDeposit.execute();
        }
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber='" + accountNumber + '\'' +
                ", owners=" + owners +
                ", balance=" + balance +
                ", interestRate=" + interestRate +
                ", maintenanceFee=" + maintenanceFee +
                '}';
    }
}
