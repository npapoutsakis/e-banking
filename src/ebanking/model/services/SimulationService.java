package ebanking.model.services;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.orders.StandingOrder;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SimulationService {
    private BankService bankService;
    
    // statistics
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
        System.out.println("\tOrders:     " + this.bankService.getStandingOrderDAO().getEntities().stream().filter(o -> o.isActive()).count() + " active");
        for (StandingOrder order : this.bankService.getStandingOrderDAO().getEntities()) {
            if (order.isActive()) {
                System.out.println("\t\tOrder ID: " + order.getOrderId() + " | Type: " + order.getOrderType() + " | Next Execution: " + order.getNextExecutionDate());
            }
        }

        for (int i = 0; i < days; i++) {
            int ordersExecuted = 0; 
            int ordersFailed = 0;
            int accountsWithInterest = 0;
            double dayInterestTotal = 0.0;
            int billsPaid = 0;
            int billsIssued = 0;
            int billsMarkedOverdue = 0;
            
            // issue new bills if their issue date has arrived
            billsIssued = issueBillsForDate(currentDate);
            totalBillsIssued += billsIssued;
            
            // Mark bills as overdue if due date has passed without payment
            billsMarkedOverdue = markOverdueBills(currentDate);
            totalBillsOverdue += billsMarkedOverdue;

            // Process standing orders (all types now follow scheduled execution)
            List<StandingOrder> allOrders = this.bankService.getStandingOrderDAO().getEntities();
            List<StandingOrder> activeOrders = new ArrayList<>();
            for (StandingOrder order : allOrders) {
                if (order.isActive()) {
                    activeOrders.add(order);
                }
            }
            
            for (StandingOrder order : activeOrders) {
                boolean wasActive = order.isActive();
                
                int result = 0;
                try {
                    result = order.checkAndExecute(currentDate);
                } catch (Exception e) {
                    System.out.println("    [ERROR] Executing Standing Order ID " + order.getOrderId() + ": " + e.getMessage());
                }
                
                if (result > 0) {
                    // Track bill payments separately (result = number of bills paid)
                    if (order.getOrderType() == ebanking.model.enums.OrderType.BILL_PAYMENT) {
                        billsPaid += result;
                        totalStandingOrdersExecuted += result;
                    } else {
                        // For transfers, result is always 1
                        ordersExecuted++;
                        totalStandingOrdersExecuted++;
                    }
                } 
                else if (wasActive && !order.isActive()) {
                    ordersFailed++;
                    totalStandingOrdersFailed++;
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
                summary.append("Day ").append(String.format("%4d", (i + 1))).append("/").append(days).append(" | ").append(currentDate);
                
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
                    summary.append(" | Interest: ").append(accountsWithInterest).append(" accounts (€").append(String.format("%.2f", dayInterestTotal)).append(")");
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

    // Print a summary of the simulation statistics
    private void printSimulationSummary() {
        System.out.println("SIMULATION SUMMARY");
        System.out.println();
        System.out.println("Bills:");
        System.out.println("  - Total issued:          " + totalBillsIssued);
        int billsPaid = 0;
        for (Bill bill : this.bankService.getBillDAO().getEntities()) {
            if (bill.isPaid()) {
                billsPaid++;
            }
        }
        System.out.println("  - Total paid:            " + billsPaid);
        System.out.println("  - Marked overdue:        " + totalBillsOverdue);
        int currentlyOverdue = 0;
        for (Bill bill : this.bankService.getBillDAO().getEntities()) {
            if (bill.isOverdue()) {
                currentlyOverdue++;
            }
        }
        System.out.println("  - Currently overdue:     " + currentlyOverdue);
        int unpaid = 0;
        for (Bill bill : this.bankService.getBillDAO().getEntities()) {
            if (!bill.isPaid()) {
                unpaid++;
            }
        }
        System.out.println("  - Unpaid remaining:      " + unpaid);
        System.out.println();
        System.out.println("Interest Calculation:");
        System.out.println("  - Total applications:    " + totalInterestApplications);
        System.out.println("  - Total interest paid:   " + String.format("%.2f", totalInterestPaid));
        System.out.println();
        System.out.println("Standing Orders:");
        System.out.println("  - Successfully executed: " + totalStandingOrdersExecuted);
        System.out.println("  - Failed/Cancelled:      " + totalStandingOrdersFailed);
        int activeOrders = 0;
        for (StandingOrder order : this.bankService.getStandingOrderDAO().getEntities()) {
            if (order.isActive()) {
                activeOrders++;
            }
        }
        System.out.println("  - Active remaining:      " + activeOrders);
        System.out.println();
        System.out.println("SIMULATION COMPLETED");
    }
    

    // Count the number of bills issued on the current date
    private int issueBillsForDate(LocalDate currentDate) {
        int count = 0;
        List<Bill> allBills = this.bankService.getBillDAO().getEntities();
        for (Bill bill : allBills) {
            String billIssueDate = bill.getIssueDate();
            if (billIssueDate != null && billIssueDate.equals(currentDate.toString())) {
                count++;
            }
        }
        return count;
    }
    
    // Overude marking here
    private int markOverdueBills(LocalDate currentDate) {
        int count = 0;
        List<Bill> allBills = this.bankService.getBillDAO().getEntities();
        for (Bill bill : allBills) {
            // skip paid bills
            if (bill.isPaid()) {
                continue;
            }
            // skip overdue bills
            if (bill.isOverdue()) {
                continue;
            }
            try {
                LocalDate dueDate = LocalDate.parse(bill.getDueDate());
                LocalDate issueDate = LocalDate.parse(bill.getIssueDate());
                
                // only check bills that have been issued
                if (currentDate.isBefore(issueDate)) {
                    continue;
                }
                
                if (currentDate.isAfter(dueDate)) {
                    bill.setOverdue(true);
                    count++;
                    System.out.println("    [OVERDUE] Bill " + bill.getBillId() + " (RF: " + bill.getRfCode() + ") - Due: " + dueDate + " | Amount: €" + String.format("%.2f", bill.getAmount()));
                }
            } 
            catch (Exception e) {
                continue;
            }
        }
        return count;
    }
}