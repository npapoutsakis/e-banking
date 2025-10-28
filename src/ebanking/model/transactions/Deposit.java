package ebanking.model.transactions;

import ebanking.model.accounts.Account;

public class Deposit extends Transaction {
    private Account target;

    public Deposit(Account target, double amount, String description) {
        super(amount, description);
        this.target = target;
    }

    public Account getTarget() {
        return this.target;
    }
    public void setTarget(Account target) {
        this.target = target;
    }

    @Override
    public boolean execute() {
        boolean result = this.target.addBalance(this.amount);
        if (result) {
            System.out.println("Creating Statement for Deposit transaction...");
            // we have to create a statement
            // this.target.addStatement(new Statement(this.date, this.amount, "Deposit: " + this.description));
            return true;
        }
        return false;
    }

}
