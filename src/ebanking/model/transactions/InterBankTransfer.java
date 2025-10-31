package ebanking.model.transactions;

import ebanking.model.accounts.Account;
import ebanking.model.statement.Statement;

// Concrete Command & Abstraction of Bridge Pattern
public class InterBankTransfer extends Transaction {
    private Account source;
    private String externalIban;

    // connect with implementor gateway
    private TransferGateway gateway;

    public InterBankTransfer(Account source, String externalIban, TransferGateway gateway, double amount, String description) {
        super(amount, description);
        this.source = source;
        this.externalIban = externalIban;
        this.gateway = gateway;
    }

    public Account getSource() {
        return this.source;
    }
    public void setSource(Account source) {
        this.source = source;
    }
    public String getExternalIban() {
        return this.externalIban;
    }
    public void setDestination(String externalIban) {
        this.externalIban = externalIban;
    }
    public void setExternalIban(String externalIban) {
        this.externalIban = externalIban;
    }
    public TransferGateway getGateway() {
        return this.gateway;
    }
    public void setGateway(TransferGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public boolean execute() {
        // we talk again about a transfer so if we want to send to an external account
        // 1. withdraw from source account
        // 2. use the gateway to transfer to external account
        // if the gateway succeeds return true
        boolean result = this.source.removeBalance(this.amount);
        if (result) {
            this.source.addStatement(new Statement(
                    this.getDate(),
                    this.getDescription(),
                    -this.getAmount(),
                    this.source.getBalance()
            ));

            // send transfer
            return this.gateway.transfer(this.externalIban, this.amount, this.description);
        }
        return false;
    }
}
