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
    public double getFee() {
        if (externalIban.startsWith("DU")) {
            return 1.2; 
        }
        else if (externalIban.startsWith("US")) {
            return 4.0; 
        }
        return 4.0;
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
        double total = this.amount + this.getFee();

        // check sufficient funds
        if (this.source.getBalance() < total) {
            System.err.println("InterBank Transfer Failed: No money (Need " + total + ")");
            return false;
        }

        // send via gateway
        boolean result = this.gateway.transfer(this.externalIban, this.amount, this.description);

        // json response from the api
        // {"status": "success", "transaction_id": "1234567890", "message": "Transfer completed successfully."}
        if (result) {
            // remove amount from source account
            this.source.removeBalance(this.amount + this.getFee());
            // add statement for that
            this.source.addStatement(new Statement(
                this.getDate(),
                this.getTime(),
                this.getDescription() + " With Fee: " + this.getFee() + "€",
                -this.getAmount() - this.getFee(),
                this.source.getBalance()
            ));
            return true;
        }
        System.out.println("InterBank Transfer Failed: Gateway transfer failed");
        return false;
    }
}
