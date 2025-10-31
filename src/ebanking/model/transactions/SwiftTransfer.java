package ebanking.model.transactions;

// Concrete Implementor of Bridge Pattern
public class SwiftTransfer implements TransferGateway {
    @Override
    public boolean transfer(String externalIban, double amount, String description) {
        System.out.println("Executing SWIFT transfer of " + amount + " to " + externalIban + " with description: " + description);
        return true;
    }
}
