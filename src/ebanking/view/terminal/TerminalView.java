package ebanking.view.terminal;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.orders.StandingOrder;
import ebanking.model.statement.Statement;
import ebanking.model.users.User;
import java.util.List;
import java.util.Scanner;

/**
 * TerminalView - View Component of MVC Pattern
 * 
 * Handles all console output and user input for the terminal interface.
 * This class is responsible for:
 * - Displaying menus and data
 * - Getting user input
 * - Formatting output for readability
 */
public class TerminalView {
    // Scanner for reading user input from console
    private final Scanner scanner;

    public TerminalView() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Gets user input with a prompt message
     * @param message The prompt to display
     * @return User's input trimmed of extra spaces
     */
    public String getInput(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    /**
     * Closes the scanner (call when application exits)
     */
    public void close() {
        scanner.close();
    }

    /**
     * Pauses and waits for user to press Enter
     */
    public void waitForEnter() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
    
    /**
     * Displays a message with a prefix
     * @param type Message type: [+] success, [-] error, [!] warning, [#] info
     * @param message The message to display
     */
    public void showMessage(String type, String message) {
        System.out.println(type + message);
    }

    /**
     * Displays welcome banner
     */
    public void displayWelcome() {
        clearScreen();
        System.out.println("=== BANK OF TUC ===");
        System.out.println("Technical University of Crete\n");
    }
    
    /**
     * Clears the terminal screen (ANSI escape codes)
     */
    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    /**
     * Displays the login menu
     */
    public void displayLoginMenu() {
        displayWelcome();        
        System.out.println("1. Login");
        System.out.println("2. Exit\n");
    }

    /**
     * Displays menu for Person users
     * @param userName The logged-in user's name
     */
    public void displayPersonMenu(String userName) {
        clearScreen();
        System.out.println("=== PERSON MENU ===");
        System.out.println("User: " + userName + "\n");
        System.out.println("1.  View My Accounts");
        System.out.println("2.  Create New Account");
        System.out.println("3.  Delete Account");
        System.out.println("4.  View Account Statements");
        System.out.println("5.  Deposit");
        System.out.println("6.  Withdrawal");
        System.out.println("7.  Simple Transfer");
        System.out.println("8.  Inter-Bank Transfer");
        System.out.println("9.  View My Bills");
        System.out.println("10. Pay Bill");
        System.out.println("11. Create Standing Order");
        System.out.println("12. Logout\n");
    }

    /**
     * Displays menu for Business users
     * @param businessName The logged-in business name
     */
    public void displayBusinessMenu(String businessName) {
        clearScreen();
        System.out.println("=== BUSINESS MENU ===");
        System.out.println("User: " + businessName + "\n");
        System.out.println("1.  View My Accounts");
        System.out.println("2.  Create New Account");
        System.out.println("3.  Delete Account");
        System.out.println("4.  View Account Statements");
        System.out.println("5.  Deposit");
        System.out.println("6.  Withdrawal");
        System.out.println("7.  Simple Transfer");
        System.out.println("8.  Inter-Bank Transfer");
        System.out.println("9.  Create New Bill");
        System.out.println("10. Create Standing Order");
        System.out.println("11. Logout\n");
    }

    /**
     * Displays menu for Admin users
     */
    public void displayAdminMenu() {
        clearScreen();
        System.out.println("=== ADMIN PANEL ===\n");
        System.out.println("Current System Date: " + ebanking.model.services.BankService.getInstance().getSystemDate() + "\n");
        System.out.println("1. View All Users");
        System.out.println("2. View All Accounts");
        System.out.println("3. View All Bills");
        System.out.println("4. View All Standing Orders");
        System.out.println("5. Create User");
        System.out.println("6. Delete User");
        System.out.println("7. Run Simulation");
        System.out.println("8. Set System Date");
        System.out.println("9. Clear All Data");
        System.out.println("0. Logout\n");
    }
    
    /**
     * Displays a list of accounts
     * @param accounts List of Account objects to display
     */
    public void displayAccounts(List<Account> accounts) {
        if (accounts.isEmpty()) {
            showMessage("[!] ", "No accounts found.");
            return;
        }
        System.out.println("\nAccounts:");
        for (Account account : accounts) {
            System.out.println("- " + account.getAccountNumber() + 
                             " | Owner: " + account.getOwner().getUserId() + 
                             " | Balance: €" + String.format("%.2f", account.getBalance()));
        }
    }

    /**
     * Displays account statements (transaction history)
     * @param statements List of Statement objects
     * @param account The account these statements belong to
     */
    public void displayStatements(List<Statement> statements, Account account) {
        System.out.println("\nAccount: " + account.getAccountNumber());
        System.out.println("Balance: €" + String.format("%.2f", account.getBalance()));
        System.out.println("\nTransactions:");
        for (Statement stmt : statements) {
            System.out.println(stmt.getDateTime() + " | " + 
                             stmt.getDescription() + " | " + 
                             "€" + String.format("%.2f", stmt.getAmount()) + " | " +
                             "Balance: €" + String.format("%.2f", stmt.getBalanceAfter()));
        }
    }

    /**
     * Displays a list of bills
     * @param bills List of Bill objects to display
     */
    public void displayBills(List<Bill> bills) {
        if (bills.isEmpty()) {
            showMessage("[!] ", "No bills found.");
            return;
        }
        System.out.println("\nBills:");
        for (Bill bill : bills) {
            String status = bill.getIsPaid() ? "PAID" : "UNPAID";
            System.out.println("- " + bill.getBillId() + 
                             " | Issuer: " + bill.getIssuer().getBusinessName() + 
                             " | Amount: €" + String.format("%.2f", bill.getAmount()) + 
                             " | Due: " + bill.getDueDate() + 
                             " | Status: " + status);
        }
    }

    /**
     * Displays a list of users
     * @param users List of User objects to display
     */
    public void displayUsers(List<User> users) {
        if (users.isEmpty()) {
            showMessage("[!] ", "No users found.");
            return;
        }
        System.out.println("\nUsers:");
        for (User user : users) {
            System.out.println("- " + user.getUserId() + 
                             " | Username: " + user.getUsername() + 
                             " | Type: " + user.getUserType());
        }
    }

    /**
     * Displays a list of standing orders (recurring transactions)
     * @param orders List of StandingOrder objects to display
     */
    public void displayStandingOrders(List<StandingOrder> orders) {
        if (orders.isEmpty()) {
            showMessage("[!] ", "No standing orders found.");
            return;
        }
        System.out.println("\nStanding Orders:");
        for (StandingOrder order : orders) {
            String status = order.isActive() ? "ACTIVE" : "INACTIVE";
            System.out.println("- " + order.getOrderId() + 
                             " | Next: " + order.getNextExecutionDate() + 
                             " | Every " + order.getFrequencyInDays() + " days" + 
                             " | " + status);
        }
    }

    /**
     * Displays a section header
     * @param title The title to display
     */
    public void displaySectionHeader(String title) {
        System.out.println("\n--- " + title + " ---");
    }
}
