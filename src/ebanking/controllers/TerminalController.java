package ebanking.controllers;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.dao.AccountDAO;
import ebanking.model.dao.BillDAO;
import ebanking.model.dao.StandingOrderDAO;
import ebanking.model.dao.UserDAO;
import ebanking.model.enums.OrderType;
import ebanking.model.orders.StandingOrder;
import ebanking.model.services.AuthenticationService;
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
import java.util.stream.Collectors;

public class TerminalController {

    private BankService bankService;
    private TerminalView view;
    private AuthenticationService authService;
    private UserDAO userDAO;
    private AccountDAO accountDAO;
    private BillDAO billDAO;
    private StandingOrderDAO standingOrderDAO;
    
    private User currentUser;

    public TerminalController() {
        this.bankService = BankService.getInstance();
        this.view = new TerminalView();
        this.authService = AuthenticationService.getInstance();
        this.userDAO = UserDAO.getInstance();
        this.accountDAO = AccountDAO.getInstance();
        this.billDAO = BillDAO.getInstance();
        this.standingOrderDAO = StandingOrderDAO.getInstance();
    }

    public void start() {
        view.displayWelcome();
        mainLoop();
    }

    // ==================== HELPER METHODS ====================
    
    private Account findAccountByNumber(String accountNumber) {
        return accountDAO.getEntities().stream()
                .filter(acc -> acc.getAccountNumber().equals(accountNumber))
                .findFirst()
                .orElse(null);
    }
    
    private User findUserByUsername(String username) {
        return userDAO.getEntities().stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }
    
    private Bill findBillById(String billId) {
        return billDAO.getEntities().stream()
                .filter(bill -> bill.getBillId().equals(billId))
                .findFirst()
                .orElse(null);
    }
    
    private void deleteAccount(Account account) {
        accountDAO.getEntities().remove(account);
    }

    // ==================== MAIN LOOP ====================

    private void mainLoop() {
        boolean running = true;
        while (running) {
            view.displayLoginMenu();
            String choice = view.getInput("Enter your choice: ");
            
            switch (choice) {
                case "1":
                    handleLogin();
                    break;
                case "2":
                    view.displayMessage("Thank you for using Bank of TUC!");
                    running = false;
                    break;
                default:
                    view.displayError("Invalid choice. Please try again.");
                    view.waitForEnter();
            }
        }
        view.close();
    }

    private void handleLogin() {
        view.displaySectionHeader("LOGIN");
        String username = view.getInput("Username: ");
        String password = view.getInput("Password: ");
        
        boolean loginSuccess = authService.login(username, password);
        
        if (!loginSuccess) {
            view.displayError("Invalid credentials. Please try again.");
            view.waitForEnter();
            return;
        }
        
        currentUser = authService.getSessionUser();
        view.displaySuccess("Welcome, " + username + "!");
        view.waitForEnter();
        
        // Route to appropriate menu based on user type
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
        
        // Logout
        currentUser = null;
    }

    // ==================== PERSON MENU ====================
    
    private void handlePersonMenu() {
        boolean inMenu = true;
        while (inMenu) {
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
                    view.displayMessage("Logging out...");
                    inMenu = false;
                    break;
                default:
                    view.displayError("Invalid choice. Please try again.");
                    view.waitForEnter();
            }
        }
    }

    // ==================== BUSINESS MENU ====================
    
    private void handleBusinessMenu() {
        boolean inMenu = true;
        while (inMenu) {
            view.displayBusinessMenu(((Business) currentUser).getBusinessName());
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
                    createBill();
                    break;
                case "10":
                    createStandingOrder();
                    break;
                case "11":
                    view.displayMessage("Logging out...");
                    inMenu = false;
                    break;
                default:
                    view.displayError("Invalid choice. Please try again.");
                    view.waitForEnter();
            }
        }
    }

    // ==================== ADMIN MENU ====================
    
    private void handleAdminMenu() {
        boolean inMenu = true;
        while (inMenu) {
            view.displayAdminMenu();
            String choice = view.getInput("Enter your choice: ");
            
            switch (choice) {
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
                    runSimulation();
                    break;
                case "6":
                    view.displayMessage("Logging out...");
                    inMenu = false;
                    break;
                default:
                    view.displayError("Invalid choice. Please try again.");
                    view.waitForEnter();
            }
        }
    }

    // ==================== ACCOUNT OPERATIONS ====================
    
    private void viewMyAccounts() {
        view.displaySectionHeader("MY ACCOUNTS");
        List<Account> accounts = accountDAO.getEntities().stream()
                .filter(acc -> acc.getOwner().getUserId().equals(currentUser.getUserId()))
                .collect(Collectors.toList());
        view.displayAccounts(accounts);
        view.waitForEnter();
    }

    private void createNewAccount() {
        view.displaySectionHeader("CREATE NEW ACCOUNT");
        
        String initialAmountStr = view.getInput("Enter initial deposit amount: €");
        try {
            double initialAmount = Double.parseDouble(initialAmountStr);
            
            if (initialAmount < 0) {
                view.displayError("Initial amount cannot be negative.");
                view.waitForEnter();
                return;
            }
            
            // Set current user in auth service
            authService.setSessionUser(currentUser);
            Account newAccount = bankService.createUserAccount(initialAmount);
            
            if (newAccount != null) {
                accountDAO.save();
                view.displaySuccess("Account created successfully!");
                view.displayMessage("Account Number: " + newAccount.getAccountNumber());
            } else {
                view.displayError("Failed to create account.");
            }
        } catch (NumberFormatException e) {
            view.displayError("Invalid amount.");
        }
        view.waitForEnter();
    }

    private void deleteAccount() {
        view.displaySectionHeader("DELETE ACCOUNT");
        
        List<Account> accounts = accountDAO.getEntities().stream()
                .filter(acc -> acc.getOwner().getUserId().equals(currentUser.getUserId()))
                .collect(Collectors.toList());
        
        if (accounts.isEmpty()) {
            view.displayWarning("No accounts to delete.");
            view.waitForEnter();
            return;
        }
        
        view.displayAccounts(accounts);
        String accountNumber = view.getInput("\nEnter account number to delete: ");
        
        Account account = findAccountByNumber(accountNumber);
        if (account == null || !account.getOwner().getUserId().equals(currentUser.getUserId())) {
            view.displayError("Account not found or access denied.");
            view.waitForEnter();
            return;
        }
        
        if (account.getBalance() > 0) {
            view.displayError("Cannot delete account with positive balance.");
            view.waitForEnter();
            return;
        }
        
        String confirm = view.getInput("Are you sure? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            deleteAccount(account);
            accountDAO.save();
            view.displaySuccess("Account deleted successfully.");
        } else {
            view.displayMessage("Deletion cancelled.");
        }
        view.waitForEnter();
    }

    private void viewAccountStatements() {
        view.displaySectionHeader("ACCOUNT STATEMENTS");
        
        List<Account> accounts = accountDAO.getEntities().stream()
                .filter(acc -> acc.getOwner().getUserId().equals(currentUser.getUserId()))
                .collect(Collectors.toList());
        
        if (accounts.isEmpty()) {
            view.displayWarning("No accounts found.");
            view.waitForEnter();
            return;
        }
        
        view.displayAccounts(accounts);
        String accountNumber = view.getInput("\nEnter account number: ");
        
        Account account = findAccountByNumber(accountNumber);
        if (account == null || !account.getOwner().getUserId().equals(currentUser.getUserId())) {
            view.displayError("Account not found or access denied.");
            view.waitForEnter();
            return;
        }
        
        // Sort statements by date and time (most recent first)
        List<Statement> sortedStatements = new ArrayList<>(account.getStatements());
        sortedStatements.sort((s1, s2) -> {
            int dateCompare = s2.getDate().compareTo(s1.getDate());
            if (dateCompare != 0) return dateCompare;
            return s2.getTime().compareTo(s1.getTime());
        });
        
        view.displayStatements(sortedStatements, account);
        view.waitForEnter();
    }

    // ==================== TRANSACTION OPERATIONS ====================
    
    private void handleDeposit() {
        view.displaySectionHeader("DEPOSIT");
        
        List<Account> accounts = accountDAO.getEntities().stream()
                .filter(acc -> acc.getOwner().getUserId().equals(currentUser.getUserId()))
                .collect(Collectors.toList());
        
        if (accounts.isEmpty()) {
            view.displayWarning("No accounts found.");
            view.waitForEnter();
            return;
        }
        
        view.displayAccounts(accounts);
        String accountNumber = view.getInput("\nEnter account number: ");
        
        Account account = findAccountByNumber(accountNumber);
        if (account == null || !account.getOwner().getUserId().equals(currentUser.getUserId())) {
            view.displayError("Account not found or access denied.");
            view.waitForEnter();
            return;
        }
        
        try {
            double amount = Double.parseDouble(view.getInput("Enter amount to deposit: €"));
            
            if (amount <= 0) {
                view.displayError("Amount must be positive.");
                view.waitForEnter();
                return;
            }
            
            String description = view.getInput("Enter description (optional): ");
            if (description.isEmpty()) {
                description = "Deposit";
            }
            
            boolean success = bankService.initiateDeposit(account, amount, description);
            if (success) {
                accountDAO.save();
                view.displaySuccess("Deposit successful!");
                view.displayMessage("New balance: €" + String.format("%.2f", account.getBalance()));
            } else {
                view.displayError("Deposit failed.");
            }
        } catch (NumberFormatException e) {
            view.displayError("Invalid amount.");
        }
        view.waitForEnter();
    }

    private void handleWithdrawal() {
        view.displaySectionHeader("WITHDRAWAL");
        
        List<Account> accounts = accountDAO.getEntities().stream()
                .filter(acc -> acc.getOwner().getUserId().equals(currentUser.getUserId()))
                .collect(Collectors.toList());
        
        if (accounts.isEmpty()) {
            view.displayWarning("No accounts found.");
            view.waitForEnter();
            return;
        }
        
        view.displayAccounts(accounts);
        String accountNumber = view.getInput("\nEnter account number: ");
        
        Account account = findAccountByNumber(accountNumber);
        if (account == null || !account.getOwner().getUserId().equals(currentUser.getUserId())) {
            view.displayError("Account not found or access denied.");
            view.waitForEnter();
            return;
        }
        
        try {
            double amount = Double.parseDouble(view.getInput("Enter amount to withdraw: €"));
            
            if (amount <= 0) {
                view.displayError("Amount must be positive.");
                view.waitForEnter();
                return;
            }
            
            if (amount > account.getBalance()) {
                view.displayError("Insufficient funds.");
                view.waitForEnter();
                return;
            }
            
            String description = view.getInput("Enter description (optional): ");
            if (description.isEmpty()) {
                description = "Withdrawal";
            }
            
            boolean success = bankService.initiateWithdrawal(account, amount, description);
            if (success) {
                accountDAO.save();
                view.displaySuccess("Withdrawal successful!");
                view.displayMessage("New balance: €" + String.format("%.2f", account.getBalance()));
            } else {
                view.displayError("Withdrawal failed.");
            }
        } catch (NumberFormatException e) {
            view.displayError("Invalid amount.");
        }
        view.waitForEnter();
    }

    private void handleSimpleTransfer() {
        view.displaySectionHeader("SIMPLE TRANSFER");
        
        List<Account> accounts = accountDAO.getEntities().stream()
                .filter(acc -> acc.getOwner().getUserId().equals(currentUser.getUserId()))
                .collect(Collectors.toList());
        
        if (accounts.isEmpty()) {
            view.displayWarning("No accounts found.");
            view.waitForEnter();
            return;
        }
        
        view.displayAccounts(accounts);
        String sourceAccountNumber = view.getInput("\nEnter source account number: ");
        
        Account sourceAccount = findAccountByNumber(sourceAccountNumber);
        if (sourceAccount == null || !sourceAccount.getOwner().getUserId().equals(currentUser.getUserId())) {
            view.displayError("Source account not found or access denied.");
            view.waitForEnter();
            return;
        }
        
        String destinationAccountNumber = view.getInput("Enter destination account number: ");
        Account destinationAccount = findAccountByNumber(destinationAccountNumber);
        
        if (destinationAccount == null) {
            view.displayError("Destination account not found.");
            view.waitForEnter();
            return;
        }
        
        if (sourceAccountNumber.equals(destinationAccountNumber)) {
            view.displayError("Cannot transfer to the same account.");
            view.waitForEnter();
            return;
        }
        
        try {
            double amount = Double.parseDouble(view.getInput("Enter amount to transfer: €"));
            
            if (amount <= 0) {
                view.displayError("Amount must be positive.");
                view.waitForEnter();
                return;
            }
            
            if (amount > sourceAccount.getBalance()) {
                view.displayError("Insufficient funds.");
                view.waitForEnter();
                return;
            }
            
            String description = view.getInput("Enter description (optional): ");
            if (description.isEmpty()) {
                description = "Simple Transfer";
            }
            
            boolean success = bankService.initiateSimpleTransfer(sourceAccount, destinationAccount, amount, description);
            if (success) {
                accountDAO.save();
                view.displaySuccess("Transfer successful!");
                view.displayMessage("New balance: €" + String.format("%.2f", sourceAccount.getBalance()));
            } else {
                view.displayError("Transfer failed.");
            }
        } catch (NumberFormatException e) {
            view.displayError("Invalid amount.");
        }
        view.waitForEnter();
    }

    private void handleInterBankTransfer() {
        view.displaySectionHeader("INTER-BANK TRANSFER");
        
        List<Account> accounts = accountDAO.getEntities().stream()
                .filter(acc -> acc.getOwner().getUserId().equals(currentUser.getUserId()))
                .collect(Collectors.toList());
        
        if (accounts.isEmpty()) {
            view.displayWarning("No accounts found.");
            view.waitForEnter();
            return;
        }
        
        view.displayAccounts(accounts);
        String accountNumber = view.getInput("\nEnter source account number: ");
        
        Account account = findAccountByNumber(accountNumber);
        if (account == null || !account.getOwner().getUserId().equals(currentUser.getUserId())) {
            view.displayError("Account not found or access denied.");
            view.waitForEnter();
            return;
        }
        
        String destinationIban = view.getInput("Enter destination IBAN: ");
        
        try {
            double amount = Double.parseDouble(view.getInput("Enter amount to transfer: €"));
            
            if (amount <= 0) {
                view.displayError("Amount must be positive.");
                view.waitForEnter();
                return;
            }
            
            if (amount > account.getBalance()) {
                view.displayError("Insufficient funds.");
                view.waitForEnter();
                return;
            }
            
            String description = view.getInput("Enter description (optional): ");
            if (description.isEmpty()) {
                description = "Inter-Bank Transfer";
            }
            
            boolean success = bankService.initiateInterBankTransfer(account, destinationIban, amount, description);
            if (success) {
                accountDAO.save();
                view.displaySuccess("Transfer successful!");
                view.displayMessage("New balance: €" + String.format("%.2f", account.getBalance()));
            } else {
                view.displayError("Transfer failed.");
            }
        } catch (NumberFormatException e) {
            view.displayError("Invalid amount.");
        }
        view.waitForEnter();
    }

    // ==================== BILL OPERATIONS ====================
    
    private void viewMyBills() {
        view.displaySectionHeader("MY BILLS");
        
        List<Bill> bills = billDAO.getEntities().stream()
                .filter(bill -> bill.getPayerUserId().equals(currentUser.getUserId()))
                .collect(Collectors.toList());
        
        view.displayBills(bills);
        view.waitForEnter();
    }

    private void payBill() {
        view.displaySectionHeader("PAY BILL");
        
        List<Bill> unpaidBills = billDAO.getEntities().stream()
                .filter(bill -> bill.getPayerUserId().equals(currentUser.getUserId()) && !bill.getIsPaid())
                .collect(Collectors.toList());
        
        if (unpaidBills.isEmpty()) {
            view.displayWarning("No unpaid bills found.");
            view.waitForEnter();
            return;
        }
        
        view.displayBills(unpaidBills);
        
        String billId = view.getInput("\nEnter bill ID to pay: ");
        Bill bill = findBillById(billId);
        
        if (bill == null || !bill.getPayerUserId().equals(currentUser.getUserId())) {
            view.displayError("Bill not found or access denied.");
            view.waitForEnter();
            return;
        }
        
        if (bill.getIsPaid()) {
            view.displayError("Bill already paid.");
            view.waitForEnter();
            return;
        }
        
        List<Account> accounts = accountDAO.getEntities().stream()
                .filter(acc -> acc.getOwner().getUserId().equals(currentUser.getUserId()))
                .collect(Collectors.toList());
        
        if (accounts.isEmpty()) {
            view.displayWarning("No accounts found.");
            view.waitForEnter();
            return;
        }
        
        view.displayAccounts(accounts);
        String accountNumber = view.getInput("\nEnter account number to pay from: ");
        
        Account account = findAccountByNumber(accountNumber);
        if (account == null || !account.getOwner().getUserId().equals(currentUser.getUserId())) {
            view.displayError("Account not found or access denied.");
            view.waitForEnter();
            return;
        }
        
        if (account.getBalance() < bill.getAmount()) {
            view.displayError("Insufficient funds.");
            view.waitForEnter();
            return;
        }
        
        boolean success = bankService.initiateBillPayment(bill, account);
        if (success) {
            bill.setIsPaid(true);
            accountDAO.save();
            billDAO.save();
            view.displaySuccess("Bill paid successfully!");
        } else {
            view.displayError("Payment failed.");
        }
        view.waitForEnter();
    }

    private void createBill() {
        view.displaySectionHeader("CREATE BILL");
        
        if (!(currentUser instanceof Business)) {
            view.displayError("Only businesses can create bills.");
            view.waitForEnter();
            return;
        }
        
        String payerUsername = view.getInput("Enter payer username: ");
        User payer = findUserByUsername(payerUsername);
        
        if (payer == null || !(payer instanceof Person)) {
            view.displayError("Payer not found or is not a person.");
            view.waitForEnter();
            return;
        }
        
        try {
            double amount = Double.parseDouble(view.getInput("Enter bill amount: €"));
            
            if (amount <= 0) {
                view.displayError("Amount must be positive.");
                view.waitForEnter();
                return;
            }
            
            String dueDateStr = view.getInput("Enter due date (YYYY-MM-DD): ");
            
            // Set current user in auth service for BankService method
            authService.setSessionUser(currentUser);
            Bill bill = bankService.createNewBill(amount, payer.getUserId(), dueDateStr);
            
            if (bill != null) {
                billDAO.save();
                view.displaySuccess("Bill created successfully!");
                view.displayMessage("Bill ID: " + bill.getBillId());
            } else {
                view.displayError("Failed to create bill.");
            }
        } catch (Exception e) {
            view.displayError("Invalid input: " + e.getMessage());
        }
        view.waitForEnter();
    }

    // ==================== STANDING ORDER OPERATIONS ====================
    
    private void createStandingOrder() {
        view.displaySectionHeader("CREATE STANDING ORDER");
        
        List<Account> accounts = accountDAO.getEntities().stream()
                .filter(acc -> acc.getOwner().getUserId().equals(currentUser.getUserId()))
                .collect(Collectors.toList());
        
        if (accounts.isEmpty()) {
            view.displayWarning("No accounts found.");
            view.waitForEnter();
            return;
        }
        
        view.displayMessage("Order Types:");
        view.displayMessage("1. Simple Transfer (Internal)");
        view.displayMessage("2. Inter-Bank Transfer");
        view.displayMessage("3. Bill Payment");
        String typeChoice = view.getInput("Enter type: ");
        
        OrderType orderType;
        switch (typeChoice) {
            case "1":
                orderType = OrderType.SIMPLE_TRANSFER;
                break;
            case "2":
                orderType = OrderType.INTERBANK_TRANSFER;
                break;
            case "3":
                orderType = OrderType.BILL_PAYMENT;
                break;
            default:
                view.displayError("Invalid type.");
                view.waitForEnter();
                return;
        }
        
        view.displayAccounts(accounts);
        String sourceAccountNumber = view.getInput("\nEnter source account number: ");
        
        Account sourceAccount = findAccountByNumber(sourceAccountNumber);
        if (sourceAccount == null || !sourceAccount.getOwner().getUserId().equals(currentUser.getUserId())) {
            view.displayError("Account not found or access denied.");
            view.waitForEnter();
            return;
        }
        
        try {
            double amount = Double.parseDouble(view.getInput("Enter amount: €"));
            
            if (amount <= 0) {
                view.displayError("Amount must be positive.");
                view.waitForEnter();
                return;
            }
            
            String description = view.getInput("Enter description: ");
            
            String startDateStr = view.getInput("Enter start date (YYYY-MM-DD): ");
            LocalDate startDate = LocalDate.parse(startDateStr);
            
            int frequency = Integer.parseInt(view.getInput("Enter frequency (days): "));
            
            if (frequency <= 0) {
                view.displayError("Frequency must be positive.");
                view.waitForEnter();
                return;
            }
            
            // Set current user in auth service
            authService.setSessionUser(currentUser);
            StandingOrder order = null;
            
            if (orderType == OrderType.SIMPLE_TRANSFER) {
                String destinationAccountNumber = view.getInput("Enter destination account number: ");
                Account destAccount = findAccountByNumber(destinationAccountNumber);
                if (destAccount == null) {
                    view.displayError("Destination account not found.");
                    view.waitForEnter();
                    return;
                }
                if (sourceAccountNumber.equals(destinationAccountNumber)) {
                    view.displayError("Cannot create order to the same account.");
                    view.waitForEnter();
                    return;
                }
                order = bankService.createNewStandingOrder(sourceAccount, destAccount, amount, description, startDate, frequency);
                
            } else if (orderType == OrderType.INTERBANK_TRANSFER) {
                String destinationIban = view.getInput("Enter destination IBAN: ");
                order = bankService.createInterbankStandingOrder(sourceAccount, destinationIban, amount, description, startDate, frequency);
                
            } else if (orderType == OrderType.BILL_PAYMENT) {
                // Bill payment
                List<Bill> unpaidBills = billDAO.getEntities().stream()
                        .filter(bill -> bill.getPayerUserId().equals(currentUser.getUserId()) && !bill.getIsPaid())
                        .collect(Collectors.toList());
                
                if (unpaidBills.isEmpty()) {
                    view.displayWarning("No unpaid bills found.");
                    view.waitForEnter();
                    return;
                }
                
                view.displayBills(unpaidBills);
                String billId = view.getInput("\nEnter bill ID: ");
                
                Bill bill = findBillById(billId);
                if (bill == null || !bill.getPayerUserId().equals(currentUser.getUserId())) {
                    view.displayError("Bill not found or access denied.");
                    view.waitForEnter();
                    return;
                }
                
                // For bill payment, destination is the issuer's account
                Account issuerAccount = accountDAO.getEntities().stream()
                        .filter(acc -> acc.getOwner().getUserId().equals(bill.getIssuer().getUserId()))
                        .findFirst()
                        .orElse(null);
                
                if (issuerAccount == null) {
                    view.displayError("Issuer account not found.");
                    view.waitForEnter();
                    return;
                }
                order = bankService.createRecurringPaymentOrder(sourceAccount, issuerAccount, amount, description, startDate, frequency);
            }
            
            if (order != null) {
                standingOrderDAO.save();
                view.displaySuccess("Standing order created successfully!");
                view.displayMessage("Order ID: " + order.getOrderId());
            } else {
                view.displayError("Failed to create standing order.");
            }
        } catch (Exception e) {
            view.displayError("Invalid input: " + e.getMessage());
        }
        view.waitForEnter();
    }

    // ==================== ADMIN OPERATIONS ====================
    
    private void viewAllUsers() {
        view.displaySectionHeader("ALL USERS");
        List<User> users = userDAO.getEntities();
        view.displayUsers(users);
        view.waitForEnter();
    }

    private void viewAllAccounts() {
        view.displaySectionHeader("ALL ACCOUNTS");
        List<Account> accounts = accountDAO.getEntities();
        view.displayAccounts(accounts);
        view.waitForEnter();
    }

    private void viewAllBills() {
        view.displaySectionHeader("ALL BILLS");
        List<Bill> bills = billDAO.getEntities();
        view.displayBills(bills);
        view.waitForEnter();
    }

    private void viewAllStandingOrders() {
        view.displaySectionHeader("ALL STANDING ORDERS");
        List<StandingOrder> orders = standingOrderDAO.getEntities();
        view.displayStandingOrders(orders);
        view.waitForEnter();
    }

    private void runSimulation() {
        view.displaySectionHeader("RUN SIMULATION");
        
        try {
            int days = Integer.parseInt(view.getInput("Enter number of days to simulate: "));
            
            if (days <= 0 || days > 3650) {
                view.displayError("Days must be between 1 and 3650.");
                view.waitForEnter();
                return;
            }
            
            view.displayMessage("\nStarting simulation for " + days + " days...\n");
            
            SimulationService simulation = bankService.getSimulationService();
            simulation.runSimulation(LocalDate.now(), days);
            
            // Save all changes
            accountDAO.save();
            billDAO.save();
            standingOrderDAO.save();
            
            view.displaySuccess("\nSimulation completed successfully!");
            
        } catch (NumberFormatException e) {
            view.displayError("Invalid number of days.");
        }
        view.waitForEnter();
    }
}