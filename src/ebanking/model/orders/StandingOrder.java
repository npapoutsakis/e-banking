package ebanking.model.orders;

import ebanking.model.enums.OrderType;
import ebanking.model.transactions.Transaction;
import ebanking.model.transactions.TransactionFactory;
import ebanking.model.accounts.Account;
import ebanking.model.dao.AccountDAO;
import ebanking.model.users.User;
import java.time.LocalDate;

public class StandingOrder {
    private final String orderId;
    private final int frequencyInDays;
    private final LocalDate startDate;
    private LocalDate nextExecutionDate;
    private boolean isActive;
    
    // Store transaction parameters instead of Transaction object
    private final OrderType orderType;
    private final String sourceAccountNumber;
    private final String destinationIdentifier; // IBAN for transfers, Bill ID for payments
    private final double amount;
    private final String description;
    private final User owner; // Owner of the standing order

    public StandingOrder(String orderId, OrderType orderType, User owner, 
                        String sourceAccountNumber, String destinationIdentifier, 
                        double amount, String description, 
                        LocalDate startDate, int frequencyInDays) {
        this.orderId = orderId;
        this.orderType = orderType;
        this.owner = owner;
        this.sourceAccountNumber = sourceAccountNumber;
        this.destinationIdentifier = destinationIdentifier;
        this.amount = amount;
        this.description = description;
        this.startDate = startDate;
        this.frequencyInDays = frequencyInDays;
        this.nextExecutionDate = startDate;
        this.isActive = true;
    }

    // Getters
    public String getOrderId() {
        return orderId;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public User getOwner() {
        return owner;
    }

    public String getSourceAccountNumber() {
        return sourceAccountNumber;
    }

    public String getDestinationIdentifier() {
        return destinationIdentifier;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public int getFrequencyInDays() {
        return frequencyInDays;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getNextExecutionDate() {
        return nextExecutionDate;
    }

    public boolean isActive() {
        return isActive;
    }


    // Methods
    public void checkAndExecute(LocalDate currentDate) {

        if (!this.isActive) {
            return;
        }

        if (currentDate.isEqual(this.nextExecutionDate) || currentDate.isAfter(this.nextExecutionDate)) {
            // Create fresh transaction based on order type
            Transaction transaction = createTransaction(currentDate);
            
            if (transaction == null) {
                System.out.println("    ✗ Order " + this.orderId + " FAILED (invalid accounts) - Cancelled");
                this.cancelOrder();
                return;
            }
            
            boolean success = transaction.execute();
            if (success) {
                System.out.println("    → Order " + this.orderId + " executed: €" + 
                                 String.format("%.2f", this.amount) + " | Next: " + 
                                 this.nextExecutionDate.plusDays(this.frequencyInDays));
                updateNextExecutionDate();
            } else {
                System.out.println("    ✗ Order " + this.orderId + " FAILED - Cancelled");
                this.cancelOrder();
            }
        }
    }

    /**
     * Creates a fresh transaction based on order type
     */
    private Transaction createTransaction(LocalDate currentDate) {
        AccountDAO accountDAO = AccountDAO.getInstance();
        Account sourceAccount = accountDAO.getEntity(this.sourceAccountNumber);
        
        if (sourceAccount == null) {
            return null;
        }

        Transaction transaction = null;
        
        switch (this.orderType) {
            case SIMPLE_TRANSFER:
                Account destinationAccount = accountDAO.getEntity(this.destinationIdentifier);
                if (destinationAccount != null) {
                    transaction = TransactionFactory.createTransfer(
                        sourceAccount, destinationAccount, this.amount, this.description
                    );
                }
                break;
                
            case INTERBANK_TRANSFER:
                transaction = TransactionFactory.createInterBankTransfer(
                    sourceAccount, this.destinationIdentifier, this.amount, this.description
                );
                break;
                
            case BILL_PAYMENT:
                // For recurring bill payments, we don't use actual Bill objects
                // Instead, this represents a recurring payment to a business account
                Account businessAccount = accountDAO.getEntity(this.destinationIdentifier);
                if (businessAccount != null) {
                    transaction = TransactionFactory.createTransfer(
                        sourceAccount, businessAccount, this.amount, this.description
                    );
                }
                break;
        }
        
        // Set the transaction date and time to current simulation date
        if (transaction != null) {
            transaction.setDate(currentDate.toString());
            transaction.setTime("00:00:00"); // Standing orders execute at midnight during simulation
        }
        
        return transaction;
    }

    private void updateNextExecutionDate() {
        this.nextExecutionDate = this.nextExecutionDate.plusDays(this.frequencyInDays);
    }

    public void cancelOrder() {
        this.isActive = false;
    }

}