package ebanking.model.services;

import ebanking.model.accounts.*;
import ebanking.model.bill.*;
import ebanking.model.dao.*;
import ebanking.model.users.*;
import ebanking.model.enums.*;
import ebanking.model.transactions.*;
import ebanking.model.orders.StandingOrder;
import ebanking.model.statement.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Main Bank Service API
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
    
    // System Clock
    private LocalDate systemDate;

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
        this.simulationService.setBankService(this);

        // initialise system date
        this.loadSystemDate();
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
    
    public LocalDate getSystemDate() {
        return this.systemDate;
    }
    
    public void setSystemDate(LocalDate date) {
        this.systemDate = date;
        this.saveSystemDate();
    }
    
    public void addDays(int days) {
        this.systemDate = this.systemDate.plusDays(days);
        this.saveSystemDate();
    }
    
    private void saveSystemDate() {
        for (User user : this.userDAO.getEntities()) {
            if (user instanceof Admin) {
                ((Admin) user).setSystemDate(this.systemDate.toString());
            }
        }
    }
    
    // Load System Date
    private void loadSystemDate() {
        try {
            // search for the admin user
            for (User user : this.userDAO.getEntities()) {
                if (user instanceof Admin) {
                    String date = ((Admin) user).getSystemDate();
                    if (date != null && !date.isEmpty()) {
                        this.systemDate = LocalDate.parse(date);
                        return;
                    }
                }
            }
            
            // else default to current date
            this.systemDate = LocalDate.now();
        } 
        catch (Exception e) {
            System.err.println("Could not load system date, using current date");
            this.systemDate = LocalDate.now();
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
    public User createUser(String username, String password, String afm, UserType userType, String... extraInfo) {
        // Check if admin is logged in
        User currentUser = this.getCurrentUser();
        if (currentUser == null || currentUser.getUserType() != UserType.ADMIN) {
            return null;
        }

        // Check if username already exists
        for (User user : this.userDAO.getEntities()) {
            if (user.getUsername().equals(username)) {
                return null;
            }
        }

        // Generate new user ID
        String userId = this.idService.generateUserID();

        User newUser = null;
        switch (userType) {
            case PERSON -> {
                String firstName = (extraInfo.length > 0) ? extraInfo[0] : "Unknown";
                String lastName = (extraInfo.length > 1) ? extraInfo[1] : "User";
                newUser = new Person(userId, username, password, afm, firstName, lastName);
            }
            case BUSINESS -> {
                String businessName = (extraInfo.length > 0) ? extraInfo[0] : "Unknown Business";
                newUser = new Business(userId, username, password, afm, businessName);
            }
            default -> {
                return null;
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
                        if (bill.getPayerUserId().equals(userId) && !bill.isPaid()) {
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
                        if (bill.getIssuer().getUserId().equals(userId) && !bill.isPaid()) {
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

        // filter accounts where current user is one of the owners
        for (Account account : this.accountDAO.getEntities()) {
            String current_user_id = currentUser.getUserId();
            // Check if current user is in the owners list
            boolean isOwner = account.getOwners().stream()
                .anyMatch(owner -> owner.getUserId().equals(current_user_id));
            if (isOwner) {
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

        // check if current user is one of the owners
        String current_user_id = currentUser.getUserId();
        boolean isOwner = account.getOwners().stream()
            .anyMatch(owner -> owner.getUserId().equals(current_user_id));
        
        return isOwner ? account : null;
    }


    // 2.3 Create New Account for Current User
    public Account createUserAccount(double initialAmount) {
        // Use default interest rate and maintenance fee
        return createUserAccount(initialAmount, -1, -1);
    }
    
    // 2.3b Create New Account for Current User with custom interest rate and maintenance fee
    public Account createUserAccount(double initialAmount, double interestRate, double maintenanceFee) {
        // grab current user
        User currentUser = this.getCurrentUser();
        if (currentUser == null) {
            return null;
        }

        Account acc;
        switch (currentUser.getUserType()) {
            case PERSON -> acc = new PersonalAccount(
                    getIdService().generatePersonalAccountID(),
                    (Person) currentUser,
                    initialAmount,
                    interestRate,
                    maintenanceFee
                );
            case BUSINESS -> acc = new BusinessAccount(
                    getIdService().generateBusinessAccountID(),
                    (Business) currentUser,
                    initialAmount,
                    interestRate,
                    maintenanceFee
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

        // Only different accounts
        if (sourceAccount.getAccountNumber().equals(targetAccount.getAccountNumber())) {
            System.out.println("Cannot transfer to the same account.");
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
        // find target account (business account)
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
            "Bill Payment to " + bill.getIssuer().getBusinessName()
        );

        return billPaymentTransaction.execute();
    }


    // 4. Bill Related Methods
    // 4.1 List Bills for Current User (unpaid and issued)
    public List<Bill> getUserBills() {
        User currentUser = this.getCurrentUser();
        String currentDate = this.systemDate.toString();
        return this.billDAO.getUnpaidIssuedBillsByPayerUserId(currentUser.getUserId(), currentDate);
    }

    // 4.2 Create New Bill for Current User
    public Bill createNewBill(String rfCode, String billNumber, double amount, String payerUserId, String issueDate, String dueDate) {
        User currentUser = this.getCurrentUser();

        // only business are issuers
        if (currentUser.getUserType() != UserType.BUSINESS) {
            return null;
        }
        
        // Validate issue date is not in the past
        try {
            LocalDate parsedIssueDate = LocalDate.parse(issueDate);
            if (parsedIssueDate.isBefore(this.getSystemDate())) {
                System.out.println("Issue date cannot be before current system date " + this.getSystemDate() + ".");
                return null;
            }
        } 
        catch (Exception e) {
            System.out.println("Invalid issue date format. Use YYYY-MM-DD.");
            return null;
        }
        
        // Validate due date is not in the past
        try {
            LocalDate parsedDueDate = LocalDate.parse(dueDate);
            if (parsedDueDate.isBefore(this.getSystemDate())) {
                System.out.println("Due date cannot be before current system date " + this.getSystemDate() + ".");
                return null;
            }
            
            // Due date must be after issue date
            LocalDate parsedIssueDate = LocalDate.parse(issueDate);
            if (parsedDueDate.isBefore(parsedIssueDate)) {
                System.out.println("Due date must be after issue date.");
                return null;
            }
        } 
        catch (Exception e) {
            System.out.println("Invalid due date format. Use YYYY-MM-DD.");
            return null;
        }

        Bill bill = new BillBuilder(getIdService().generateBillID())
            .withRfCode(rfCode)
            .withBillNumber(billNumber)
            .withAmount(amount)
            .fromBusiness((Business) currentUser)
            .toPerson(payerUserId)
            .withIssueDate(issueDate)
            .withDueDate(dueDate)
            .build();

        this.billDAO.insert(bill);
        return bill;
    }


    // 5. Standing Order Related Methods
    // 5.1 Create Simple Transfer Standing Order
    public StandingOrder createNewStandingOrder(Account source, Account destination, double amount, String description, String friendlyName, LocalDate startDate, int frequencyInMonths, int executionDay, LocalDate endDate) {

        // only different accounts
        if (source.getAccountNumber().equals(destination.getAccountNumber())) {
            System.out.println("Cannot create standing order to the same account.");
            return null;
        }
        
        StandingOrder order = new ebanking.model.orders.StandingOrderBuilder(getIdService().generateOrderID())
            .withOrderType(OrderType.SIMPLE_TRANSFER)
            .ownedBy(getCurrentUser())
            .fromAccount(source.getAccountNumber())
            .toDestination(destination.getAccountNumber())
            .withAmount(amount)
            .withDescription(description)
            .withFriendlyName(friendlyName)
            .startingOn(startDate)
            .everyMonths(frequencyInMonths)
            .onDayOfMonth(executionDay)
            .endingOn(endDate)
            .build();
            
        this.standingOrderDAO.insert(order);
        return order;
    }


    // 5.2 Create Interbank Transfer Standing Order
    public StandingOrder createInterbankStandingOrder(Account source, String destinationIban, double amount, String description, String friendlyName, LocalDate startDate, int frequencyInMonths, int executionDay, LocalDate endDate) {
        StandingOrder order = new ebanking.model.orders.StandingOrderBuilder(getIdService().generateOrderID())
            .withOrderType(OrderType.INTERBANK_TRANSFER)
            .ownedBy(getCurrentUser())
            .fromAccount(source.getAccountNumber())
            .toDestination(destinationIban)
            .withAmount(amount)
            .withDescription(description)
            .withFriendlyName(friendlyName)
            .startingOn(startDate)
            .everyMonths(frequencyInMonths)
            .onDayOfMonth(executionDay)
            .endingOn(endDate)
            .build();
            
        this.standingOrderDAO.insert(order);
        return order;
    }


    // 5.3 Create Bill Payment Standing Order (by RF Code)
    public StandingOrder createBillPaymentStandingOrder(Account source, String rfCode, String friendlyName, double maxAmount, LocalDate startDate, int frequencyInMonths, int executionDay, LocalDate endDate) {
        // Validate RF code is not empty
        if (rfCode == null || rfCode.trim().isEmpty()) {
            System.out.println("RF Code is required for bill payment standing order.");
            return null;
        }
        
        StandingOrder order = new ebanking.model.orders.StandingOrderBuilder(getIdService().generateOrderID())
            .withOrderType(ebanking.model.enums.OrderType.BILL_PAYMENT)
            .ownedBy(getCurrentUser())
            .fromAccount(source.getAccountNumber())
            .withRfCode(rfCode)
            .withFriendlyName(friendlyName)
            .withMaxAmount(maxAmount)
            .withDescription("Auto-pay: " + friendlyName)
            .startingOn(startDate)
            .everyMonths(frequencyInMonths)
            .onDayOfMonth(executionDay)
            .endingOn(endDate)
            .build();
            
        this.standingOrderDAO.insert(order);
        return order;
    }
    
    // 5.4 Create Recurring Bill Payment Standing Order (to business account) - DEPRECATED
    // Use createBillPaymentStandingOrder instead
    public StandingOrder createRecurringPaymentOrder(Account source, Account businessAccount, double amount, String description, LocalDate startDate, int frequencyInMonths, int executionDay, LocalDate endDate) {

        // only different accounts
        if (source.getAccountNumber().equals(businessAccount.getAccountNumber())) {
            System.out.println("Cannot create recurring payment to the same account.");
            return null;
        }
        
        String businessUserId = businessAccount.getOwner().getUserId();
        StandingOrder order = new ebanking.model.orders.StandingOrderBuilder(getIdService().generateOrderID())
            .withOrderType(ebanking.model.enums.OrderType.BILL_PAYMENT)
            .ownedBy(getCurrentUser())
            .fromAccount(source.getAccountNumber())
            .toDestination(businessUserId)
            .withAmount(amount)
            .withDescription(description)
            .withFriendlyName(description)
            .startingOn(startDate)
            .everyMonths(frequencyInMonths)
            .onDayOfMonth(executionDay)
            .endingOn(endDate)
            .build();
            
        this.standingOrderDAO.insert(order);
        return order;
    }


    // 5.5 Get user's standing orders
    public List<StandingOrder> getUserStandingOrders() {
        User currentUser = getCurrentUser();
        List<StandingOrder> userOrders = new ArrayList<>();
        for (StandingOrder order : this.standingOrderDAO.getEntities()) {
            if (order.getOwner().getUserId().equals(currentUser.getUserId())) {
                userOrders.add(order);
            }
        }
        return userOrders;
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
        this.accountDAO.save();
        this.billDAO.save();
        this.standingOrderDAO.save();
        this.saveSystemDate();
        this.userDAO.save();
    }


    // Clear all data except admin users (for admin use)
    public void clearAllData() {
        if (getCurrentUser().getUserType() != UserType.ADMIN) {
            System.out.println("Error: Only admins can clear data.");
            return;
        }
        
        this.accountDAO.getEntities().clear();
        this.billDAO.getEntities().clear();
        this.standingOrderDAO.getEntities().clear();

        // remove all non-admin users
        for (User user : new ArrayList<>(this.userDAO.getEntities())) {
            if (user.getUserType() != UserType.ADMIN) {
                this.userDAO.remove(user);
            }
        }
        
        // Reset system date to current date
        this.setSystemDate(LocalDate.now());
        
        // Save all changes to disk
        this.userDAO.save();
        this.accountDAO.save();
        this.billDAO.save();
        this.standingOrderDAO.save();
        return;
    }

}