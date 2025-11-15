package ebanking.model.transactions;

import ebanking.model.services.BankService;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public abstract class Transaction {
    protected double amount;
    protected String date;
    protected String time;
    protected String description;
    
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    public Transaction(double amount, String description) {
        this.amount = amount;
        this.description = description;
        this.date = BankService.getInstance().getSystemDate().toString();
        this.time = LocalTime.now().format(TIME_FORMATTER);
    }

    public double getAmount() {
        return this.amount;
    }
    public String getDate() {
        return this.date;
    }
    public void setDate(String date) {
        this.date = date;
    }
    public String getTime() {
        return this.time;
    }
    public void setTime(String time) {
        this.time = time;
    }
    public String getDateTime() {
        return this.date + " " + this.time;
    }
    public String getDescription() {
        return this.description;
    }

    // Abstract method to execute the transaction
    public abstract boolean execute();
}
