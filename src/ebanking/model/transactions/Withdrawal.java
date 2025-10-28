package ebanking.model.transactions;

import ebanking.model.accounts.Account;

public class Withdrawal extends Transaction {
    private Account source;

    public Withdrawal(Account source, double amount, String description) {
        super(amount, description);
        this.source = source;
    }

    public Account getSource() {
        return source;
    }
    public void setSource(Account source) {
        this.source = source;
    }

    @Override
    public boolean execute() {
        boolean result = this.source.removeBalance(this.amount);
        if (result) {
            System.out.println("Creating Statement for Withdrawal transaction...");
            // we have to create a statement
            // this.source.addStatement(new Statement(this.date, -this.amount, "Withdrawal: " + this.description));
            return true;
        }
        return false;
    }
}
