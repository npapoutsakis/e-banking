package ebanking.model.accounts;

import ebanking.model.statement.Statement;
import ebanking.model.users.User;

import java.util.ArrayList;
import java.util.List;

public abstract class Account {
    protected String accountNumber;
    protected User owner;
    protected double balance;
    private final List<Statement> statements;

    public Account(String accountNumber, User owner, double initialBalance) {
        this.owner = owner;
        this.balance = initialBalance;
        this.accountNumber = accountNumber;
        this.statements = new ArrayList<>();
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

}
