package ebanking.view.terminal;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.orders.StandingOrder;
import ebanking.model.statement.Statement;
import ebanking.model.users.User;

import java.util.List;
import java.util.Scanner;

/**
 * Terminal View - MVC Pattern
 * Handles all CLI display and user input
 */
public class TerminalView {

    private final Scanner scanner;

    // ANSI Color Codes (optional - comment out if terminal doesn't support)
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String CYAN = "\u001B[36m";
    private static final String BOLD = "\u001B[1m";

    public TerminalView() {
        this.scanner = new Scanner(System.in);
    }

    // ==================== BASIC INPUT/OUTPUT ====================

    public String getInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public void displayMessage(String message) {
        System.out.println(message);
    }

    public void displaySuccess(String message) {
        System.out.println(GREEN + "✓ " + message + RESET);
    }

    public void displayError(String message) {
        System.out.println(RED + "✗ " + message + RESET);
    }

    public void displayWarning(String message) {
        System.out.println(YELLOW + "⚠ " + message + RESET);
    }

    public void displaySectionHeader(String title) {
        clearScreen();
        System.out.println(CYAN + BOLD + "╔════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + BOLD + "║  " + centerText(title, 56) + "  ║" + RESET);
        System.out.println(CYAN + BOLD + "╚════════════════════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }

    public void waitForEnter() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private void clearScreen() {
        // For Unix/Linux/Mac
        System.out.print("\033[H\033[2J");
        System.out.flush();

        // Alternative for Windows (doesn't work on all terminals)
        // System.out.print("\n\n\n");
    }

    private String centerText(String text, int width) {
        int padding = (width - text.length()) / 2;
        return " ".repeat(Math.max(0, padding)) + text + " ".repeat(Math.max(0, padding));
    }

    // ==================== WELCOME ====================

    public void displayWelcome() {
        clearScreen();
        System.out.println(BLUE + BOLD);
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                            ║");
        System.out.println("║             🏦  BANK OF TUC  🏦                           ║");
        System.out.println("║                                                            ║");
        System.out.println("║              E-Banking System v1.0                         ║");
        System.out.println("║         Technical University of Crete                      ║");
        System.out.println("║                                                            ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println(RESET);
    }

    // ==================== MENUS ====================

    public void displayLoginMenu() {
        displaySectionHeader("WELCOME");
        System.out.println("1. Login");
        System.out.println("2. Exit");
        System.out.println();
    }

    public void displayPersonMenu(String userName) {
        displaySectionHeader("PERSON MENU - " + userName);
        System.out.println("ACCOUNT MANAGEMENT");
        System.out.println("  1.  View My Accounts");
        System.out.println("  2.  Create New Account");
        System.out.println("  3.  Delete Account");
        System.out.println("  4.  View Account Statements");
        System.out.println();
        System.out.println("TRANSACTIONS");
        System.out.println("  5.  Deposit");
        System.out.println("  6.  Withdrawal");
        System.out.println("  7.  Simple Transfer (Internal)");
        System.out.println("  8.  Inter-Bank Transfer (SEPA/SWIFT)");
        System.out.println();
        System.out.println("BILLS & ORDERS");
        System.out.println("  9.  View My Bills");
        System.out.println("  10. Pay Bill");
        System.out.println("  11. Create Standing Order");
        System.out.println();
        System.out.println("  12. Logout");
        System.out.println();
    }

    public void displayBusinessMenu(String businessName) {
        displaySectionHeader("BUSINESS MENU - " + businessName);
        System.out.println("ACCOUNT MANAGEMENT");
        System.out.println("  1.  View My Accounts");
        System.out.println("  2.  Create New Account");
        System.out.println("  3.  Delete Account");
        System.out.println("  4.  View Account Statements");
        System.out.println();
        System.out.println("TRANSACTIONS");
        System.out.println("  5.  Deposit");
        System.out.println("  6.  Withdrawal");
        System.out.println("  7.  Simple Transfer (Internal)");
        System.out.println("  8.  Inter-Bank Transfer (SEPA/SWIFT)");
        System.out.println();
        System.out.println("BUSINESS OPERATIONS");
        System.out.println("  9.  Create New Bill");
        System.out.println("  10. Create Standing Order");
        System.out.println();
        System.out.println("  11. Logout");
        System.out.println();
    }

    public void displayAdminMenu() {
        displaySectionHeader("ADMIN PANEL");
        System.out.println("SYSTEM OVERVIEW");
        System.out.println("  1. View All Users");
        System.out.println("  2. View All Accounts");
        System.out.println("  3. View All Bills");
        System.out.println("  4. View All Standing Orders");
        System.out.println();
        System.out.println("SIMULATION");
        System.out.println("  5. Run Simulation");
        System.out.println();
        System.out.println("  6. Logout");
        System.out.println();
    }

    // ==================== DISPLAY ENTITIES ====================

    public void displayAccounts(List<Account> accounts) {
        if (accounts.isEmpty()) {
            displayWarning("No accounts found.");
            return;
        }

        System.out.println("\n┌─────────────────────────────────────────────────────────────┐");
        System.out.printf("│ %-25s │ %-15s │ %-12s │%n", "Account Number", "Owner", "Balance");
        System.out.println("├─────────────────────────────────────────────────────────────┤");

        for (Account account : accounts) {
            String ownerName = account.getOwner().getUserId();
            String balance = String.format("€%.2f", account.getBalance());
            System.out.printf("│ %-25s │ %-15s │ %12s │%n",
                    account.getAccountNumber(),
                    truncate(ownerName, 15),
                    balance
            );
        }

        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }

    public void displayStatements(List<Statement> statements, Account account) {
        System.out.println("\nAccount: " + account.getAccountNumber());
        System.out.println("Current Balance: €" + String.format("%.2f", account.getBalance()));
        System.out.println("\n┌────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.printf("│ %-20s │ %-25s │ %10s │ %12s │%n", "Date & Time", "Description", "Amount", "Balance");
        System.out.println("├────────────────────────────────────────────────────────────────────────────────────┤");

        for (Statement stmt : statements) {
            String amount = String.format("€%.2f", stmt.getAmount());
            String balance = String.format("€%.2f", stmt.getBalanceAfter());
            System.out.printf("│ %-20s │ %-25s │ %10s │ %12s │%n",
                    stmt.getDateTime(),
                    truncate(stmt.getDescription(), 25),
                    amount,
                    balance
            );
        }

        System.out.println("└────────────────────────────────────────────────────────────────────────────────────┘");
    }

    public void displayBills(List<Bill> bills) {
        if (bills.isEmpty()) {
            displayWarning("No bills found.");
            return;
        }

        System.out.println("\n┌───────────────────────────────────────────────────────────────────────┐");
        System.out.printf("│ %-12s │ %-20s │ %10s │ %-12s │ %-8s │%n",
                "Bill ID", "Issuer", "Amount", "Due Date", "Status");
        System.out.println("├───────────────────────────────────────────────────────────────────────┤");

        for (Bill bill : bills) {
            String amount = String.format("€%.2f", bill.getAmount());
            String status = bill.getIsPaid() ? GREEN + "PAID" + RESET : RED + "UNPAID" + RESET;
            System.out.printf("│ %-12s │ %-20s │ %10s │ %-12s │ %-8s │%n",
                    bill.getBillId(),
                    truncate(bill.getIssuer().getBusinessName(), 20),
                    amount,
                    bill.getDueDate(),
                    status
            );
        }

        System.out.println("└───────────────────────────────────────────────────────────────────────┘");
    }

    public void displayUsers(List<User> users) {
        if (users.isEmpty()) {
            displayWarning("No users found.");
            return;
        }

        System.out.println("\n┌─────────────────────────────────────────────────────────┐");
        System.out.printf("│ %-15s │ %-20s │ %-15s │%n", "User ID", "Username", "Type");
        System.out.println("├─────────────────────────────────────────────────────────┤");

        for (User user : users) {
            System.out.printf("│ %-15s │ %-20s │ %-15s │%n",
                    user.getUserId(),
                    truncate(user.getUsername(), 20),
                    user.getUserType()
            );
        }

        System.out.println("└─────────────────────────────────────────────────────────┘");
    }

    public void displayStandingOrders(List<StandingOrder> orders) {
        if (orders.isEmpty()) {
            displayWarning("No standing orders found.");
            return;
        }

        System.out.println("\n┌──────────────────────────────────────────────────────────────────┐");
        System.out.printf("│ %-12s │ %-15s │ %-15s │ %-10s │%n",
                "Order ID", "Next Execution", "Frequency", "Status");
        System.out.println("├──────────────────────────────────────────────────────────────────┤");

        for (StandingOrder order : orders) {
            String status = order.isActive() ? GREEN + "ACTIVE" + RESET : RED + "INACTIVE" + RESET;
            System.out.printf("│ %-12s │ %-15s │ %-15s │ %-10s │%n",
                    order.getOrderId(),
                    order.getNextExecutionDate().toString(),
                    order.getFrequencyInDays() + " days",
                    status
            );
        }

        System.out.println("└──────────────────────────────────────────────────────────────────┘");
    }

    // ==================== UTILITY METHODS ====================

    private String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    public void close() {
        scanner.close();
    }
}