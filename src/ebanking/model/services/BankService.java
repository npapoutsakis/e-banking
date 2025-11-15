package ebanking.model.services;

import ebanking.model.accounts.Account;
import ebanking.model.accounts.BusinessAccount;
import ebanking.model.accounts.PersonalAccount;
import ebanking.model.bill.Bill;
import ebanking.model.bill.BillBuilder;
import ebanking.model.dao.AccountDAO;
import ebanking.model.dao.BillDAO;
import ebanking.model.dao.StandingOrderDAO;
import ebanking.model.dao.UserDAO;
import ebanking.model.enums.UserType;
import ebanking.model.orders.StandingOrder;
import ebanking.model.statement.Statement;
import ebanking.model.transactions.Transaction;
import ebanking.model.transactions.TransactionFactory;
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Main Model Class
public class BankService {
    private static BankService instance;

    // DAOs
    private final UserDAO userDAO;
    private final AccountDAO accountDAO;
    private final BillDAO billDAO;
    private final StandingOrderDAO standingOrderDAO;

    // Services
    private final IdGenerator idService;
    private final AuthenticationService authService;
    private final SimulationService simulationService;
    
    // System Clock - Global date tracker
    private LocalDate systemDate;


    // Singleton, only one instance of BankService
    private BankService() {
        // initialise DAOs
        this.userDAO = UserDAO.getInstance();
        this.accountDAO = AccountDAO.getInstance();
        this.billDAO = BillDAO.getInstance();
        this.standingOrderDAO = StandingOrderDAO.getInstance();

        // initialise Services
        this.idService = IdGenerator.getInstance();
        this.authService = AuthenticationService.getInstance();
        this.simulationService = new SimulationService();
        
        // Load system date from file (or use current date if file doesn't exist)
        loadSystemDate();
    }


    // Get instance method
    public static BankService getInstance() {
        if (instance == null) {
            instance = new BankService();
        }
        return instance;
    }


    //--------------- Setters & Getters ---------------
    public UserDAO getUserDAO() {
        return this.userDAO;
    }
    public AccountDAO getAccountDAO() {
        return this.accountDAO;
    }
    public BillDAO getBillDAO() {
        return this.billDAO;
    }
    public StandingOrderDAO getStandingOrderDAO() {
        return this.standingOrderDAO;
    }
    public IdGenerator getIdService() {
        return this.idService;
    }
    public AuthenticationService getAuthService() {
        return this.authService;
    }
    public SimulationService getSimulationService() {
        return this.simulationService;
    }
    
    // System Date Management
    public LocalDate getSystemDate() {
        return this.systemDate;
    }
    
    public void setSystemDate(LocalDate date) {
        this.systemDate = date;
        // Update admin user object with new system date
        updateAdminSystemDate();
    }
    
    public void advanceSystemDate(int days) {
        this.systemDate = this.systemDate.plusDays(days);
        // Update admin user object with new system date
        updateAdminSystemDate();
    }
    
    // Update all admin users with current system date
    private void updateAdminSystemDate() {
        try {
            for (User user : this.userDAO.getEntities()) {
                if (user instanceof ebanking.model.users.Admin) {
                    ebanking.model.users.Admin admin = (ebanking.model.users.Admin) user;
                    admin.setSystemDate(this.systemDate.toString());
                }
            }
        } catch (Exception e) {
            // Silently ignore - don't disrupt simulation
        }
    }
    
    // Load system date from admin user
    private void loadSystemDate() {
        try {
            // Find the first admin user
            for (User user : this.userDAO.getEntities()) {
                if (user instanceof ebanking.model.users.Admin) {
                    ebanking.model.users.Admin admin = (ebanking.model.users.Admin) user;
                    String dateStr = admin.getSystemDate();
                    if (dateStr != null && !dateStr.isEmpty()) {
                        this.systemDate = LocalDate.parse(dateStr);
                        System.out.println("System date loaded: " + this.systemDate);
                        return;
                    }
                }
            }
            // If no admin found or no date set, use current date
            this.systemDate = LocalDate.now();
        } catch (Exception e) {
            System.err.println("Warning: Could not load system date, using current date");
            this.systemDate = LocalDate.now();
        }
    }
    
    // Save system date to admin user
    private void saveSystemDate() {
        try {
            // Update all admin users with current system date
            for (User user : this.userDAO.getEntities()) {
                if (user instanceof ebanking.model.users.Admin) {
                    ebanking.model.users.Admin admin = (ebanking.model.users.Admin) user;
                    admin.setSystemDate(this.systemDate.toString());
                }
            }
        } catch (Exception e) {
            System.err.println("Warning: Could not save system date");
        }
    }


    //------------ BANK SYSTEM METHODS -------------

    // 1. User Related Methods
    // 1.1 Login
    public boolean login(String username, String password) {
        return this.authService.login(username, password);
    }

    // 1.2 Logout
    public void logout() {
        this.authService.logout();
    }

    // 1.3 Check if User is Logged In
    public boolean isLoggedIn() {
        return this.authService.isUserLoggedIn();
    }

    // 1.4 Get Current Logged In User
    public User getCurrentUser() {
        return this.authService.getSessionUser();
    }

    // 1.5 Create New User (Admin Only)
    public User createUser(String username, String password, UserType userType, String... extraInfo) {
        // Check if admin is logged in
        User currentUser = this.getCurrentUser();
        if (currentUser == null || currentUser.getUserType() != UserType.ADMIN) {
            return null; // Only admin can create users
        }

        // Check if username already exists
        for (User user : this.userDAO.getEntities()) {
            if (user.getUsername().equals(username)) {
                return null; // Username already exists
            }
        }

        // Generate new user ID
        String userId = this.idService.generateUserID();

        User newUser = null;
        switch (userType) {
            case PERSON -> {
                String firstName = (extraInfo.length > 0) ? extraInfo[0] : "Unknown";
                String lastName = (extraInfo.length > 1) ? extraInfo[1] : "User";
                newUser = new Person(userId, username, password, firstName, lastName);
            }
            case BUSINESS -> {
                String businessName = (extraInfo.length > 0) ? extraInfo[0] : "Unknown Business";
                newUser = new Business(userId, username, password, businessName);
            }
            default -> {
                return null; // Cannot create ADMIN users
            }
        }

        if (newUser != null) {
            this.userDAO.insert(newUser);
        }
        return newUser;
    }

    // 1.6 Delete User (Admin Only)
    public boolean deleteUser(String userId) {
        try {
            // Check if admin is logged in
            User currentUser = this.getCurrentUser();
            if (currentUser == null || currentUser.getUserType() != UserType.ADMIN) {
                return false; // Only admin can delete users
            }

            // Validate input
            if (userId == null || userId.trim().isEmpty()) {
                return false;
            }

            // Find user
            User userToDelete = this.userDAO.getEntity(userId);
            if (userToDelete == null) {
                return false; // User not found
            }

            // Cannot delete admin users
            if (userToDelete.getUserType() == UserType.ADMIN) {
                return false;
            }
            
            // Check for unpaid bills if user is a person (payer)
            if (userToDelete.getUserType() == UserType.PERSON) {
                int unpaidCount = 0;
                for (Bill bill : this.billDAO.getEntities()) {
                    if (bill != null && bill.getPayerUserId() != null) {
                        if (bill.getPayerUserId().equals(userId) && !bill.getIsPaid()) {
                            unpaidCount++;
                        }
                    }
                }
                if (unpaidCount > 0) {
                    System.out.println("[ERROR] Cannot delete user: User has " + unpaidCount + " unpaid bill(s)");
                    System.out.println("   Please pay all bills before deleting this user.");
                    return false;
                }
            }
            
            // Check for unpaid bills if user is a business (issuer)
            if (userToDelete.getUserType() == UserType.BUSINESS) {
                int unpaidCount = 0;
                for (Bill bill : this.billDAO.getEntities()) {
                    if (bill != null && bill.getIssuer() != null) {
                        if (bill.getIssuer().getUserId().equals(userId) && !bill.getIsPaid()) {
                            unpaidCount++;
                        }
                    }
                }
                if (unpaidCount > 0) {
                    System.out.println("[ERROR] Cannot delete business: " + unpaidCount + " bill(s) issued are still unpaid");
                    System.out.println("   Please wait for all bills to be paid before deleting this business.");
                    return false;
                }
            }

            // Step 1: Collect all account numbers owned by this user
            List<String> userAccountNumbers = new ArrayList<>();
            for (Account account : this.accountDAO.getEntities()) {
                if (account != null && account.getOwner() != null && 
                    account.getOwner().getUserId().equals(userId)) {
                    userAccountNumbers.add(account.getAccountNumber());
                }
            }
            
            // Step 2: Delete the accounts by their numbers
            for (String accountNumber : userAccountNumbers) {
                Account account = this.accountDAO.getEntity(accountNumber);
                if (account != null) {
                    this.accountDAO.remove(account);
                }
            }

            // Step 3: Collect bill IDs to delete
            List<String> billIdsToDelete = new ArrayList<>();
            
            // Delete all bills related to person users (as payer)
            if (userToDelete.getUserType() == UserType.PERSON) {
                for (Bill bill : this.billDAO.getEntities()) {
                    if (bill != null && bill.getPayerUserId() != null) {
                        // Check if the bill is for this user
                        if (bill.getPayerUserId().equals(userToDelete.getUserId())) {
                            billIdsToDelete.add(bill.getBillId());
                        }
                    }
                }
            }

            // Delete all bills issued by business users
            if (userToDelete.getUserType() == UserType.BUSINESS) {
                for (Bill bill : this.billDAO.getEntities()) {
                    if (bill != null && bill.getIssuer() != null && 
                        bill.getIssuer().getUserId().equals(userId)) {
                        billIdsToDelete.add(bill.getBillId());
                    }
                }
            }
            
            // Step 4: Delete the bills by their IDs
            for (String billId : billIdsToDelete) {
                Bill bill = this.billDAO.getEntity(billId);
                if (bill != null) {
                    this.billDAO.remove(bill);
                }
            }

            // Step 5: Delete standing orders owned by the user or using user's accounts
            List<String> orderIdsToDelete = new ArrayList<>();
            for (StandingOrder order : this.standingOrderDAO.getEntities()) {
                if (order == null) continue;
                
                // Delete if owned by the user being deleted
                if (order.getOwner().getUserId().equals(userToDelete.getUserId())) {
                    orderIdsToDelete.add(order.getOrderId());
                    continue;
                }
                
                // Delete if using any of the user's accounts
                for (String accountNumber : userAccountNumbers) {
                    if (order.getSourceAccountNumber().equals(accountNumber) ||
                        order.getDestinationIdentifier().equals(accountNumber)) {
                        orderIdsToDelete.add(order.getOrderId());
                        break;
                    }
                }
            }
            
            // Step 6: Delete the standing orders by their IDs
            for (String orderId : orderIdsToDelete) {
                StandingOrder order = this.standingOrderDAO.getEntity(orderId);
                if (order != null) {
                    this.standingOrderDAO.remove(order);
                }
            }

            // Finally, delete the user
            this.userDAO.remove(userToDelete);
            
            // Persist all changes to JSON files
            this.accountDAO.save();
            this.billDAO.save();
            this.standingOrderDAO.save();
            this.userDAO.save();
            
            return true;
            
        } catch (Exception e) {
            // Log the error and return false
            System.err.println("Error deleting user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    // 2. Account Related Methods
    // 2.1 List Accounts for Current User
    public List<Account> getUserAccounts() {
        // grab current user
        User currentUser = this.getCurrentUser();
        List<Account> accounts = new ArrayList<>();

        // not user logged in
        if (currentUser == null) {
            return accounts;
        }

        // Administration does not have accounts
        if (currentUser.getUserType() == UserType.ADMIN) {
            return accounts;
        }

        // filter accounts by owner
        for (Account account : this.accountDAO.getEntities()) {
            String current_user_id = currentUser.getUserId(); // UserID
            String account_owner_id = account.getOwner().getUserId(); // Account OwnerID
            if (account_owner_id.equals(current_user_id)) {
                accounts.add(account);
            }
        }
        return accounts;
    }


    // 2.2 Get Account by ID for Current User
    public Account getUserAccountById(String accountId) {
        // grab current user
        User currentUser = this.getCurrentUser();
        if (currentUser == null) {
            return null;
        }

        // find account by ID
        Account account = this.accountDAO.getEntity(accountId);
        if (account == null) {
            return null;
        }

        // check if account belongs to current user
        String current_user_id = currentUser.getUserId();
        String account_owner_id = account.getOwner().getUserId();
        if (account_owner_id.equals(current_user_id))
            return account;
        else
            return null;
    }


    // 2.3 Create New Account for Current User
    public Account createUserAccount(double initialAmount) {
        // grab current user
        User currentUser = this.getCurrentUser();
        if (currentUser == null) {
            return null;
        }

        Account acc;
        // create account based on user type
        switch (currentUser.getUserType()) {
            case PERSON -> acc = new PersonalAccount(
                    getIdService().generatePersonalAccountID(),
                    (Person) currentUser,
                    initialAmount
            );
            case BUSINESS -> acc = new BusinessAccount(
                    getIdService().generateBusinessAccountID(),
                    (Business) currentUser,
                    initialAmount
            );
            default -> acc = null;
        }

        // cannot create for other than Person or Business
        if (acc == null) {
            return null;
        }

        // add to list of accounts
        this.accountDAO.insert(acc);
        return acc;
    }


    // 2.4 Delete Account by ID for Current User
    public boolean deleteUserAccountById(String accountId) {
        // grab current user
        User currentUser = this.getCurrentUser();
        if (currentUser == null) {
            return false;
        }

        // find account by ID
        Account account = this.accountDAO.getEntity(accountId);
        if (account == null) {
            return false;
        }

        // check if account belongs to current user
        String current_user_id = currentUser.getUserId();
        String account_owner_id = account.getOwner().getUserId();
        if (account_owner_id.equals(current_user_id)) {
            // delete account
            this.accountDAO.remove(account);
            return true;
        }
        else {
            return false;
        }
    }


    // 2.5 Get statement for Account
    public List<Statement> getStatementsForAccount(Account account) {
        return account.getStatements();
    }


    // 3. Transaction Methods
    // 3.1 Deposit to Account
    public boolean initiateDeposit(Account targetAccount, double amount, String description) {
        Transaction depositTransaction = TransactionFactory.createDeposit(
                targetAccount,
                amount,
                description
        );
        return depositTransaction.execute();
    }


    // 3.2 Withdraw from Account
    public boolean initiateWithdrawal(Account sourceAccount, double amount, String description) {
        Transaction withdrawalTransaction = TransactionFactory.createWithdrawal(
                sourceAccount,
                amount,
                description
        );
        return withdrawalTransaction.execute();
    }


    // 3.3 Transfer between Accounts
    public boolean initiateSimpleTransfer(Account sourceAccount, Account targetAccount, double amount, String description) {
        // Validate that source and target accounts are different
        if (sourceAccount.getAccountNumber().equals(targetAccount.getAccountNumber())) {
            System.out.println("Error: Cannot transfer to the same account.");
            return false;
        }
        
        Transaction transferTransaction = TransactionFactory.createTransfer(
                sourceAccount,
                targetAccount,
                amount,
                description
        );
        return transferTransaction.execute();
    }


    // 3.4 Transfer between external Accounts
    public boolean initiateInterBankTransfer(Account sourceAccount, String externalAccountNumber, double amount, String description) {
        // Validate amount is positive
        if (amount <= 0) {
            System.out.println("Error: Transfer amount must be positive.");
            return false;
        }
        
        Transaction interBankTransaction = TransactionFactory.createInterBankTransfer(
                sourceAccount,
                externalAccountNumber,
                amount,
                description
        );
        return interBankTransaction.execute();
    }


    // 3.5 Pay Bill from Account
    public boolean initiateBillPayment(Bill bill, Account source) {
        Account target= null;
        for (Account acc : this.accountDAO.getEntities()) {
            if (acc.getOwner().getUserId().equals(bill.getIssuer().getUserId())) {
                target = acc;
                break;
            }
        }

        // in case no target account found
        if (target == null) {
            return false;
        }

        Transaction billPaymentTransaction = TransactionFactory.createPayment(
                bill,
                source,
                target,
                "Bill Payment"
        );

        return billPaymentTransaction.execute();
    }


    // 4. Bill Related Methods
    // 4.1 List Bills for Current User (unpaid)
    public List<Bill> getUserBills() {
        User currentUser = this.getCurrentUser();
        return this.billDAO.getUnpaidBillsByPayerUserId(currentUser.getUserId());
    }

    // 4.2 Create New Bill for Current User
    public Bill createNewBill(double amount, String payerUserId, String dueDate) {
        User currentUser = this.getCurrentUser();

        // only business are issuers
        if (currentUser.getUserType() != UserType.BUSINESS) {
            return null;
        }
        
        // Validate due date is not in the past
        try {
            LocalDate parsedDueDate = LocalDate.parse(dueDate);
            if (parsedDueDate.isBefore(this.getSystemDate())) {
                System.out.println("Error: Due date cannot be before current system date (" + this.getSystemDate() + ").");
                return null;
            }
        } catch (Exception e) {
            System.out.println("Error: Invalid due date format. Use YYYY-MM-DD.");
            return null;
        }

        Bill bill = new BillBuilder(getIdService().generateBillID())
                .withAmount(amount)
                .fromBusiness((Business) currentUser)
                .toPerson(payerUserId)
                .withDueDate(dueDate)
                .build();

        this.billDAO.insert(bill);
        return bill;
    }


    // 5. Standing Order Related Methods
    // Create Simple Transfer Standing Order
    public StandingOrder createNewStandingOrder(Account source, Account destination, double amount, String description, LocalDate startDate, int frequencyDays, LocalDate endDate) {
        // Validate that source and destination accounts are different
        if (source.getAccountNumber().equals(destination.getAccountNumber())) {
            System.out.println("Error: Cannot create standing order to the same account.");
            return null;
        }
        
        StandingOrder order = new StandingOrder(
                getIdService().generateOrderID(),
                ebanking.model.enums.OrderType.SIMPLE_TRANSFER,
                getCurrentUser(),
                source.getAccountNumber(),
                destination.getAccountNumber(),
                amount,
                description,
                startDate,
                frequencyDays,
                endDate
        );
        this.standingOrderDAO.insert(order);
        return order;
    }

    // Create Interbank Transfer Standing Order
    public StandingOrder createInterbankStandingOrder(Account source, String destinationIban, double amount, String description, LocalDate startDate, int frequencyDays, LocalDate endDate) {
        StandingOrder order = new StandingOrder(
                getIdService().generateOrderID(),
                ebanking.model.enums.OrderType.INTERBANK_TRANSFER,
                getCurrentUser(),
                source.getAccountNumber(),
                destinationIban,
                amount,
                description,
                startDate,
                frequencyDays,
                endDate
        );
        this.standingOrderDAO.insert(order);
        return order;
    }

    // Create Recurring Bill Payment Standing Order (to business account)
    public StandingOrder createRecurringPaymentOrder(Account source, Account businessAccount, double amount, String description, LocalDate startDate, int frequencyDays, LocalDate endDate) {
        // Validate that source and business accounts are different
        if (source.getAccountNumber().equals(businessAccount.getAccountNumber())) {
            System.out.println("Error: Cannot create recurring payment to the same account.");
            return null;
        }
        
        // Store business USER ID (not account number) so we can find all bills from this business
        String businessUserId = businessAccount.getOwner().getUserId();
        
        StandingOrder order = new StandingOrder(
                getIdService().generateOrderID(),
                ebanking.model.enums.OrderType.BILL_PAYMENT,
                getCurrentUser(),
                source.getAccountNumber(),
                businessUserId, // Store business user ID to find their bills
                amount,
                description,
                startDate,
                frequencyDays,
                endDate
        );
        this.standingOrderDAO.insert(order);
        return order;
    }

    // Get user's standing orders
    public List<StandingOrder> getUserStandingOrders() {
        User currentUser = getCurrentUser();
        return this.standingOrderDAO.getEntities().stream()
                .filter(order -> order.getOwner().getUserId().equals(currentUser.getUserId()))
                .toList();
    }


    // 6. Simulation Methods
    public void runSimulation(LocalDate startDate, int daysToRun) {
        if (getCurrentUser().getUserType() != UserType.ADMIN) {
            return;
        }
        this.simulationService.runSimulation(startDate, daysToRun);
    }

    // 7. System Shutdown
    public void shutdownSystem() {
        this.userDAO.save();
        this.accountDAO.save();
        this.billDAO.save();
        this.standingOrderDAO.save();
        this.saveSystemDate();
    }


    // Clear all data except admin users (for admin use)
    public void clearAllData() {
        if (getCurrentUser().getUserType() != UserType.ADMIN) {
            System.out.println("Error: Only admins can clear data.");
            return;
        }
        
        // Clear all accounts
        this.accountDAO.getEntities().clear();
        
        // Clear all bills
        this.billDAO.getEntities().clear();
        
        // Clear all standing orders
        this.standingOrderDAO.getEntities().clear();
        
        // Remove all non-admin users
        this.userDAO.getEntities().removeIf(user -> user.getUserType() != UserType.ADMIN);
        
        // Reset system date to current date
        this.setSystemDate(LocalDate.now());
        
        // Save all changes to disk
        this.userDAO.save();
        this.accountDAO.save();
        this.billDAO.save();
        this.standingOrderDAO.save();
        
        System.out.println("All data cleared (admin users preserved)");
    }

}