package ebanking.model.orders;

import ebanking.model.enums.OrderType;
import ebanking.model.statement.Statement;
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

/**
 * Represents a standing order for automatic recurring transactions.
 * Use StandingOrderBuilder for creating new instances.
 * 
 * Supports three types:
 * - SIMPLE_TRANSFER: Regular transfers between accounts
 * - INTERBANK_TRANSFER: Transfers to external accounts (SEPA/SWIFT)
 * - BILL_PAYMENT: Automatic bill payments by RF code
 */
public class StandingOrder {
    private final String orderId;
    private final String rfCode;
    private final String friendlyName;
    private final int frequencyInMonths;
    private final int executionDay;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private LocalDate nextExecutionDate;
    private LocalDate lastExecutionDate;
    private boolean isActive;

    private final OrderType orderType;
    private final String sourceAccountNumber;
    private final String destinationIdentifier;
    private final double amount;
    private final double maxAmount;
    private final String description;
    private final User owner;

    // Constructor for transfers (Simple/Interbank)
    public StandingOrder(String orderId, String friendlyName, OrderType orderType, User owner, 
                        String sourceAccountNumber, String destinationIdentifier, 
                        double amount, String description, 
                        LocalDate startDate, int frequencyInMonths, int executionDay, LocalDate endDate) {
        this.orderId = orderId;
        this.rfCode = null;
        this.friendlyName = friendlyName;
        this.orderType = orderType;
        this.owner = owner;
        this.sourceAccountNumber = sourceAccountNumber;
        this.destinationIdentifier = destinationIdentifier;
        this.amount = amount;
        this.maxAmount = amount;
        this.description = description;
        this.startDate = startDate;
        this.frequencyInMonths = frequencyInMonths;
        this.executionDay = executionDay;
        this.endDate = endDate;
        this.nextExecutionDate = calculateNextExecutionDate(startDate, executionDay);
        this.lastExecutionDate = null;
        this.isActive = true;
    }
    
    // Constructor for bill payments (checks daily but needs monthly frequency for display)
    public StandingOrder(String orderId, String rfCode, String friendlyName, OrderType orderType, User owner, 
                        String sourceAccountNumber, String destinationIdentifier, 
                        double amount, double maxAmount, String description, 
                        LocalDate startDate, int frequencyInMonths, int executionDay, LocalDate endDate) {
        this.orderId = orderId;
        this.rfCode = rfCode;
        this.friendlyName = friendlyName;
        this.orderType = orderType;
        this.owner = owner;
        this.sourceAccountNumber = sourceAccountNumber;
        this.destinationIdentifier = destinationIdentifier;
        this.amount = amount;
        this.maxAmount = maxAmount;
        this.description = description;
        this.startDate = startDate;
        this.frequencyInMonths = frequencyInMonths;
        this.executionDay = executionDay;
        this.endDate = endDate;
        this.nextExecutionDate = calculateNextExecutionDate(startDate, executionDay);
        this.lastExecutionDate = null;
        this.isActive = true;
    }

    // Getters
    public String getOrderId() {
        return orderId;
    }
    
    public String getRfCode() {
        return rfCode;
    }
    
    public String getFriendlyName() {
        return friendlyName;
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
    
    public double getMaxAmount() {
        return maxAmount;
    }

    public String getDescription() {
        return description;
    }
    
    public int getFrequencyInMonths() {
        return frequencyInMonths;
    }
    
    public int getExecutionDay() {
        return executionDay;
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
    
    public LocalDate getLastExecutionDate() {
        return lastExecutionDate;
    }

    public boolean isActive() {
        return isActive;
    }


    // Methods
    // Returns: 0 if nothing executed, 1 if bill paid or transfer executed
    public int checkAndExecute(LocalDate currentDate) {

        if (!this.isActive) {
            return 0;
        }
        
        // Check if order has expired (past end date)
        if (this.endDate != null && currentDate.isAfter(this.endDate)) {
            System.out.println("    [COMPLETED] Order " + this.orderId + " completed (end date reached)");
            this.cancelOrder();
            return 0;
        }

        // Bill payments check DAILY within the date range
        if (this.orderType == OrderType.BILL_PAYMENT) {
            // Check if we're within the active period
            if (currentDate.isBefore(this.startDate)) {
                return 0; // Not started yet
            }
            
            return checkAndPayBills(currentDate);
        }
        
        // Transfers follow scheduled execution based on frequency and execution day
        if (currentDate.isEqual(this.nextExecutionDate) || currentDate.isAfter(this.nextExecutionDate)) {
            
            // Get source account first
            AccountDAO accountDAO = AccountDAO.getInstance();
            Account sourceAccount = accountDAO.getEntity(this.sourceAccountNumber);
            
            if (sourceAccount == null) {
                System.out.println("    Order " + this.orderId + " FAILED (source account not found) - Cancelled");
                this.cancelOrder();
                return 0;
            }
            
            // Create fresh transaction based on order type
            Transaction transaction = createTransaction(currentDate, sourceAccount);
            
            if (transaction == null) {
                System.out.println("    Order " + this.orderId + " FAILED (invalid accounts) - Cancelled");
                this.cancelOrder();
                return 0;
            }
            
            boolean success = transaction.execute();
            if (success) {
                // Apply standing order fee based on order type
                // NOTE: Bill payments already include their fee in Payment.execute()
                // Only charge additional fee for transfers
                double orderFee = 0.0;
                if (this.orderType == OrderType.SIMPLE_TRANSFER) {
                    orderFee = 0.10;
                } else if (this.orderType == OrderType.INTERBANK_TRANSFER) {
                    if (this.destinationIdentifier != null) {
                        if (this.destinationIdentifier.startsWith("DU")) {
                            orderFee = 1.20;
                        } else if (this.destinationIdentifier.startsWith("US")) {
                            orderFee = 4.00;
                        } else {
                            orderFee = 1.20;
                        }
                    } else {
                        orderFee = 1.20;
                    }
                }
                
                // Deduct fee if applicable
                if (orderFee > 0) {
                    sourceAccount.removeBalance(orderFee);
                    try { Thread.sleep(100); } catch (InterruptedException e) { /* ignore */ }
                    sourceAccount.addStatement(new Statement(
                        currentDate.toString(), 
                        java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")), 
                        "Standing Order Fee", 
                        -orderFee, 
                        sourceAccount.getBalance()
                    ));
                }
                
                String amountStr = String.format("€%.2f", this.amount);
                
                System.out.println("    → Order " + this.orderId + " executed: " + amountStr + 
                                 (orderFee > 0 ? " + fee €" + String.format("%.2f", orderFee) : "") +
                                 " | Next: " + calculateNextDate());
                updateNextExecutionDate();
                accountDAO.save();
                return 1;
            } else {
                System.out.println("    Order " + this.orderId + " FAILED (transaction execution failed) - Cancelled");
                this.cancelOrder();
                return 0;
            }
        }
        return 0;
    }
    
    /**
     * Check daily for new bills to pay (for BILL_PAYMENT orders)
     * Returns 0 if no bills paid, or number of bills paid
     */
    private int checkAndPayBills(LocalDate currentDate) {
        AccountDAO accountDAO = AccountDAO.getInstance();
        Account sourceAccount = accountDAO.getEntity(this.sourceAccountNumber);
        
        if (sourceAccount == null) {
            System.out.println("    Order " + this.orderId + " FAILED (source account not found) - Cancelled");
            this.cancelOrder();
            return 0;
        }
        
        // Find and pay unpaid bills
        BillDAO billDAO = BillDAO.getInstance();
        List<Bill> allBills = billDAO.getEntities();
        
        int billsPaidToday = 0;
        
        // Find unpaid bills that have been issued (issue date <= current date)
        for (Bill bill : allBills) {
            // Skip paid bills
            if (bill.isPaid()) {
                continue;
            }
            
            // Skip bills that haven't been issued yet
            try {
                LocalDate issueDate = LocalDate.parse(bill.getIssueDate());
                if (currentDate.isBefore(issueDate)) {
                    continue; // Bill not issued yet
                }
                
                // Check if bill was issued today (match the issue date)
                if (!currentDate.isEqual(issueDate)) {
                    continue; // Only pay bills issued today
                }
                
            } catch (Exception e) {
                continue; // Invalid date format
            }
            
            // Match by rfCode and payer
            if (this.rfCode != null && !this.rfCode.isEmpty()) {
                if (bill.getRfCode() != null && bill.getRfCode().equals(this.rfCode) &&
                    bill.getPayerUserId().equals(this.owner.getUserId())) {
                    
                    // Check if bill amount is within max allowed amount
                    if (bill.getAmount() > this.maxAmount) {
                        System.out.println("    Bill " + bill.getBillId() + " exceeds max amount (€" + 
                                         String.format("%.2f", bill.getAmount()) + " > €" + 
                                         String.format("%.2f", this.maxAmount) + ") - SKIPPED");
                        continue;
                    }
                    
                    // Find the business account
                    Account businessAccount = null;
                    for (Account acc : accountDAO.getEntities()) {
                        if (acc.getOwner().getUserId().equals(bill.getIssuer().getUserId())) {
                            businessAccount = acc;
                            break;
                        }
                    }
                    
                    if (businessAccount == null) {
                        System.out.println("    Business account not found for bill " + bill.getBillId());
                        continue;
                    }
                    
                    // Create and execute payment transaction
                    Transaction transaction = TransactionFactory.createPayment(
                        bill,
                        sourceAccount,
                        businessAccount,
                        "Auto-pay via Standing Order: " + this.friendlyName
                    );
                    
                    if (transaction != null) {
                        transaction.setDate(currentDate.toString());
                        try { Thread.sleep(100); } catch (InterruptedException e) { /* ignore */ }
                        transaction.setTime(LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
                        
                        boolean success = transaction.execute();
                        if (success) {
                            bill.setPaid(true);
                            billsPaidToday++;
                            this.lastExecutionDate = currentDate;
                            
                            System.out.println("    → Order " + this.orderId + " paid bill " + 
                                             bill.getBillId() + " (€" + String.format("%.2f", bill.getAmount()) + 
                                             " + fee €0.30)");
                        } else {
                            System.out.println("    Order " + this.orderId + " FAILED to pay bill " + 
                                             bill.getBillId() + " (insufficient funds)");
                        }
                    }
                }
            }
        }
        
        if (billsPaidToday > 0) {
            billDAO.save();
            accountDAO.save();
        }
        
        return billsPaidToday;
    }
    
    private String calculateNextDate() {
        LocalDate next = this.nextExecutionDate.plusMonths(this.frequencyInMonths);
        next = adjustToExecutionDay(next, this.executionDay);
        return next.toString();
    }

    private Transaction createTransaction(LocalDate currentDate, Account sourceAccount) {
        Transaction transaction = null;
        switch (this.orderType) {
            case SIMPLE_TRANSFER:
                AccountDAO accountDAO = AccountDAO.getInstance();
                Account destinationAccount = accountDAO.getEntity(this.destinationIdentifier);
                if (destinationAccount != null) {
                    transaction = TransactionFactory.createTransfer(
                        sourceAccount, 
                        destinationAccount, 
                        this.amount, 
                        this.description
                    );
                }
                break;
            case INTERBANK_TRANSFER:
                transaction = TransactionFactory.createInterBankTransfer(
                    sourceAccount, 
                    this.destinationIdentifier, 
                    this.amount, 
                    this.description
                );
                break;
            case BILL_PAYMENT:
                // Bill payments are handled separately in checkAndPayBills()
                return null;
        }
        
        // Set the transaction date and time to current simulation date
        if (transaction != null) {
            transaction.setDate(currentDate.toString());
            try { Thread.sleep(100); } catch (InterruptedException e) { /* ignore */ }
            transaction.setTime(LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
        }
        
        return transaction;
    }



    private void updateNextExecutionDate() {
        // Monthly frequency with specific execution day
        this.nextExecutionDate = this.nextExecutionDate.plusMonths(this.frequencyInMonths);
        this.nextExecutionDate = adjustToExecutionDay(this.nextExecutionDate, this.executionDay);
    }
    
    /**
     * Calculate the next execution date based on start date and execution day
     */
    private LocalDate calculateNextExecutionDate(LocalDate startDate, int executionDay) {
        if (executionDay <= 0 || executionDay > 31) {
            return startDate;
        }
        
        LocalDate nextDate = startDate;
        // If start date is before or on execution day, execute this month
        if (startDate.getDayOfMonth() <= executionDay) {
            nextDate = startDate.withDayOfMonth(Math.min(executionDay, startDate.lengthOfMonth()));
        } else {
            // Otherwise, execute next month
            nextDate = startDate.plusMonths(1);
            nextDate = nextDate.withDayOfMonth(Math.min(executionDay, nextDate.lengthOfMonth()));
        }
        return nextDate;
    }
    
    /**
     * Adjust date to the specified execution day of month
     * Handles months with fewer days (e.g., day 31 in February becomes day 28/29)
     */
    private LocalDate adjustToExecutionDay(LocalDate date, int executionDay) {
        int maxDayOfMonth = date.lengthOfMonth();
        int actualDay = Math.min(executionDay, maxDayOfMonth);
        return date.withDayOfMonth(actualDay);
    }

    public void cancelOrder() {
        this.isActive = false;
    }


    @Override
    public String toString() {
        return "StandingOrder{" +
                "orderId='" + orderId + '\'' +
                ", rfCode='" + rfCode + '\'' +
                ", friendlyName='" + friendlyName + '\'' +
                ", frequencyInMonths=" + frequencyInMonths +
                ", executionDay=" + executionDay +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", nextExecutionDate=" + nextExecutionDate +
                ", lastExecutionDate=" + lastExecutionDate +
                ", isActive=" + isActive +
                ", orderType=" + orderType +
                ", sourceAccountNumber='" + sourceAccountNumber + '\'' +
                ", destinationIdentifier='" + destinationIdentifier + '\'' +
                ", amount=" + amount +
                ", maxAmount=" + maxAmount +
                ", description='" + description + '\'' +
                ", owner=" + owner.getUserId() +
                '}';
    }

    // public static void main(String[] args) {

        
        
        
    // }

}