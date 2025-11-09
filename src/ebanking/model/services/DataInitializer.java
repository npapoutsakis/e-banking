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
import ebanking.model.enums.OrderType;
import ebanking.model.orders.StandingOrder;
import ebanking.model.users.Admin;
import ebanking.model.users.Business;
import ebanking.model.users.Person;

import java.time.LocalDate;

/**
 * Utility class to initialize the system with fresh sample data
 */
public class DataInitializer {
    
    private final UserDAO userDAO;
    private final AccountDAO accountDAO;
    private final BillDAO billDAO;
    private final StandingOrderDAO standingOrderDAO;
    private final IdGenerator idGenerator;
    
    public DataInitializer() {
        this.userDAO = UserDAO.getInstance();
        this.accountDAO = AccountDAO.getInstance();
        this.billDAO = BillDAO.getInstance();
        this.standingOrderDAO = StandingOrderDAO.getInstance();
        this.idGenerator = IdGenerator.getInstance();
    }
    
    /**
     * Clear all existing data
     */
    public void clearAllData() {
        System.out.println("Clearing all existing data...");
        
        // Clear all lists
        userDAO.getEntities().clear();
        accountDAO.getEntities().clear();
        billDAO.getEntities().clear();
        standingOrderDAO.getEntities().clear();
        idGenerator.resetIDs();
        
        // Save empty lists
        userDAO.save();
        accountDAO.save();
        billDAO.save();
        standingOrderDAO.save();
        System.out.println("✓ All data cleared");
    }
    
    /**
     * Initialize system with sample data
     */
    public void initializeSampleData() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║           INITIALIZING SAMPLE DATA                         ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");
        
        // 1. Create Admin
        createAdmin();
        
        // 2. Create Personal Users
        Person john = createPersonalUser("papou", "123", "Nikolaos", "Papoutsakis", "1234567890", "Athens", "12345");
        Person mary = createPersonalUser("swkos", "123", "Sokratis", "Siganos", "0987654321", "Thessaloniki", "54321");
        
        // 3. Create Business Users
        Business shop = createBusinessUser("tuc", "123", "Super Shop", "Retail", "100000000", "Athens", "10000");
        Business power = createBusinessUser("deh", "123", "Power Company", "Utilities", "200000000", "Athens", "10001");
        
        // 4. Create Accounts with initial balances
        Account johnAccount = createPersonalAccount(john, 1000.00);
        Account maryAccount = createPersonalAccount(mary, 1000.00);
        Account powerAccount = createBusinessAccount(power, 50000.00);
        
        // 5. Create Bills
        createBill(power, john.getUserId(), 100.00, LocalDate.now().plusDays(15), "Electricity Bill");
        createBill(shop, mary.getUserId(), 50.00, LocalDate.now().plusDays(10), "Shopping Bill");
        
        // 6. Create Standing Orders
        createStandingOrder(johnAccount, powerAccount, 100.00, "Monthly Electricity", 
                           LocalDate.now().plusDays(5), 30, OrderType.BILL_PAYMENT);
        createStandingOrder(maryAccount, johnAccount, 200.00, "Monthly Transfer", 
                           LocalDate.now().plusDays(3), 30, OrderType.SIMPLE_TRANSFER);
        
        // 7. Save all data
        saveAllData();
        
        printSummary();
    }
    
    private void createAdmin() {
        Admin admin = new Admin(
            idGenerator.generateUserID(),
            "admin",
            "admin"
        );
        userDAO.insert(admin);
        System.out.println("✓ Created Admin: admin / admin");
    }
    
    private Person createPersonalUser(String username, String password, String firstName, 
                                     String lastName, String phone, String city, String postalCode) {
        Person person = new Person(
            idGenerator.generateUserID(),
            username,
            password,
            firstName,
            lastName
        );
        userDAO.insert(person);
        System.out.println("✓ Created Personal User: " + username + " / " + password + 
                         " (" + firstName + " " + lastName + ")");
        return person;
    }
    
    private Business createBusinessUser(String username, String password, String businessName, 
                                       String category, String taxId, String city, String postalCode) {
        Business business = new Business(
            idGenerator.generateUserID(),
            username,
            password,
            businessName
        );
        userDAO.insert(business);
        System.out.println("✓ Created Business User: " + username + " / " + password + 
                         " (" + businessName + ")");
        return business;
    }
    
    private Account createPersonalAccount(Person owner, double initialBalance) {
        PersonalAccount account = new PersonalAccount(
            idGenerator.generatePersonalAccountID(),
            owner,
            initialBalance
        );
        accountDAO.insert(account);
        System.out.println("  → Account " + account.getAccountNumber() + 
                         " created with balance: €" + String.format("%.2f", initialBalance));
        return account;
    }
    
    private Account createBusinessAccount(Business owner, double initialBalance) {
        BusinessAccount account = new BusinessAccount(
            idGenerator.generateBusinessAccountID(),
            owner,
            initialBalance
        );
        accountDAO.insert(account);
        System.out.println("  → Account " + account.getAccountNumber() + 
                         " created with balance: €" + String.format("%.2f", initialBalance));
        return account;
    }
    
    private void createBill(Business issuer, String payerUserId, double amount, 
                           LocalDate dueDate, String description) {
        Bill bill = new BillBuilder(idGenerator.generateBillID())
            .fromBusiness(issuer)
            .toPerson(payerUserId)
            .withAmount(amount)
            .withDueDate(dueDate.toString())
            .build();
        billDAO.insert(bill);
        System.out.println("✓ Created Bill: " + description + " - €" + 
                         String.format("%.2f", amount) + " (Due: " + dueDate + ")");
    }
    
    private void createStandingOrder(Account source, Account destination, double amount, 
                                    String description, LocalDate startDate, int frequency, 
                                    OrderType orderType) {
        StandingOrder order = new StandingOrder(
            idGenerator.generateOrderID(),
            orderType,
            source.getOwner(),
            source.getAccountNumber(),
            destination.getAccountNumber(),
            amount,
            description,
            startDate,
            frequency
        );
        standingOrderDAO.insert(order);
        System.out.println("✓ Created Standing Order: " + description + " - €" + 
                         String.format("%.2f", amount) + " every " + frequency + " days");
    }

    
    private void saveAllData() {
        System.out.println("\nSaving all data to disk...");
        userDAO.save();
        accountDAO.save();
        billDAO.save();
        standingOrderDAO.save();
        System.out.println("✓ All data saved successfully");
    }
    
    private void printSummary() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║           DATA INITIALIZATION COMPLETE                     ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("\nSummary:");
        System.out.println("  • Users:           " + userDAO.getEntities().size());
        System.out.println("  • Accounts:        " + accountDAO.getEntities().size());
        System.out.println("  • Bills:           " + billDAO.getEntities().size());
        System.out.println("  • Standing Orders: " + standingOrderDAO.getEntities().size());
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║           SYSTEM USERS - LOGIN CREDENTIALS                 ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("\nADMIN:");
        System.out.println("  Username: admin");
        System.out.println("  Password: admin");
        System.out.println("  Type:     ADMIN");
        System.out.println("\nPERSONAL USERS:");
        System.out.println("  1. Username: papou");
        System.out.println("     Password: 123");
        System.out.println("     Name:     Nikolaos Papoutsakis");
        System.out.println("     Type:     PERSON");
        System.out.println("\n  2. Username: swkos");
        System.out.println("     Password: 123");
        System.out.println("     Name:     Sokratis Siganos");
        System.out.println("     Type:     PERSON");
        System.out.println("\nBUSINESS USERS:");
        System.out.println("  1. Username: tuc");
        System.out.println("     Password: 123");
        System.out.println("     Business: Super Shop");
        System.out.println("     Type:     BUSINESS");
        System.out.println("\n  2. Username: deh");
        System.out.println("     Password: 123");
        System.out.println("     Business: Power Company");
        System.out.println("     Type:     BUSINESS");
        System.out.println("\n═══════════════════════════════════════════════════════════");
    }
    
    /**
     * Main method to run initialization
     */
    public static void main(String[] args) {
        DataInitializer initializer = new DataInitializer();
        
        // Clear existing data
        initializer.clearAllData();
        
        // Initialize with sample data
        initializer.initializeSampleData();
        
        System.out.println("\n✓ System is ready to use!");
    }
}
