package ebanking.model.transactions;

import ebanking.model.accounts.Account;
import ebanking.model.statement.Statement;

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
    public double getFee() {
        return 0.0;
    }

    @Override
    public boolean execute() {
        boolean result = this.target.addBalance(this.amount);
        if (result) {
            Statement statement = new Statement(
                this.getDate(),
                this.getTime(),
                this.getDescription(),
                this.getAmount(),
                this.target.getBalance()
            );
            this.target.addStatement(statement);
            return true;
        }
        return false;
    }

}
