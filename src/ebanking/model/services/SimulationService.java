package ebanking.model.services; // (Ή ebanking.model)

import ebanking.model.accounts.Account;
import ebanking.model.dao.AccountDAO;
import ebanking.model.dao.StandingOrderDAO;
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
    
    // Statistics tracking
    private int totalInterestApplications;
    private int totalStandingOrdersExecuted;
    private int totalStandingOrdersFailed;
    private double totalInterestPaid;
    
    public SimulationService() {
        this.standingOrderDAO = StandingOrderDAO.getInstance();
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
        
        LocalDate currentDate = startDate;
        LocalDate endDate = startDate.plusDays(daysToRun - 1);

        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║           BANK SIMULATION STARTING                         ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("Start Date: " + startDate);
        System.out.println("End Date:   " + endDate);
        System.out.println("Duration:   " + daysToRun + " days");
        System.out.println("Accounts:   " + accountDAO.getEntities().size());
        System.out.println("Orders:     " + standingOrderDAO.getEntities().stream().filter(o -> o.isActive()).count() + " active");
        System.out.println();

        // Ο Κύριος Βρόχος Προσομοίωσης (Loop "μέρα-μέρα")
        for (int i = 0; i < daysToRun; i++) {

            System.out.println("─────────────────────────────────────────────────────────────");
            System.out.println("Day " + (i + 1) + "/" + daysToRun + " | " + currentDate + 
                             " | Progress: " + String.format("%.1f", ((i + 1) * 100.0 / daysToRun)) + "%");
            System.out.println("─────────────────────────────────────────────────────────────");

            // --- 1. Εκτέλεση Πάγιων Εντολών ---
            executeStandingOrders(currentDate);

            // --- 2. Εκτέλεση Τοκισμού ---
             executeInterestCalculation(currentDate);

            // --- 3. Προχώρα στην επόμενη μέρα ---
            currentDate = currentDate.plusDays(1);
        }

        // Save all changes to disk
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("Saving changes to disk...");
        accountDAO.save();
        standingOrderDAO.save();
        System.out.println("✓ Changes saved successfully");
        
        // Print summary statistics
        printSimulationSummary();
    }

    // -----------------------------------------------------------------
    // --- ΝΕΑ ΜΕΘΟΔΟΣ ΓΙΑ ΤΟΝ ΤΟΚΙΣΜΟ (ΒΗΜΑ 2) ---
    // -----------------------------------------------------------------

    /**
     * Εκτελεί τον ημερήσιο τοκισμό για ΟΛΟΥΣ τους λογαριασμούς,
     * καλώντας την .applyInterest() σε κάθε λογαριασμό.
     * @param currentDate Η τρέχουσα ημερομηνία
     */
    private void executeInterestCalculation(LocalDate currentDate) {
        List<Account> allAccounts = accountDAO.getEntities();
        int accountsWithInterest = 0;
        double dayInterestTotal = 0.0;
        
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
        
        if (accountsWithInterest > 0) {
            System.out.println("  ✓ Interest applied to " + accountsWithInterest + " account(s) | Total: €" + 
                             String.format("%.4f", dayInterestTotal));
        }
    }

    private void executeStandingOrders(LocalDate currentDate) {
        List<StandingOrder> allOrders = standingOrderDAO.getEntities();
        
        // Only check active orders
        List<StandingOrder> activeOrders = allOrders.stream()
                .filter(StandingOrder::isActive)
                .toList();

        if (activeOrders.isEmpty()) {
            return;
        }

        int executedCount = 0;
        int failedCount = 0;
        
        for (StandingOrder order : activeOrders) {
            boolean wasActive = order.isActive();
            boolean shouldExecute = currentDate.isEqual(order.getNextExecutionDate()) || 
                                   currentDate.isAfter(order.getNextExecutionDate());
            
            // Execute the order
            order.checkAndExecute(currentDate);
            
            // Track statistics
            if (shouldExecute) {
                if (order.isActive()) {
                    executedCount++;
                    totalStandingOrdersExecuted++;
                } else if (wasActive && !order.isActive()) {
                    failedCount++;
                    totalStandingOrdersFailed++;
                }
            }
        }
        
        if (executedCount > 0 || failedCount > 0) {
            System.out.println("  ✓ Standing Orders: " + executedCount + " executed" + 
                             (failedCount > 0 ? ", " + failedCount + " failed" : ""));
        }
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
        System.out.println("✓ SIMULATION COMPLETED SUCCESSFULLY");
        System.out.println("═══════════════════════════════════════════════════════════");
    }
}