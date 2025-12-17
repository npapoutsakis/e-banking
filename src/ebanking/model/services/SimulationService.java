package ebanking.model.services;

import ebanking.model.accounts.Account;
import ebanking.model.orders.StandingOrder;
import java.time.LocalDate;
import java.util.List;

public class SimulationService {

    private BankService bankService;
    
    // Statistics
    private int totalInterestApplications;
    private int totalStandingOrdersExecuted;
    private int totalStandingOrdersFailed;
    private double totalInterestPaid;
    private int totalBillsIssued;
    private int totalBillsOverdue;
    
    public SimulationService() {
        resetStatistics();
    }
    
    public void setBankService(BankService bankService) {
        this.bankService = bankService;
    }
    
    private void resetStatistics() {
        this.totalInterestApplications = 0;
        this.totalStandingOrdersExecuted = 0;
        this.totalStandingOrdersFailed = 0;
        this.totalInterestPaid = 0.0;
        this.totalBillsIssued = 0;
        this.totalBillsOverdue = 0;
    }

    public void runSimulation(LocalDate startDate, int days) {
        
        if (days <= 0) {
            System.out.println("ERROR: Days to run must be greater than 0");
            return;
        }
        
        resetStatistics();
        
        this.bankService.setSystemDate(startDate);
        LocalDate currentDate = startDate;
        LocalDate endDate = startDate.plusDays(days);

        System.out.println("SIMULATION STARTED");
        System.out.println("\tStart Date: " + startDate);
        System.out.println("\tEnd Date:   " + endDate);
        System.out.println("\tDuration:   " + days + " days");
        System.out.println("\tAccounts:   " + this.bankService.getAccountDAO().getEntities().size());
        System.out.println("\tOrders:     " + this.bankService.getStandingOrderDAO().getEntities().stream().filter(o -> o.isActive()).count() + " active");

        for (int i = 0; i < days; i++) {
            int ordersExecuted = 0; 
            int ordersFailed = 0;
            int accountsWithInterest = 0;
            double dayInterestTotal = 0.0;
            int billsPaid = 0;
            int billsIssued = 0;
            int billsMarkedOverdue = 0;
            
            // Issue new bills if their issue date has arrived
            billsIssued = issueBillsForDate(currentDate);
            totalBillsIssued += billsIssued;
            
            // Mark bills as overdue if due date has passed without payment
            billsMarkedOverdue = markOverdueBills(currentDate);
            totalBillsOverdue += billsMarkedOverdue;

            // Process standing orders (includes bill payments via autopay)
            List<StandingOrder> allOrders = this.bankService.getStandingOrderDAO().getEntities();
            List<StandingOrder> activeOrders = allOrders.stream()
                    .filter(StandingOrder::isActive)
                    .toList();
            
            for (StandingOrder order : activeOrders) {
                boolean wasActive = order.isActive();
                boolean shouldExecute = currentDate.isEqual(order.getNextExecutionDate()) || currentDate.isAfter(order.getNextExecutionDate());
                
                // For bill payments, check daily for unpaid bills (ignore schedule)
                boolean isBillPayment = order.getOrderType() == ebanking.model.enums.OrderType.BILL_PAYMENT;
                
                int result = order.checkAndExecute(currentDate);
                
                if (isBillPayment && result > 0) {
                    // Bill was paid
                    billsPaid += result;
                    ordersExecuted++;
                    totalStandingOrdersExecuted++;
                } else if (!isBillPayment && shouldExecute) {
                    // Regular transfer executed
                    if (order.isActive()) {
                        ordersExecuted++;
                        totalStandingOrdersExecuted++;
                    } else if (wasActive && !order.isActive()) {
                        ordersFailed++;
                        totalStandingOrdersFailed++;
                    }
                }
            }

            List<Account> allAccounts = this.bankService.getAccountDAO().getEntities();
            for (Account acc : allAccounts) {
                double balanceBefore = acc.getBalance();
                acc.applyInterest();
                double balanceAfter = acc.getBalance();
                
                if (balanceAfter > balanceBefore) {
                    double interest = balanceAfter - balanceBefore;
                    dayInterestTotal += interest;
                    accountsWithInterest++;
                    totalInterestApplications++;
                    totalInterestPaid += interest;
                }
            }

            if (billsIssued > 0 || billsPaid > 0 || billsMarkedOverdue > 0 || ordersExecuted > 0 || ordersFailed > 0 || accountsWithInterest > 0) {
                StringBuilder summary = new StringBuilder();
                summary.append("Day ").append(String.format("%4d", (i + 1))).append("/").append(days)
                       .append(" | ").append(currentDate);
                
                if (billsIssued > 0) {
                    summary.append(" | Bills: ").append(billsIssued).append(" issued");
                }
                if (billsPaid > 0) {
                    summary.append(" | Paid: ").append(billsPaid);
                }
                if (billsMarkedOverdue > 0) {
                    summary.append(" | Overdue: ").append(billsMarkedOverdue);
                }
                if (ordersExecuted > 0 || ordersFailed > 0) {
                    summary.append(" | Orders: ").append(ordersExecuted);
                    if (ordersFailed > 0) {
                        summary.append(" (").append(ordersFailed).append(" failed)");
                    }
                }
                if (accountsWithInterest > 0) {
                    summary.append(" | Interest: ").append(accountsWithInterest)
                           .append(" accounts (€").append(String.format("%.2f", dayInterestTotal)).append(")");
                }
                
                System.out.println(summary.toString());
            }

            currentDate = currentDate.plusDays(1);
            bankService.setSystemDate(currentDate);
        }

        this.bankService.getAccountDAO().save();
        this.bankService.getStandingOrderDAO().save();
        this.bankService.getBillDAO().save();
        this.bankService.getUserDAO().save();
        printSimulationSummary();
        return;
    }



    
    private void printSimulationSummary() {
        List<Account> accounts = this.bankService.getAccountDAO().getEntities();
        double totalBalance = accounts.stream().mapToDouble(Account::getBalance).sum();
        System.out.println("SIMULATION SUMMARY");
        System.out.println();
        System.out.println("Bills:");
        System.out.println("  - Total issued:          " + totalBillsIssued);
        System.out.println("  - Total paid:            " + this.bankService.getBillDAO().getEntities().stream().filter(ebanking.model.bill.Bill::isPaid).count());
        System.out.println("  - Marked overdue:        " + totalBillsOverdue);
        System.out.println("  - Currently overdue:     " + this.bankService.getBillDAO().getEntities().stream().filter(ebanking.model.bill.Bill::isOverdue).count());
        System.out.println("  - Unpaid remaining:      " + this.bankService.getBillDAO().getEntities().stream().filter(b -> !b.isPaid()).count());
        System.out.println();
        System.out.println("Interest Calculation:");
        System.out.println("  - Total applications:    " + totalInterestApplications);
        System.out.println("  - Total interest paid:   " + String.format("%.2f", totalInterestPaid));
        System.out.println();
        System.out.println("Standing Orders:");
        System.out.println("  - Successfully executed: " + totalStandingOrdersExecuted);
        System.out.println("  - Failed/Cancelled:      " + totalStandingOrdersFailed);
        System.out.println("  - Active remaining:      " + this.bankService.getStandingOrderDAO().getEntities().stream().filter(StandingOrder::isActive).count());
        System.out.println();
        System.out.println("Account Status:");
        System.out.println("  - Total accounts:        " + accounts.size());
        System.out.println("  - Total balance:         " + String.format("%.2f", totalBalance));
        System.out.println();
        System.out.println("SIMULATION COMPLETED");
    }
    
    /**
     * Issues bills whose issue date matches the given date.
     * This simulates businesses creating new bills on scheduled dates.
     * Bills that have issue dates in the future are considered "templates" that 
     * become active when the simulation reaches their issue date.
     * @param currentDate The current simulation date
     * @return Number of bills issued
     */
    private int issueBillsForDate(LocalDate currentDate) {
        int count = 0;
        List<ebanking.model.bill.Bill> allBills = this.bankService.getBillDAO().getEntities();
        
        // Count bills whose issue date is today
        // These bills are now "active" and available for payment
        for (ebanking.model.bill.Bill bill : allBills) {
            String billIssueDate = bill.getIssueDate();
            if (billIssueDate != null && billIssueDate.equals(currentDate.toString())) {
                count++;
            }
        }
        
        return count;
    }
    
    /**
     * Marks bills as overdue if their due date has passed and they remain unpaid.
     * This tracks bills that were not paid by their due date.
     * @param currentDate The current simulation date
     * @return Number of bills marked as overdue
     */
    private int markOverdueBills(LocalDate currentDate) {
        int count = 0;
        List<ebanking.model.bill.Bill> allBills = this.bankService.getBillDAO().getEntities();
        
        for (ebanking.model.bill.Bill bill : allBills) {
            // Skip already paid bills
            if (bill.isPaid()) {
                continue;
            }
            
            // Skip bills already marked as overdue
            if (bill.isOverdue()) {
                continue;
            }
            
            // Check if bill's due date has passed
            try {
                LocalDate dueDate = LocalDate.parse(bill.getDueDate());
                LocalDate issueDate = LocalDate.parse(bill.getIssueDate());
                
                // Only check bills that have been issued
                if (currentDate.isBefore(issueDate)) {
                    continue;
                }
                
                // Mark as overdue if current date is after due date
                if (currentDate.isAfter(dueDate)) {
                    bill.setOverdue(true);
                    count++;
                    System.out.println("    [OVERDUE] Bill " + bill.getBillId() + 
                                     " (RF: " + bill.getRfCode() + ") - Due: " + dueDate + 
                                     " | Amount: €" + String.format("%.2f", bill.getAmount()));
                }
            } catch (Exception e) {
                // Invalid date format, skip this bill
                continue;
            }
        }
        
        return count;
    }
}