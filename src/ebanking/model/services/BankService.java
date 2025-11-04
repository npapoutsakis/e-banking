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
        List<Account> userAccounts = getUserAccounts();
        List<Bill> unpaidBills = new ArrayList<>();

        for (Account acc : userAccounts) {
            unpaidBills.addAll(this.billDAO.getUnpaidBillsByPayerIban(acc.getAccountNumber()));
        }
        return unpaidBills;
    }

    // 4.2 Create New Bill for Current User
    public Bill createNewBill(double amount, String payerIban, String dueDate) {
        User currentUser = this.getCurrentUser();

        // only business are issuers
        if (currentUser.getUserType() != UserType.BUSINESS) {
            return null;
        }

        Bill bill = new BillBuilder(getIdService().generateBillID())
                .withAmount(amount)
                .fromBusiness((Business) currentUser)
                .toPerson(payerIban)
                .withDueDate(dueDate)
                .build();

        this.billDAO.insert(bill);
        return bill;
    }


    // 5. Standing Order Related Methods
    public StandingOrder createNewStandingOrder(Account source, Account destination, double amount, String description, LocalDate startDate, int frequencyDays) {
        Transaction txCommand = TransactionFactory.createTransfer(
                source,
                destination,
                amount,
                description
        );
        StandingOrder order = new StandingOrder(
                getIdService().generateOrderID(),
                txCommand,
                startDate,
                frequencyDays
        );
        this.standingOrderDAO.insert(order);
        return order;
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
    }

}