package ebanking.controllers;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.enums.OrderType;
import ebanking.model.orders.StandingOrder;
import ebanking.model.services.BankService;
import ebanking.model.services.SimulationService;
import ebanking.model.statement.Statement;
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;
import ebanking.view.terminal.TerminalView;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * TerminalController - Controller Component of MVC Pattern
 * 
 * This class coordinates between the Model (BankService) and View (TerminalView).
 * It handles:
 * - User input from terminal
 * - Calling appropriate model methods
 * - Updating the view with results
 * - Managing application flow
 */
public class TerminalController {

    // Model: Handles business logic and data
    private BankService model;
    
    // View: Handles display and user input
    private TerminalView view;
    
    // Current logged-in user
    private User currentUser;

    /**
     * Constructor - Initialize controller with model and view
     */
    public TerminalController() {
        this.model = BankService.getInstance();  // Get single instance (Singleton pattern)
        this.view = new TerminalView();
    }
    
    /**
     * Main entry point - Starts the terminal application
     */
    public void start() {
        view.displayWelcome();
        boolean running = true;
        
        // Main application loop
        while (running) {
            view.displayLoginMenu();
            switch (view.getInput("Enter your choice: ")) {
                case "1":
                    handleLogin();  // User wants to login
                    break;
                case "2":
                    view.showMessage("[!] ", "Thank you for using Bank of TUC!");
                    running = false;  // Exit application
                    break;
                default:
                    view.showMessage("[-] ", "Invalid choice. Please try again.");
                    view.waitForEnter();
            }
        }
        view.close();  // Clean up resources
    }

    // ==================== HELPER METHODS ====================
    
    /**
     * Get accounts owned by current user
     */
    private List<Account> getMyAccounts() {
        List<Account> myAccounts = new ArrayList<>();
        List<Account> allAccounts = model.getAccountDAO().getEntities();
        
        for (Account acc : allAccounts) {
            if (acc.getOwner().getUserId().equals(currentUser.getUserId())) {
                myAccounts.add(acc);
            }
        }
        return myAccounts;
    }
    
    /**
     * Find account by number (any owner)
     */
    private Account findAccountByNumber(String accountNumber) {
        List<Account> allAccounts = model.getAccountDAO().getEntities();
        
        for (Account acc : allAccounts) {
            if (acc.getAccountNumber().equals(accountNumber)) {
                return acc;
            }
        }
        return null;
    }
    
    /**
     * Find user by username
     */
    private User findUserByUsername(String username) {
        List<User> allUsers = model.getUserDAO().getEntities();
        
        for (User user : allUsers) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
    
    /**
     * Find bill by ID
     */
    private Bill findBillById(String billId) {
        List<Bill> allBills = model.getBillDAO().getEntities();
        
        for (Bill bill : allBills) {
            if (bill.getBillId().equals(billId)) {
                return bill;
            }
        }
        return null;
    }
    
    /**
     * Get input as double with validation
     */
    private Double getPositiveAmount(String prompt) {
        try {
            double amount = Double.parseDouble(view.getInput(prompt));
            if (amount <= 0) {
                view.showMessage("[-] ", "Amount must be positive.");
                return null;
            }
            return amount;
        } catch (NumberFormatException e) {
            view.showMessage("[-] ", "Invalid amount.");
            return null;
        }
    }
    
    /**
     * Check if user has accounts
     */
    private boolean checkHasAccounts() {
        List<Account> accounts = getMyAccounts();
        if (accounts.isEmpty()) {
            view.showMessage("[!] ", "No accounts found.");
            view.waitForEnter();
            return false;
        }
        return true;
    }
    
    /**
     * Display accounts and get user's selection
     */
    private Account selectUserAccount(String prompt) {
        List<Account> accounts = getMyAccounts();
        
        if (accounts.isEmpty()) {
            return null;
        }
        
        // Display accounts with numbered index
        view.showMessage("[#] ", "Your Accounts:");
        for (int i = 0; i < accounts.size(); i++) {
            Account acc = accounts.get(i);
            view.showMessage("[" + (i + 1) + "] ", acc.getAccountNumber() + " - Balance: €" + 
                           String.format("%.2f", acc.getBalance()));
        }
        
        String input = view.getInput(prompt + " (enter number 1-" + accounts.size() + "): ");
        
        try {
            int index = Integer.parseInt(input) - 1;
            if (index >= 0 && index < accounts.size()) {
                return accounts.get(index);
            } else {
                view.showMessage("[-] ", "Invalid selection.");
                view.waitForEnter();
                return null;
            }
        } catch (NumberFormatException e) {
            view.showMessage("[-] ", "Please enter a valid number.");
            view.waitForEnter();
            return null;
        }
    }


    private void handleLogin() {
        view.displaySectionHeader("LOGIN");
        String username = view.getInput("Username: ");
        String password = view.getInput("Password: ");
        
        boolean loginSuccess = this.model.getAuthService().login(username, password);
        if (!loginSuccess) {
            view.showMessage("[-] ", "Invalid credentials. Please try again.");
            view.waitForEnter();
            return;
        }
        
        currentUser = this.model.getAuthService().getSessionUser();
        switch (currentUser.getUserType()) {
            case PERSON:
                handlePersonMenu();
                break;
            case BUSINESS:
                handleBusinessMenu();
                break;
            case ADMIN:
                handleAdminMenu();
                break;
        }

        // Logout if user exits menu
        this.model.getAuthService().logout();
    }

    // ==================== PERSON MENU ====================
    
    private void handlePersonMenu() {
        boolean isActive = true;
        while (isActive) {
            view.displayPersonMenu(currentUser.getUsername());
            String choice = view.getInput("Enter your choice: ");
            switch (choice) {
                case "1":
                    viewMyAccounts();
                    break;
                case "2":
                    createNewAccount();
                    break;
                case "3":
                    deleteAccount();
                    break;
                case "4":
                    viewAccountStatements();
                    break;
                case "5":
                    handleDeposit();
                    break;
                case "6":
                    handleWithdrawal();
                    break;
                case "7":
                    handleSimpleTransfer();
                    break;
                case "8":
                    handleInterBankTransfer();
                    break;
                case "9":
                    viewMyBills();
                    break;
                case "10":
                    payBill();
                    break;
                case "11":
                    createStandingOrder();
                    break;
                case "12":
                    view.showMessage("[#] ", "Logging out...");
                    isActive = false;
                    break;
                default:
                    view.showMessage("[-] ", "Invalid choice. Please try again.");
                    view.waitForEnter();
            }
        }
    }
    
    private void handleBusinessMenu() {
        boolean isActive = true;
        while (isActive) {
            view.displayBusinessMenu(((Business) currentUser).getBusinessName());
            switch(view.getInput("Enter your choice: ")) {
                case "1":
                    viewMyAccounts();
                    break;
                case "2":
                    createNewAccount();
                    break;
                case "3":
                    deleteAccount();
                    break;
                case "4":
                    viewAccountStatements();
                    break;
                case "5":
                    handleDeposit();
                    break;
                case "6":
                    handleWithdrawal();
                    break;
                case "7":
                    handleSimpleTransfer();
                    break;
                case "8":
                    handleInterBankTransfer();
                    break;
                case "9":
                    createBill();
                    break;
                case "10":
                    createStandingOrder();
                    break;
                case "11":
                    view.showMessage("[#] ", "Logging out...");
                    isActive = false;
                    break;
                default:
                    view.showMessage("[-] ", "Invalid choice. Please try again.");
                    view.waitForEnter();
            }
        }
    }

    // ==================== ADMIN MENU ====================
    
    private void handleAdminMenu() {
        boolean isActive = true;
        while (isActive) {
            view.displayAdminMenu();
            switch (view.getInput("Enter your choice: ")) {
                case "1":
                    viewAllUsers();
                    break;
                case "2":
                    viewAllAccounts();
                    break;
                case "3":
                    viewAllBills();
                    break;
                case "4":
                    viewAllStandingOrders();
                    break;
                case "5":
                    createUser();
                    break;
                case "6":
                    deleteUser();
                    break;
                case "7":
                    runSimulation();
                    break;
                case "8":
                    setSystemDate();
                    break;
                case "9":
                    clearAllData();
                    break;
                case "0":
                    view.showMessage("[#] ", "Logging out...");
                    isActive = false;
                    break;
                default:
                    view.showMessage("[-] ", "Invalid choice. Please try again.");
                    view.waitForEnter();
            }
        }
    }

    private void viewMyAccounts() {
        view.displaySectionHeader("MY ACCOUNTS");
        List<Account> accounts = getMyAccounts();
        view.displayAccounts(accounts);
        view.waitForEnter();
    }

    private void createNewAccount() {
        view.displaySectionHeader("CREATE NEW ACCOUNT");
        
        Double initialAmount = getPositiveAmount("Enter initial deposit amount: €");
        if (initialAmount == null) {
            view.waitForEnter();
            return;
        }
        
        model.getAuthService().setSessionUser(currentUser);
        Account newAccount = model.createUserAccount(initialAmount);
        
        if (newAccount != null) {
            model.getAccountDAO().save();
            view.showMessage("[+] ", "Account created successfully!");
            view.showMessage("[#] ", "Account Number: " + newAccount.getAccountNumber());
        } else {
            view.showMessage("[-] ", "Failed to create account.");
        }
        view.waitForEnter();
    }

    private void deleteAccount() {
        view.displaySectionHeader("DELETE ACCOUNT");
        
        if (!checkHasAccounts()) return;
        
        Account account = selectUserAccount("\nSelect account to delete");
        if (account == null) return;
        
        if (account.getBalance() > 0) {
            view.showMessage("[-] ", "Cannot delete account with positive balance.");
            view.waitForEnter();
            return;
        }
        
        if (view.getInput("Are you sure? (yes/no): ").equalsIgnoreCase("yes")) {
            model.getAccountDAO().getEntities().remove(account);
            model.getAccountDAO().save();
            view.showMessage("[+] ", "Account deleted successfully.");
        } else {
            view.showMessage("[#] ", "Deletion cancelled.");
        }
        view.waitForEnter();
    }

    private void viewAccountStatements() {
        view.displaySectionHeader("ACCOUNT STATEMENTS");
        
        if (!checkHasAccounts()) return;
        
        Account account = selectUserAccount("\nSelect account: ");
        if (account == null) return;
        
        List<Statement> statements = new ArrayList<>(account.getStatements());
        statements.sort((s1, s2) -> {
            int dateCompare = s2.getDate().compareTo(s1.getDate());
            return dateCompare != 0 ? dateCompare : s2.getTime().compareTo(s1.getTime());
        });
        
        view.displayStatements(statements, account);
        view.waitForEnter();
    }

    // ==================== TRANSACTION OPERATIONS ====================
    
    private void handleDeposit() {
        view.displaySectionHeader("DEPOSIT");
        
        if (!checkHasAccounts()) return;
        
        Account account = selectUserAccount("\nEnter account number: ");
        if (account == null) return;
        
        Double amount = getPositiveAmount("Enter amount to deposit: €");
        if (amount == null) {
            view.waitForEnter();
            return;
        }
        
        String description = view.getInput("Enter description (optional): ");
        if (description.isEmpty()) description = "Deposit";
        
        if (model.initiateDeposit(account, amount, description)) {
            model.getAccountDAO().save();
            view.showMessage("[+] ", "Deposit successful!");
            view.showMessage("[#] ", "New balance: €" + String.format("%.2f", account.getBalance()));
        } else {
            view.showMessage("[-] ", "Deposit failed.");
        }
        view.waitForEnter();
    }

    private void handleWithdrawal() {
        view.displaySectionHeader("WITHDRAWAL");
        
        if (!checkHasAccounts()) return;
        
        Account account = selectUserAccount("\nEnter account number: ");
        if (account == null) return;
        
        Double amount = getPositiveAmount("Enter amount to withdraw: €");
        if (amount == null || amount > account.getBalance()) {
            if (amount != null) view.showMessage("[-] ", "Insufficient funds.");
            view.waitForEnter();
            return;
        }
        
        String description = view.getInput("Enter description (optional): ");
        if (description.isEmpty()) description = "Withdrawal";
        
        if (model.initiateWithdrawal(account, amount, description)) {
            model.getAccountDAO().save();
            view.showMessage("[+] ", "Withdrawal successful!");
            view.showMessage("[#] ", "New balance: €" + String.format("%.2f", account.getBalance()));
        } else {
            view.showMessage("[-] ", "Withdrawal failed.");
        }
        view.waitForEnter();
    }

    private void handleSimpleTransfer() {
        view.displaySectionHeader("SIMPLE TRANSFER");
        
        if (!checkHasAccounts()) return;
        
        Account sourceAccount = selectUserAccount("\nSelect source account: ");
        if (sourceAccount == null) return;
        
        String destNumber = view.getInput("Enter destination account number: ");
        if (destNumber.equals(sourceAccount.getAccountNumber())) {
            view.showMessage("[-] ", "Cannot transfer to the same account.");
            view.waitForEnter();
            return;
        }
        
        Account destAccount = findAccountByNumber(destNumber);
        if (destAccount == null) {
            view.showMessage("[-] ", "Destination account not found.");
            view.waitForEnter();
            return;
        }
        
        Double amount = getPositiveAmount("Enter amount to transfer: €");
        if (amount == null || amount > sourceAccount.getBalance()) {
            if (amount != null) view.showMessage("[-] ", "Insufficient funds.");
            view.waitForEnter();
            return;
        }
        
        String description = view.getInput("Enter description (optional): ");
        if (description.isEmpty()) description = "Simple Transfer";
        
        if (model.initiateSimpleTransfer(sourceAccount, destAccount, amount, description)) {
            model.getAccountDAO().save();
            view.showMessage("[+] ", "Transfer successful!");
            view.showMessage("[#] ", "New balance: €" + String.format("%.2f", sourceAccount.getBalance()));
        } else {
            view.showMessage("[-] ", "Transfer failed.");
        }
        view.waitForEnter();
    }

    private void handleInterBankTransfer() {
        view.displaySectionHeader("INTER-BANK TRANSFER");
        
        if (!checkHasAccounts()) return;
        
        Account account = selectUserAccount("\nSelect source account");
        if (account == null) return;
        
        String destinationIban = view.getInput("Enter destination IBAN: ");
        
        Double amount = getPositiveAmount("Enter amount to transfer: €");
        if (amount == null || amount > account.getBalance()) {
            if (amount != null) view.showMessage("[-] ", "Insufficient funds.");
            view.waitForEnter();
            return;
        }
        
        String description = view.getInput("Enter description (optional): ");
        if (description.isEmpty()) description = "Inter-Bank Transfer";
        
        if (model.initiateInterBankTransfer(account, destinationIban, amount, description)) {
            model.getAccountDAO().save();
            view.showMessage("[+] ", "Transfer successful!");
            view.showMessage("[#] ", "New balance: €" + String.format("%.2f", account.getBalance()));
        } else {
            view.showMessage("[-] ", "Transfer failed.");
        }
        view.waitForEnter();
    }

    // ==================== BILL OPERATIONS ====================
    
    private void viewMyBills() {
        view.displaySectionHeader("MY BILLS");
        
        List<Bill> myBills = new ArrayList<>();
        List<Bill> allBills = model.getBillDAO().getEntities();
        
        for (Bill bill : allBills) {
            if (bill.getPayerUserId().equals(currentUser.getUserId())) {
                myBills.add(bill);
            }
        }
        
        view.displayBills(myBills);
        view.waitForEnter();
    }

    private void payBill() {
        view.displaySectionHeader("PAY BILL");
        
        // Find all unpaid bills for current user
        List<Bill> unpaidBills = new ArrayList<>();
        List<Bill> allBills = model.getBillDAO().getEntities();
        
        for (Bill bill : allBills) {
            if (bill.getPayerUserId().equals(currentUser.getUserId()) && !bill.getIsPaid()) {
                unpaidBills.add(bill);
            }
        }
        
        if (unpaidBills.isEmpty()) {
            view.showMessage("[!] ", "No unpaid bills found.");
            view.waitForEnter();
            return;
        }
        
        view.displayBills(unpaidBills);
        Bill bill = findBillById(view.getInput("\nEnter bill ID to pay: "));
        
        if (bill == null || !bill.getPayerUserId().equals(currentUser.getUserId()) || bill.getIsPaid()) {
            view.showMessage("[-] ", bill == null ? "Bill not found." : bill.getIsPaid() ? "Bill already paid." : "Access denied.");
            view.waitForEnter();
            return;
        }
        
        if (!checkHasAccounts()) return;
        
        Account account = selectUserAccount("\nSelect account to pay from: ");
        if (account == null || account.getBalance() < bill.getAmount()) {
            if (account != null) view.showMessage("[-] ", "Insufficient funds.");
            view.waitForEnter();
            return;
        }
        
        if (model.initiateBillPayment(bill, account)) {
            bill.setIsPaid(true);
            model.getAccountDAO().save();
            model.getBillDAO().save();
            view.showMessage("[+] ", "Bill paid successfully!");
        } else {
            view.showMessage("[-] ", "Payment failed.");
        }
        view.waitForEnter();
    }

    private void createBill() {
        view.displaySectionHeader("CREATE BILL");
        
        if (!(currentUser instanceof Business)) {
            view.showMessage("[-] ", "Only businesses can create bills.");
            view.waitForEnter();
            return;
        }
        
        User payer = findUserByUsername(view.getInput("Enter payer username: "));
        if (payer == null || !(payer instanceof Person)) {
            view.showMessage("[-] ", "Payer not found or is not a person.");
            view.waitForEnter();
            return;
        }
        
        Double amount = getPositiveAmount("Enter bill amount: €");
        if (amount == null) {
            view.waitForEnter();
            return;
        }
        
        try {
            String dueDateStr = view.getInput("Enter due date (YYYY-MM-DD): ");
            
            // Validate due date format and not in the past
            LocalDate dueDate = LocalDate.parse(dueDateStr);
            if (dueDate.isBefore(model.getSystemDate())) {
                view.showMessage("[-] ", "Due date cannot be before current system date (" + model.getSystemDate() + ").");
                view.waitForEnter();
                return;
            }
            
            model.getAuthService().setSessionUser(currentUser);
            Bill bill = model.createNewBill(amount, payer.getUserId(), dueDateStr);
            
            if (bill != null) {
                model.getBillDAO().save();
                view.showMessage("[+] ", "Bill created successfully!");
                view.showMessage("[#] ", "Bill ID: " + bill.getBillId());
            } else {
                view.showMessage("[-] ", "Failed to create bill.");
            }
        } catch (Exception e) {
            view.showMessage("[-] ", "Invalid input: " + e.getMessage());
        }
        view.waitForEnter();
    }

    // ==================== STANDING ORDER OPERATIONS ====================
    
    private void createStandingOrder() {
        view.displaySectionHeader("CREATE STANDING ORDER");
        
        if (!checkHasAccounts()) return;
        
        boolean isPersonUser = currentUser.getUserType() == ebanking.model.enums.UserType.PERSON;
        
        view.showMessage("[#] ", "Order Types:");
        view.showMessage("[#] ", "1. Simple Transfer (Internal)");
        view.showMessage("[#] ", "2. Inter-Bank Transfer");
        if (isPersonUser) {
            view.showMessage("[#] ", "3. Bill Payment");
        }
        
        String typeChoice = view.getInput("Enter type: ");
        OrderType orderType = null;
        
        if (typeChoice.equals("1")) {
            orderType = OrderType.SIMPLE_TRANSFER;
        } else if (typeChoice.equals("2")) {
            orderType = OrderType.INTERBANK_TRANSFER;
        } else if (typeChoice.equals("3") && isPersonUser) {
            orderType = OrderType.BILL_PAYMENT;
        }
        
        if (orderType == null) {
            view.showMessage("[-] ", "Invalid type.");
            view.waitForEnter();
            return;
        }
        
        Account sourceAccount = selectUserAccount("\nSelect source account: ");
        if (sourceAccount == null) {
            view.waitForEnter();
            return;
        }
        
        try {
            Double amount = getPositiveAmount("Enter amount: €");
            if (amount == null) {
                view.waitForEnter();
                return;
            }
            
            String description = view.getInput("Enter description: ");
            LocalDate startDate = LocalDate.parse(view.getInput("Enter start date (YYYY-MM-DD): "));
            
            // Validate start date is not in the past
            if (startDate.isBefore(model.getSystemDate())) {
                view.showMessage("[-] ", "Start date cannot be before current system date (" + model.getSystemDate() + ").");
                view.waitForEnter();
                return;
            }
            
            int frequency = Integer.parseInt(view.getInput("Enter frequency (days): "));
            if (frequency <= 0) {
                view.showMessage("[-] ", "Frequency must be positive.");
                view.waitForEnter();
                return;
            }
            
            // Optional end date
            LocalDate endDate = null;
            String endDateInput = view.getInput("Enter end date (YYYY-MM-DD) or press Enter to skip: ");
            if (!endDateInput.trim().isEmpty()) {
                endDate = LocalDate.parse(endDateInput);
                if (endDate.isBefore(startDate)) {
                    view.showMessage("[-] ", "End date cannot be before start date.");
                    view.waitForEnter();
                    return;
                }
            }
            
            model.getAuthService().setSessionUser(currentUser);
            StandingOrder order = null;
            
            // Create order based on type
            if (orderType == OrderType.SIMPLE_TRANSFER) {
                String destAccNum = view.getInput("Enter destination account number: ");
                Account destAccount = findAccountByNumber(destAccNum);
                
                if (destAccount == null) {
                    view.showMessage("[-] ", "Destination account not found.");
                } else if (sourceAccount.getAccountNumber().equals(destAccNum)) {
                    view.showMessage("[-] ", "Cannot create order to the same account.");
                } else {
                    order = model.createNewStandingOrder(sourceAccount, destAccount, amount, description, startDate, frequency, endDate);
                }
                
            } else if (orderType == OrderType.INTERBANK_TRANSFER) {
                String destinationIban = view.getInput("Enter destination IBAN: ");
                order = model.createInterbankStandingOrder(sourceAccount, destinationIban, amount, description, startDate, frequency, endDate);
                
            } else if (orderType == OrderType.BILL_PAYMENT) {
                // Find unpaid bills for current user
                List<Bill> unpaidBills = new ArrayList<>();
                List<Bill> allBills = model.getBillDAO().getEntities();
                
                for (Bill bill : allBills) {
                    if (bill.getPayerUserId().equals(currentUser.getUserId()) && !bill.getIsPaid()) {
                        unpaidBills.add(bill);
                    }
                }
                
                if (unpaidBills.isEmpty()) {
                    view.showMessage("[!] ", "No unpaid bills found.");
                } else {
                    view.displayBills(unpaidBills);
                    Bill bill = findBillById(view.getInput("\nEnter bill ID: "));
                    
                    if (bill == null || !bill.getPayerUserId().equals(currentUser.getUserId())) {
                        view.showMessage("[-] ", "Bill not found or access denied.");
                    } else {
                        // Find issuer's account
                        Account issuerAccount = null;
                        List<Account> allAccounts = model.getAccountDAO().getEntities();
                        
                        for (Account acc : allAccounts) {
                            if (acc.getOwner().getUserId().equals(bill.getIssuer().getUserId())) {
                                issuerAccount = acc;
                                break;
                            }
                        }
                        
                        if (issuerAccount == null) {
                            view.showMessage("[-] ", "Issuer account not found.");
                        } else {
                            order = model.createRecurringPaymentOrder(sourceAccount, issuerAccount, amount, description, startDate, frequency, endDate);
                        }
                    }
                }
            }
            
            if (order != null) {
                model.getStandingOrderDAO().save();
                view.showMessage("[+] ", "Standing order created successfully!");
                view.showMessage("[#] ", "Order ID: " + order.getOrderId());
            } else {
                view.showMessage("[-] ", "Failed to create standing order.");
            }
        } catch (Exception e) {
            view.showMessage("[-] ", "Invalid input: " + e.getMessage());
        }
        view.waitForEnter();
    }

    // ==================== ADMIN OPERATIONS ====================
    
    private void viewAllUsers() {
        view.displaySectionHeader("ALL USERS");
        List<User> users = this.model.getUserDAO().getEntities();
        view.displayUsers(users);
        view.waitForEnter();
    }

    private void viewAllAccounts() {
        view.displaySectionHeader("ALL ACCOUNTS");
        List<Account> accounts = this.model.getAccountDAO().getEntities();
        view.displayAccounts(accounts);
        view.waitForEnter();
    }

    private void viewAllBills() {
        view.displaySectionHeader("ALL BILLS");
        List<Bill> bills = this.model.getBillDAO().getEntities();
        view.displayBills(bills);
        view.waitForEnter();
    }

    private void viewAllStandingOrders() {
        view.displaySectionHeader("ALL STANDING ORDERS");
        List<StandingOrder> orders = this.model.getStandingOrderDAO().getEntities();
        view.displayStandingOrders(orders);
        view.waitForEnter();
    }

    private void createUser() {
        view.displaySectionHeader("CREATE USER");
        
        view.showMessage("[#] ", "User Types:");
        view.showMessage("[#] ", "1. Person");
        view.showMessage("[#] ", "2. Business");
        String typeChoice = view.getInput("Enter type: ");
        
        ebanking.model.enums.UserType userType;
        switch (typeChoice) {
            case "1":
                userType = ebanking.model.enums.UserType.PERSON;
                break;
            case "2":
                userType = ebanking.model.enums.UserType.BUSINESS;
                break;
            default:
                view.showMessage("[-] ", "Invalid type.");
                view.waitForEnter();
                return;
        }
        
        String username = view.getInput("Enter username: ");
        if (username.isEmpty()) {
            view.showMessage("[-] ", "Username cannot be empty.");
            view.waitForEnter();
            return;
        }
        
        String password = view.getInput("Enter password: ");
        if (password.isEmpty()) {
            view.showMessage("[-] ", "Password cannot be empty.");
            view.waitForEnter();
            return;
        }
        
        User newUser = null;
        if (userType == ebanking.model.enums.UserType.PERSON) {
            String firstName = view.getInput("Enter first name: ");
            String lastName = view.getInput("Enter last name: ");
            
            if (firstName.isEmpty() || lastName.isEmpty()) {
                view.showMessage("[-] ", "First name and last name cannot be empty.");
                view.waitForEnter();
                return;
            }
            
            newUser = this.model.createUser(username, password, userType, firstName, lastName);
        } else {
            String businessName = view.getInput("Enter business name: ");
            
            if (businessName.isEmpty()) {
                view.showMessage("[-] ", "Business name cannot be empty.");
                view.waitForEnter();
                return;
            }
            
            newUser = this.model.createUser(username, password, userType, businessName);
        }
        
        if (newUser != null) {
            this.model.getUserDAO().save();
            view.showMessage("[+] ", "User created successfully!");
            view.showMessage("[#] ", "User ID: " + newUser.getUserId());
        } else {
            view.showMessage("[-] ", "Failed to create user. Username may already exist.");
        }
        view.waitForEnter();
    }
    
    private void deleteUser() {
        view.displaySectionHeader("DELETE USER");
        
        // Get all non-admin users
        List<User> users = new ArrayList<>();
        List<User> allUsers = model.getUserDAO().getEntities();
        
        for (User user : allUsers) {
            if (user.getUserType() != ebanking.model.enums.UserType.ADMIN) {
                users.add(user);
            }
        }
        
        if (users.isEmpty()) {
            view.showMessage("[!] ", "No users to delete.");
            view.waitForEnter();
            return;
        }
        
        view.displayUsers(users);
        String userId = view.getInput("\nEnter user ID to delete: ");
        
        User userToDelete = null;
        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                userToDelete = user;
                break;
            }
        }
        
        if (userToDelete == null) {
            view.showMessage("[-] ", "User not found.");
            view.waitForEnter();
            return;
        }
        
        if (userToDelete.getUserType() == ebanking.model.enums.UserType.ADMIN) {
            view.showMessage("[-] ", "Cannot delete admin users.");
            view.waitForEnter();
            return;
        }
        
        view.showMessage("[!] ", "WARNING: This will delete the user and all their:");
        view.showMessage("[!] ", "- Accounts");
        view.showMessage("[!] ", "- Bills");
        view.showMessage("[!] ", "- Standing Orders");
        view.showMessage("[!] ", "This action cannot be undone.");
        
        String confirm = view.getInput("\nAre you sure? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            boolean success = this.model.deleteUser(userId);
            if (success) {
                view.showMessage("[+] ", "User deleted successfully.");
            } else {
                view.showMessage("[-] ", "Failed to delete user.");
                view.showMessage("[!] ", "Possible reason: User has unpaid bills or issued unpaid bills.");
            }
        } else {
            view.showMessage("[#] ", "Deletion cancelled.");
        }
        view.waitForEnter();
    }

    private void runSimulation() {
        view.displaySectionHeader("RUN SIMULATION");
        
        try {
            LocalDate systemDate = model.getSystemDate();
            view.showMessage("[#] ", "Current system date: " + systemDate);
            
            String startDateInput = view.getInput("Enter start date (YYYY-MM-DD) or press Enter to use system date: ");
            LocalDate startDate = systemDate;
            
            if (!startDateInput.trim().isEmpty()) {
                startDate = LocalDate.parse(startDateInput);
                
                if (startDate.isBefore(systemDate)) {
                    view.showMessage("[-] ", "Start date cannot be before current system date (" + systemDate + ").");
                    view.waitForEnter();
                    return;
                }
            }
            
            int days = Integer.parseInt(view.getInput("Enter number of days to simulate: "));
            
            if (days <= 0 || days > 3650) {
                view.showMessage("[-] ", "Days must be between 1 and 3650.");
                view.waitForEnter();
                return;
            }
            
            view.showMessage("\n[#] ", "Starting simulation from: " + startDate + "\n");
            view.showMessage("[#] ", "Simulating " + days + " days...\n");
            
            SimulationService simulation = model.getSimulationService();
            simulation.runSimulation(startDate, days);
            
            // Save all changes
            this.model.getAccountDAO().save();
            this.model.getBillDAO().save();
            this.model.getStandingOrderDAO().save();
            
            view.showMessage("[+] ", "\nSimulation completed successfully!");
            
        } catch (NumberFormatException e) {
            view.showMessage("[-] ", "Invalid number of days.");
        }
        view.waitForEnter();
    }
    
    private void setSystemDate() {
        view.displaySectionHeader("SET SYSTEM DATE");
        view.showMessage("[#] ", "Current system date: " + model.getSystemDate());
        
        try {
            String dateInput = view.getInput("\nEnter new date (YYYY-MM-DD): ");
            LocalDate newDate = LocalDate.parse(dateInput);
            
            model.setSystemDate(newDate);
            view.showMessage("[+] ", "System date updated successfully!");
        } catch (Exception e) {
            view.showMessage("[-] ", "Invalid date format. Use YYYY-MM-DD.");
        }
        view.waitForEnter();
    }
    
    private void clearAllData() {
        view.displaySectionHeader("CLEAR ALL DATA");
        view.showMessage("[!] ", "WARNING: This will delete ALL users (except admins), accounts, bills, and standing orders!");
        
        String confirmation = view.getInput("Type 'YES' to confirm: ");
        
        if (confirmation.equals("YES")) {
            model.clearAllData();
            view.showMessage("[+] ", "All data cleared successfully (admin users preserved).");
        } else {
            view.showMessage("[-] ", "Operation cancelled.");
        }
        view.waitForEnter();
    }
}