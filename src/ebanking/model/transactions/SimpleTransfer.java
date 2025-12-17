package ebanking.model.transactions;

import ebanking.model.accounts.Account;
import ebanking.model.statement.Statement;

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
    public double getFee() {
        return 0.10;
    }

    @Override
    public boolean execute() {
        // Check if source has sufficient funds (amount + fee)
        if (this.source.getBalance() < this.amount + this.getFee()) {
            return false;
        }
        
        boolean result = this.source.removeBalance(this.amount + this.getFee());
        if (result) {
            this.source.addStatement(new Statement(
                this.getDate(),
                this.getTime(),
                this.getDescription() + " With Fee: " + this.getFee() + "€",
                -this.getAmount() - this.getFee(),   
                this.source.getBalance()
            ));

            this.destination.addBalance(this.amount);
            this.destination.addStatement(new Statement(
                this.getDate(),
                this.getTime(),
                this.getDescription(),
                this.getAmount(),
                this.destination.getBalance()
            ));
            return true;
        }
        return false;
    }
}
