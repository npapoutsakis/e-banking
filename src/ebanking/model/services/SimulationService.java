package ebanking.model.services;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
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

            billsPaid = processAutomaticBillPayments(currentDate);
            List<StandingOrder> allOrders = this.bankService.getStandingOrderDAO().getEntities();
            List<StandingOrder> activeOrders = allOrders.stream()
                    .filter(StandingOrder::isActive)
                    .toList();
            
            for (StandingOrder order : activeOrders) {
                boolean wasActive = order.isActive();
                boolean shouldExecute = currentDate.isEqual(order.getNextExecutionDate()) || currentDate.isAfter(order.getNextExecutionDate());
                
                order.checkAndExecute(currentDate);
                
                if (shouldExecute) {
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

            if (billsPaid > 0 || ordersExecuted > 0 || ordersFailed > 0 || accountsWithInterest > 0) {
                StringBuilder summary = new StringBuilder();
                summary.append("Day ").append(String.format("%4d", (i + 1))).append("/").append(days)
                       .append(" | ").append(currentDate);
                
                if (billsPaid > 0) {
                    summary.append(" | Bills: ").append(billsPaid).append(" paid");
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


    /**
     * Process automatic bill payments for bills due on the current date
     */
    private int processAutomaticBillPayments(LocalDate currentDate) {
        int billsPaid = 0;
        List<Bill> allBills = this.bankService.getBillDAO().getEntities();
            
        for (Bill bill : allBills) {
            // Skip already paid bills
            if (bill.isPaid()) {
                continue;
            }
            
            // Check if bill is due today
            try {
                LocalDate dueDate = LocalDate.parse(bill.getDueDate());
                if (!currentDate.isEqual(dueDate)) {
                    continue; // Not due today
                }
                
                // Find payer's account with sufficient balance
                String payerUserId = bill.getPayerUserId();
                Account payerAccount = null;
                
                for (Account acc : this.bankService.getAccountDAO().getEntities()) {
                    if (acc.getOwner().getUserId().equals(payerUserId)) {
                        // Check if this account has sufficient balance (bill amount + fee)
                        if (acc.getBalance() >= bill.getAmount() + 0.50) {
                            payerAccount = acc;
                            break;
                        }
                    }
                }
                
                if (payerAccount == null) {
                    continue;
                }
                
                // Find business account to receive payment
                Account businessAccount = null;
                String businessUserId = bill.getIssuer().getUserId();
                
                for (Account acc : this.bankService.getAccountDAO().getEntities()) {
                    if (acc.getOwner().getUserId().equals(businessUserId)) {
                        businessAccount = acc;
                        break;
                    }
                }
                
                if (businessAccount == null) {
                    continue;
                }
                
                // Perform automatic payment
                boolean success = this.bankService.initiateBillPayment(bill, payerAccount);
                if (success) {
                    billsPaid++;
                }
                
            } catch (Exception e) {
                continue;
            }
        }
        
        // Save bills if any were paid
        if (billsPaid > 0) {
            this.bankService.getBillDAO().save();
        }
        
        return billsPaid;
    }
    
    private void printSimulationSummary() {
        List<Account> accounts = this.bankService.getAccountDAO().getEntities();
        double totalBalance = accounts.stream().mapToDouble(Account::getBalance).sum();
        System.out.println("SIMULATION SUMMARY");
        System.out.println();
        System.out.println("Interest Calculation:");
        System.out.println("  - Total applications:    " + totalInterestApplications);
        System.out.println("  - Total interest paid:   €" + String.format("%.2f", totalInterestPaid));
        System.out.println();
        System.out.println("Standing Orders:");
        System.out.println("  - Successfully executed: " + totalStandingOrdersExecuted);
        System.out.println("  - Failed/Cancelled:      " + totalStandingOrdersFailed);
        System.out.println("  - Active remaining:      " + this.bankService.getStandingOrderDAO().getEntities().stream().filter(StandingOrder::isActive).count());
        System.out.println();
        System.out.println("Account Status:");
        System.out.println("  - Total accounts:        " + accounts.size());
        System.out.println("  - Total balance:         €" + String.format("%.2f", totalBalance));
        System.out.println();
        System.out.println("SIMULATION COMPLETED");
    }
}