package ebanking.model.transactions;

import ebanking.model.accounts.Account;
import ebanking.model.statement.Statement;

// Concrete Command & Abstraction of Bridge Pattern
public class InterBankTransfer extends Transaction {
    private Account source;
    private String externalIban;
    private static final double INTERBANK_FEE = 1.50; // 1.50 EUR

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
        // make sure we have a gateway
        if (this.gateway == null) {
            System.err.println("InterBank Transfer Failed: No gateway available");
            return false;
        }

        // Validate amount is positive
        if (this.amount <= 0) {
            System.err.println("InterBank Transfer Failed: Amount must be positive");
            return false;
        }
        
        // add extra fee
        double total = this.amount + INTERBANK_FEE;

        // check sufficient funds
        if (this.source.getBalance() < total) {
            System.err.println("InterBank Transfer Failed: No money (Need " + total + ")");
            return false;
        }

        // send via gateway
        boolean result = this.gateway.transfer(this.externalIban, this.amount, this.description);
        if (result) {
            // remove amount from source account
            this.source.removeBalance(this.amount);
            // add statement for that
            this.source.addStatement(new Statement(
                    this.getDate(),
                    this.getTime(),
                    this.getDescription(),
                    -this.getAmount(),
                    this.source.getBalance()
            ));

            this.source.removeBalance(INTERBANK_FEE);
            this.source.addStatement(new Statement(
                    this.getDate(),
                    this.getTime(),
                    "Προμήθεια Εμβάσματος",
                    -INTERBANK_FEE,
                    this.source.getBalance()
            ));
            return true;
        }
        return false;
    }
}
