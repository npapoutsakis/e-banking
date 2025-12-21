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
import java.time.format.DateTimeFormatter;
import java.util.List;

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

    public StandingOrder(StandingOrderBuilder builder) {
        this.orderId = builder.orderId;
        this.rfCode = builder.rfCode;
        this.friendlyName = builder.friendlyName;
        this.orderType = builder.orderType;
        this.owner = builder.owner;
        this.sourceAccountNumber = builder.sourceAccountNumber;
        this.destinationIdentifier = builder.destinationIdentifier;
        this.amount = builder.amount;
        this.maxAmount = builder.maxAmount > 0 ? builder.maxAmount : builder.amount;
        this.description = builder.description;
        this.startDate = builder.startDate;
        this.frequencyInMonths = builder.frequencyInMonths;
        this.executionDay = builder.executionDay;
        this.endDate = builder.endDate;
        this.nextExecutionDate = calculateNextExecutionDate(builder.startDate, builder.executionDay);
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

    public void cancelOrder() {
        this.isActive = false;
    }

    // Methods
    // Returns: 0 if nothing executed, 1 if bill paid or transfer executed
    public int checkAndExecute(LocalDate currentDate) throws Exception {

        if (!this.isActive) {
            return 0;
        }
        
        // check if order has expired (past end date)
        if (this.endDate != null && currentDate.isAfter(this.endDate)) {
            System.out.println("  → Order " + this.orderId + " completed (end date reached)");
            this.cancelOrder();
            return 0;
        }

        // we check to see if the order is a bill payment
        // if it is we check by rfcode for any new bills to pay
        if (this.orderType == OrderType.BILL_PAYMENT) {
            if (currentDate.isBefore(this.startDate)) {
                return 0;
            }
            return checkAndPayBills(currentDate);
        }
        

        // For SIMPLE_TRANSFER and INTERBANK_TRANSFER orders
        if (currentDate.isEqual(this.nextExecutionDate)) {
            // Get source account first
            AccountDAO accountDAO = AccountDAO.getInstance();
            Account sourceAccount = accountDAO.getEntity(this.sourceAccountNumber);
            
            if (sourceAccount == null) {
                System.out.println("  → Order " + this.orderId + " FAILED (source account not found) - Cancelled");
                this.cancelOrder();
                return 0;
            }
            
            // Create fresh transaction based on order type
            Transaction transaction = null;
            if (this.orderType == OrderType.SIMPLE_TRANSFER) {
                Account destinationAccount = accountDAO.getEntity(this.destinationIdentifier);
                if (destinationAccount != null) {
                    transaction = TransactionFactory.createTransfer(sourceAccount, destinationAccount, amount, description);
                } else {
                    System.out.println("  → Order " + this.orderId + " FAILED (destination account not found) - Cancelled");
                    this.cancelOrder();
                    return 0;
                }
            }
            else if (this.orderType == OrderType.INTERBANK_TRANSFER) {
                transaction = TransactionFactory.createInterBankTransfer(sourceAccount, destinationIdentifier, amount, description);
            }
            
            boolean success = transaction.execute();
            if (success) {
                System.out.println("  → Order " + this.orderId + " executed: " + String.format("€%.2f", this.amount) + " | Next: " + calculateNextDate());
                // Update last and next execution dates
                this.lastExecutionDate = this.nextExecutionDate;
                this.nextExecutionDate = this.nextExecutionDate.plusMonths(this.frequencyInMonths);
                this.nextExecutionDate = adjustToExecutionDay(this.nextExecutionDate, this.executionDay);
                accountDAO.save();
                return 1;
            } 
            else {
                System.out.println("  → Order " + this.orderId + " FAILED (transaction execution failed) - Cancelled");
                return 0;
            }
        }
        return 0;
    }
    
    /**
     * Check daily for new bills to pay (for BILL_PAYMENT orders)
     * Returns 0 if no bills paid, or number of bills paid
     */
    private int checkAndPayBills(LocalDate currentDate) throws Exception {
        AccountDAO accountDAO = AccountDAO.getInstance();
        Account sourceAccount = accountDAO.getEntity(this.sourceAccountNumber);
        
        if (sourceAccount == null) {
            System.out.println("  → Order " + this.orderId + " FAILED (source account not found) - Cancelled");
            this.cancelOrder();
            return 0;
        }
        
        // find and pay unpaid bills
        BillDAO billDAO = BillDAO.getInstance();
        List<Bill> allBills = billDAO.getEntities();

        int billsPaidToday = 0;
        
        // find unpaid bills that have been issued (issue date <= current date)
        for (Bill bill : allBills) {
            if (bill.isPaid()) {
                continue;
            }

            // skip bills that are not issued
            LocalDate issueDate = LocalDate.parse(bill.getIssueDate());
            if (currentDate.isBefore(issueDate)) {
                continue;
            }
            
            // check if bill was issued today (match the issue date)
            if (!currentDate.isEqual(issueDate)) {
                continue;
            }
            
            // Match by rfCode and payer
            if (this.rfCode != null && !this.rfCode.isEmpty()) {
                if (bill.getRfCode() != null && bill.getRfCode().equals(this.rfCode) &&
                    bill.getPayerUserId().equals(this.owner.getUserId())) {
                    
                    // check if bill amount is within max allowed amount
                    if (bill.getAmount() > this.maxAmount) {
                        System.out.println("    Bill " + bill.getBillId() + " exceeds max amount (€" +  String.format("%.2f", bill.getAmount()) + " > €" + String.format("%.2f", this.maxAmount) + ") - SKIPPED");
                        continue;
                    }
                    
                    // find the business account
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
                        // simulate som delay
                        Thread.sleep(100);
                        transaction.setTime(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                        
                        boolean success = transaction.execute();
                        if (success) {
                            bill.setPaid(true);
                            billsPaidToday++;
                            this.lastExecutionDate = currentDate;
                            System.out.println("  → Order " + this.orderId + " paid bill " + bill.getBillId() + " (€" + String.format("%.2f", bill.getAmount()) + " + fee €0.30)");
                        } 
                        else {
                            System.out.println("  → Order " + this.orderId + " FAILED to pay bill " +  bill.getBillId() + " (insufficient funds)");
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

    // calulates the next execution date
    private String calculateNextDate() {
        LocalDate next = this.nextExecutionDate.plusMonths(this.frequencyInMonths);
        next = adjustToExecutionDay(next, this.executionDay);
        return next.toString();
    }
    

    // Calculates the next execution date based on start date and execution day
    private LocalDate calculateNextExecutionDate(LocalDate startDate, int executionDay) {
        if (executionDay <= 0 || executionDay > 31) {
            return startDate;
        }
        
        LocalDate nextDate = startDate;
        // If start date is before or on execution day, execute this month
        if (startDate.getDayOfMonth() <= executionDay) {
            nextDate = startDate.withDayOfMonth(Math.min(executionDay, startDate.lengthOfMonth()));
        } 
        else {
            // Otherwise, execute next month
            nextDate = startDate.plusMonths(1);
            nextDate = nextDate.withDayOfMonth(Math.min(executionDay, nextDate.lengthOfMonth()));
        }
        return nextDate;
    }
    

    // Helper to handle 31 and 30 calendar days
    private LocalDate adjustToExecutionDay(LocalDate date, int executionDay) {
        int maxDayOfMonth = date.lengthOfMonth();
        int actualDay = Math.min(executionDay, maxDayOfMonth);
        return date.withDayOfMonth(actualDay);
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
                ", owner=" + owner.getUsername() +
                '}';
    }
}