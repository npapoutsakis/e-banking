package ebanking.model.transactions;

import ebanking.model.accounts.Account;
import ebanking.model.statement.Statement;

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
    public double getFee() {
        return 0.0;
    }
    @Override
    public boolean execute() {
        boolean result = this.source.removeBalance(this.amount);
        if (result) {
            Statement statement = new Statement(
                this.getDate(),
                this.getTime(),
                this.getDescription(),
                -this.getAmount(),
                this.source.getBalance()
            );
            this.source.addStatement(statement);
            return true;
        }
        return false;
    }
}
