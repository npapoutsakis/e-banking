package ebanking.model.services; // (Ή ebanking.model)

import ebanking.model.accounts.Account;
import ebanking.model.dao.AccountDAO;
import ebanking.model.dao.StandingOrderDAO;
import ebanking.model.dao.BillDAO;
import ebanking.model.orders.StandingOrder;
import java.time.LocalDate;
import java.util.List;

/**
 * Υλοποιεί την κεντρική λογική προσομοίωσης (ο "Μαέστρος")
 *.
 */
public class SimulationService {

    private final StandingOrderDAO standingOrderDAO;
    private final AccountDAO accountDAO;
    private final BillDAO billDAO;
    
    // Statistics tracking
    private int totalInterestApplications;
    private int totalStandingOrdersExecuted;
    private int totalStandingOrdersFailed;
    private double totalInterestPaid;
    
    public SimulationService() {
        this.standingOrderDAO = StandingOrderDAO.getInstance();
        this.billDAO = BillDAO.getInstance();
        this.accountDAO = AccountDAO.getInstance();
        resetStatistics();
    }
    
    private void resetStatistics() {
        this.totalInterestApplications = 0;
        this.totalStandingOrdersExecuted = 0;
        this.totalStandingOrdersFailed = 0;
        this.totalInterestPaid = 0.0;
    }

    /**
     * "Τρέχει" την προσομοίωση μέρα-μέρα.
     * @param startDate Η ημερομηνία έναρξης
     * @param daysToRun Πόσες μέρες θα "τρέξει"
     */
    public void runSimulation(LocalDate startDate, int daysToRun) {
        
        // Validation
        if (daysToRun <= 0) {
            System.out.println("ERROR: Days to run must be greater than 0");
            return;
        }
        
        if (daysToRun > 3650) { // Max ~10 years
            System.out.println("ERROR: Maximum simulation period is 3650 days (~10 years)");
            return;
        }
        
        // Reset statistics
        resetStatistics();
        
        // Get BankService to update system date
        BankService bankService = BankService.getInstance();
        
        // Set system date to start date
        bankService.setSystemDate(startDate);
        
        LocalDate currentDate = startDate;
        LocalDate endDate = startDate.plusDays(daysToRun - 1);

        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║              SIMULATION STARTED                            ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println("║  Start Date: " + String.format("%-44s", startDate) + " ║");
        System.out.println("║  End Date:   " + String.format("%-44s", endDate) + " ║");
        System.out.println("║  Duration:   " + String.format("%-44s", daysToRun + " days") + " ║");
        System.out.println("║  Accounts:   " + String.format("%-44s", accountDAO.getEntities().size()) + " ║");
        System.out.println("║  Orders:     " + String.format("%-44s", standingOrderDAO.getEntities().stream().filter(o -> o.isActive()).count() + " active") + " ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");

        // Ο Κύριος Βρόχος Προσομοίωσης (Loop "μέρα-μέρα")
        for (int i = 0; i < daysToRun; i++) {
            int ordersExecuted = 0;
            int ordersFailed = 0;
            int accountsWithInterest = 0;
            double dayInterestTotal = 0.0;
            int billsPaid = 0;

            // --- 1. Αυτόματη Πληρωμή Λογαριασμών ---
            billsPaid = processAutomaticBillPayments(currentDate, bankService);

            // --- 2. Εκτέλεση Πάγιων Εντολών ---
            List<StandingOrder> allOrders = standingOrderDAO.getEntities();
            List<StandingOrder> activeOrders = allOrders.stream()
                    .filter(StandingOrder::isActive)
                    .toList();
            
            for (StandingOrder order : activeOrders) {
                boolean wasActive = order.isActive();
                boolean shouldExecute = currentDate.isEqual(order.getNextExecutionDate()) || 
                                       currentDate.isAfter(order.getNextExecutionDate());
                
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

            // --- 2. Εκτέλεση Τοκισμού ---
            List<Account> allAccounts = accountDAO.getEntities();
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

            // Print day summary only if something happened
            if (billsPaid > 0 || ordersExecuted > 0 || ordersFailed > 0 || accountsWithInterest > 0) {
                StringBuilder summary = new StringBuilder();
                summary.append("Day ").append(String.format("%4d", (i + 1))).append("/").append(daysToRun)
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

            // --- 3. Προχώρα στην επόμενη μέρα ---
            currentDate = currentDate.plusDays(1);
            
            // --- 4. Update system date ---
            bankService.setSystemDate(currentDate);
        }

        // Save all changes to disk
        System.out.println("\n┌────────────────────────────────────────────────────────────┐");
        System.out.println("│ Saving changes to disk...                                  │");
        accountDAO.save();
        standingOrderDAO.save();
        BillDAO.getInstance().save();
        bankService.getUserDAO().save(); // Save system date in admin user
        System.out.println("│ Changes saved successfully                                 │");
        System.out.println("└────────────────────────────────────────────────────────────┘");
        
        // Print summary statistics
        printSimulationSummary();
    }


    /**
     * Process automatic bill payments for bills due on the current date
     */
    private int processAutomaticBillPayments(LocalDate currentDate, BankService bankService) {
        int billsPaid = 0;
        
        // Get all unpaid bills
        List<ebanking.model.bill.Bill> allBills = this.billDAO.getEntities();
        
        for (ebanking.model.bill.Bill bill : allBills) {
            // Skip already paid bills
            if (bill.getIsPaid()) {
                continue;
            }
            
            // Check if bill is due today
            try {
                java.time.LocalDate dueDate = java.time.LocalDate.parse(bill.getDueDate());
                if (!currentDate.isEqual(dueDate)) {
                    continue; // Not due today
                }
                
                // Find payer's account with sufficient balance
                String payerUserId = bill.getPayerUserId();
                ebanking.model.accounts.Account payerAccount = null;
                
                for (ebanking.model.accounts.Account acc : accountDAO.getEntities()) {
                    if (acc.getOwner().getUserId().equals(payerUserId)) {
                        // Check if this account has sufficient balance (bill amount + fee)
                        if (acc.getBalance() >= bill.getAmount() + 0.50) {
                            payerAccount = acc;
                            break;
                        }
                    }
                }
                
                if (payerAccount == null) {
                    // No account with sufficient funds
                    continue;
                }
                
                // Find business account to receive payment
                ebanking.model.accounts.Account businessAccount = null;
                String businessUserId = bill.getIssuer().getUserId();
                
                for (ebanking.model.accounts.Account acc : accountDAO.getEntities()) {
                    if (acc.getOwner().getUserId().equals(businessUserId)) {
                        businessAccount = acc;
                        break;
                    }
                }
                
                if (businessAccount == null) {
                    // Business account not found
                    continue;
                }
                
                // Perform automatic payment
                boolean success = bankService.initiateBillPayment(bill, payerAccount);
                if (success) {
                    billsPaid++;
                }
                
            } catch (Exception e) {
                // Skip bills with invalid due dates
                continue;
            }
        }
        
        // Save bills if any were paid
        if (billsPaid > 0) {
            this.billDAO.save();
        }
        
        return billsPaid;
    }
    
    /**
     * Prints a summary of the simulation results
     */
    private void printSimulationSummary() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║           SIMULATION SUMMARY                               ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("Interest Calculation:");
        System.out.println("  • Total applications:    " + totalInterestApplications);
        System.out.println("  • Total interest paid:   €" + String.format("%.2f", totalInterestPaid));
        System.out.println();
        System.out.println("Standing Orders:");
        System.out.println("  • Successfully executed: " + totalStandingOrdersExecuted);
        System.out.println("  • Failed/Cancelled:      " + totalStandingOrdersFailed);
        System.out.println("  • Active remaining:      " + 
                         standingOrderDAO.getEntities().stream().filter(StandingOrder::isActive).count());
        System.out.println();
        System.out.println("Account Status:");
        List<Account> accounts = accountDAO.getEntities();
        double totalBalance = accounts.stream().mapToDouble(Account::getBalance).sum();
        System.out.println("  • Total accounts:        " + accounts.size());
        System.out.println("  • Total balance:         €" + String.format("%.2f", totalBalance));
        System.out.println();
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("SIMULATION COMPLETED SUCCESSFULLY");
        System.out.println("═══════════════════════════════════════════════════════════");
    }
}