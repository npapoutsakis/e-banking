package ebanking.model.transactions;

import java.time.LocalDate;

public abstract class Transaction {
    protected double amount;
    protected String date;
    protected String description;

    public Transaction(double amount, String description) {
        this.amount = amount;
        this.description = description;
        this.date = LocalDate.now().toString();
    }

    public double getAmount() {
        return this.amount;
    }
    public String getDate() {
        return this.date;
    }
    public String getDescription() {
        return this.description;
    }

    // Abstract method to execute the transaction
    public abstract boolean execute();
}
