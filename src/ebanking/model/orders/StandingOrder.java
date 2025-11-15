package ebanking.model.orders;

import ebanking.model.enums.OrderType;
import ebanking.model.transactions.Transaction;
import ebanking.model.transactions.TransactionFactory;
import ebanking.model.accounts.Account;
import ebanking.model.dao.AccountDAO;
import ebanking.model.dao.BillDAO;
import ebanking.model.bill.Bill;
import ebanking.model.users.User;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class StandingOrder {
    private final String orderId;
    private final int frequencyInDays;
    private final LocalDate startDate;
    private final LocalDate endDate; // Optional: null means runs indefinitely
    private LocalDate nextExecutionDate;
    private boolean isActive;
    
    // Store transaction parameters instead of Transaction object
    private final OrderType orderType;
    private final String sourceAccountNumber;
    private final String destinationIdentifier; // IBAN for transfers, Business User ID for bill payments
    private final double amount; // Ignored for bill payments (uses actual bill amount)
    private final String description;
    private final User owner; // Owner of the standing order

    public StandingOrder(String orderId, OrderType orderType, User owner, 
                        String sourceAccountNumber, String destinationIdentifier, 
                        double amount, String description, 
                        LocalDate startDate, int frequencyInDays, LocalDate endDate) {
        this.orderId = orderId;
        this.orderType = orderType;
        this.owner = owner;
        this.sourceAccountNumber = sourceAccountNumber;
        this.destinationIdentifier = destinationIdentifier;
        this.amount = amount;
        this.description = description;
        this.startDate = startDate;
        this.frequencyInDays = frequencyInDays;
        this.endDate = endDate; // Can be null for indefinite orders
        this.nextExecutionDate = startDate;
        this.isActive = true;
    }
    
    // Backward compatibility constructor (no end date = runs forever)
    public StandingOrder(String orderId, OrderType orderType, User owner, 
                        String sourceAccountNumber, String destinationIdentifier, 
                        double amount, String description, 
                        LocalDate startDate, int frequencyInDays) {
        this(orderId, orderType, owner, sourceAccountNumber, destinationIdentifier, 
             amount, description, startDate, frequencyInDays, null);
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
    
    public LocalDate getEndDate() {
        return endDate;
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
        
        // Check if order has expired (past end date)
        if (this.endDate != null && currentDate.isAfter(this.endDate)) {
            System.out.println("    [COMPLETED] Order " + this.orderId + " completed (end date reached)");
            this.cancelOrder();
            return;
        }

        // Special handling for bill payments - check for unpaid bills
        if (this.orderType == OrderType.BILL_PAYMENT) {
            AccountDAO accountDAO = AccountDAO.getInstance();
            Account sourceAccount = accountDAO.getEntity(this.sourceAccountNumber);
            
            if (sourceAccount == null) {
                System.out.println("    ✗ Order " + this.orderId + " FAILED (source account not found) - Cancelled");
                this.cancelOrder();
                return;
            }
            
            // Try to pay bills - this handles execution internally
            Transaction transaction = findAndPayNextBill(sourceAccount, currentDate);
            
            // If a bill was paid, update next execution date
            if (transaction != null) {
                updateNextExecutionDate();
            }
            // If no bills found, just continue (don't cancel the order)
            return;
        }
        
        // For regular transfers, use scheduled execution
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
                // Auto-pay bills: Find unpaid bills from the business and pay them
                transaction = findAndPayNextBill(sourceAccount, currentDate);
                break;
        }
        
        // Set the transaction date and time to current simulation date
        if (transaction != null) {
            transaction.setDate(currentDate.toString());
            transaction.setTime(LocalTime.now().toString());
        }
        
        return transaction;
    }

    /**
     * Find and pay the next unpaid bill from the business specified in destinationIdentifier
     * destinationIdentifier stores the business user ID
     */
    private Transaction findAndPayNextBill(Account sourceAccount, LocalDate currentDate) {
        BillDAO billDAO = BillDAO.getInstance();
        List<Bill> allBills = billDAO.getEntities();
        
        // Find unpaid bills issued by the business to the standing order owner
        Bill nextBill = null;
        for (Bill bill : allBills) {
            if (bill.getIssuer().getUserId().equals(this.destinationIdentifier) &&
                bill.getPayerUserId().equals(this.owner.getUserId()) &&
                !bill.getIsPaid()) {
                nextBill = bill;
                break; // Pay the first unpaid bill found
            }
        }
        
        if (nextBill == null) {
            System.out.println("No unpaid bills from business " + this.destinationIdentifier);
            return null;
        }
        
        // Find the business account
        AccountDAO accountDAO = AccountDAO.getInstance();
        Account businessAccount = null;
        for (Account acc : accountDAO.getEntities()) {
            if (acc.getOwner().getUserId().equals(nextBill.getIssuer().getUserId())) {
                businessAccount = acc;
                break;
            }
        }
        
        if (businessAccount == null) {
            System.out.println("    ✗ Business account not found");
            return null;
        }
        
        // Create payment transaction for the bill
        Transaction transaction = TransactionFactory.createPayment(
            nextBill,
            sourceAccount,
            businessAccount,
            "Auto-pay: " + this.description
        );
        
        // If transaction executes successfully, mark bill as paid
        if (transaction != null) {
            boolean success = transaction.execute();
            if (success) {
                nextBill.setIsPaid(true);
                billDAO.save(); // Save the bill status
                System.out.println("    [PAID] Auto-paid bill " + nextBill.getBillId() + " (€" + 
                                 String.format("%.2f", nextBill.getAmount()) + ")");
                return transaction; // Return the executed transaction
            } else {
                System.out.println("    Failed to pay bill " + nextBill.getBillId() + 
                                 " (insufficient funds or error)");
                return null;
            }
        }
        
        return null;
    }

    private void updateNextExecutionDate() {
        this.nextExecutionDate = this.nextExecutionDate.plusDays(this.frequencyInDays);
    }

    public void cancelOrder() {
        this.isActive = false;
    }

}