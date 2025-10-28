package ebanking.model.transactions;

// Implementor of Bridge Pattern
public interface TransferGateway {
    boolean transfer(String externalIban, double amount, String description);
}
