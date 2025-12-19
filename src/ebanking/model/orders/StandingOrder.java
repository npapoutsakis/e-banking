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
/*
    TODO: Should apply builder pattern!!!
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

        // All order types now follow scheduled execution based on frequency and execution day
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
            
            // For bill payments, null transaction means no bills to pay (not an error)
            if (transaction == null && this.orderType == OrderType.BILL_PAYMENT) {
                // Move to next execution date and continue
                updateNextExecutionDate();
                return 0;
            }
            
            if (transaction == null) {
                System.out.println("    Order " + this.orderId + " FAILED (invalid accounts) - Cancelled");
                this.cancelOrder();
                return 0;
            }
            
            boolean success = transaction.execute();
            if (success) {
                // Apply standing order fee based on order type
                double orderFee = 0.0;
                if (this.orderType == OrderType.BILL_PAYMENT) {
                    orderFee = 0.30;
                } else if (this.orderType == OrderType.SIMPLE_TRANSFER) {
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
                    sourceAccount.addStatement(new Statement(
                        currentDate.toString(), 
                        java.time.LocalTime.now().toString(), 
                        "Standing Order Fee", 
                        -orderFee, 
                        sourceAccount.getBalance()
                    ));
                }
                
                String amountStr = (this.orderType == OrderType.BILL_PAYMENT) ? 
                    "bill payment" : String.format("€%.2f", this.amount);
                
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
                // On execution day, check for unpaid bills and pay one
                transaction = findAndPayNextBill(sourceAccount, currentDate);
                if (transaction == null) {
                    // No bills to pay - this is normal, continue to next scheduled date
                    System.out.println("    Order " + this.orderId + " executed but no bills to pay | Next: " + calculateNextDate());
                }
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
     * Find and pay the next unpaid bill matching the rfCode
     * If rfCode is specified, only pay bills with matching rfCode
     * Otherwise, use destinationIdentifier (business user ID)
     */
    private Transaction findAndPayNextBill(Account sourceAccount, LocalDate currentDate) {
        BillDAO billDAO = BillDAO.getInstance();
        List<Bill> allBills = billDAO.getEntities();
        
        // Find unpaid bills that have been issued (issue date <= current date)
        Bill nextBill = null;
        for (Bill bill : allBills) {
            // Skip bills that haven't been issued yet
            boolean isOverdue = false;
            try {
                LocalDate issueDate = LocalDate.parse(bill.getIssueDate());
                if (currentDate.isBefore(issueDate)) {
                    continue; // Bill not issued yet
                }
                
                // Check if bill is overdue (for logging purposes)
                LocalDate dueDate = LocalDate.parse(bill.getDueDate());
                isOverdue = currentDate.isAfter(dueDate);
                
            } catch (Exception e) {
                continue; // Invalid date format
            }
            
            // If rfCode is specified, match by rfCode and payer
            if (this.rfCode != null && !this.rfCode.isEmpty()) {
                if (bill.getRfCode() != null && bill.getRfCode().equals(this.rfCode) &&
                    bill.getPayerUserId().equals(this.owner.getUserId()) &&
                    !bill.isPaid()) {
                    // Check if bill amount is within max allowed amount
                    if (bill.getAmount() <= this.maxAmount) {
                        nextBill = bill;
                        // Log if paying overdue bill
                        if (isOverdue) {
                            System.out.println("    Paying OVERDUE bill " + bill.getBillId() + 
                                             " (was due: " + bill.getDueDate() + ")");
                        }
                        break;
                    } else {
                        System.out.println("    Bill " + bill.getBillId() + " exceeds max amount (€" + 
                                         String.format("%.2f", bill.getAmount()) + " > €" + 
                                         String.format("%.2f", this.maxAmount) + ")");
                        continue; // Skip this bill, check next one
                    }
                }
            } else {
                // Fallback: match by business issuer
                if (bill.getIssuer().getUserId().equals(this.destinationIdentifier) &&
                    bill.getPayerUserId().equals(this.owner.getUserId()) &&
                    !bill.isPaid()) {
                    if (bill.getAmount() <= this.maxAmount) {
                        nextBill = bill;
                        // Log if paying overdue bill
                        if (isOverdue) {
                            System.out.println("    Paying OVERDUE bill " + bill.getBillId() + 
                                             " (was due: " + bill.getDueDate() + ")");
                        }
                        break;
                    }
                }
            }
        }
        
        if (nextBill == null) {
            // No unpaid bills - this is normal, don't log anything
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
            System.out.println("Business account not found");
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
                System.out.println("    [PAID] Bill " + nextBill.getBillId() + " (€" + 
                                 String.format("%.2f", nextBill.getAmount()) + ")");
                nextBill.setPaid(true);
                this.lastExecutionDate = currentDate;
                billDAO.save();
                return transaction;
            } 
            else {
                System.out.println("    Failed to pay bill " + nextBill.getBillId() + " (insufficient funds or error)");
                return null;
            }
        }
        return null;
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