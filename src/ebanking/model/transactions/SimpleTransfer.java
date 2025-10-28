package ebanking.model.transactions;

import ebanking.model.accounts.Account;

public class SimpleTransfer extends Transaction {
    private Account source;
    private Account destination;

    public SimpleTransfer(Account source, Account destination, double amount, String description) {
        super(amount, description);
        this.source = source;
        this.destination = destination;
    }

    public Account getSource() {
        return this.source;
    }
    public void setSource(Account source) {
        this.source = source;
    }
    public Account getDestination() {
        return this.destination;
    }
    public void setDestination(Account destination) {
        this.destination = destination;
    }

    @Override
    public boolean execute() {
        boolean result = this.source.removeBalance(this.amount);
        if (result) {
            this.destination.addBalance(this.amount);
            System.out.println("Creating Statement for Simple Transfer transaction...");
            // we have to create a statement for both accounts!!!!!
            return true;
        }
        return false;
    }
}
