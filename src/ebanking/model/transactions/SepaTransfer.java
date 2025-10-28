package ebanking.model.transactions;

// Concrete Implementor of Bridge Pattern
public class SepaTransfer implements TransferGateway {
    @Override
    public boolean transfer(String externalIban, double amount, String description) {
        System.out.println("SEPA Transfer of " + amount + " to " + externalIban + " with description: " + description);
        return true;
    }
}
