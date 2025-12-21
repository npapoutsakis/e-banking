package ebanking.model.services;

import ebanking.model.accounts.BusinessAccount;
import ebanking.model.accounts.PersonalAccount;
import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.bill.BillBuilder;
import ebanking.model.dao.AccountDAO;
import ebanking.model.dao.BillDAO;
import ebanking.model.dao.StandingOrderDAO;
import ebanking.model.dao.UserDAO;
import ebanking.model.enums.OrderType;
import ebanking.model.orders.StandingOrder;
import ebanking.model.orders.StandingOrderBuilder;
import ebanking.model.users.*;
import java.time.LocalDate;

public class SampleDataInit {
    
    private final UserDAO userDAO;
    private final AccountDAO accountDAO;
    private final BillDAO billDAO;
    private final StandingOrderDAO standingOrderDAO;
    
    public SampleDataInit() {
        this.userDAO = UserDAO.getInstance();
        this.accountDAO = AccountDAO.getInstance();
        this.billDAO = BillDAO.getInstance();
        this.standingOrderDAO = StandingOrderDAO.getInstance();
    }
    
    public void initializeSampleUsers() {
        userDAO.getEntities().clear();
        
        // create Admin
        Admin admin = new Admin("1001", "admin", "admin", "admin");
        userDAO.insert(admin);
        
        // Create Person users with specific IDs
        createPerson("1002", "ngioldasis", "ngioldasis", "067688302", "ΝΕΚΤΑΡΙΟΣ", "ΓΙΟΛΔΑΣΗΣ");
        createPerson("1003", "pappas", "pappas", "067688303", "ΝΙΚΟΣ", "ΠΑΠΠΑΣ");
        createPerson("1004", "gchalkiadakis", "gchalkiadakis", "067688304", "ΓΕΏΡΓΙΟΣ", "ΧΑΛΚΙΑΔΑΚΗΣ");
        createPerson("1005", "mteranova", "mteranova", "067688305", "ΜΑΡΙΑ", "ΤΕΡΑΝΟΒΑ");
        createPerson("1006", "skarakosta", "skarakosta", "067688306", "ΣΟΦΙΑ", "ΚΑΡΑΚΩΣΤΑ");
        createPerson("1007", "edimitriou", "edimitriou", "067688307", "ΕΛΕΝΗ", "ΔΗΜΗΤΡΙΟΥ");
        
        // Create Business users with specific IDs
        createBusiness("1008", "vodafone", "vodafone", "090800700", "VODAFONE GR");
        createBusiness("1009", "cosmote", "cosmote", "090800800", "COSMOTE");
        createBusiness("1010", "dei", "dei", "090800900", "DEI");
        createBusiness("1011", "nova", "nova", "090800600", "NOVA");
        
        userDAO.save();
        System.out.println("Sample users initialized successfully!");
        System.out.println("Total users created: " + userDAO.getEntities().size());
    }
    
    public void initializeSampleAccounts() {
        accountDAO.getEntities().clear();
        
        Person ngioldasis = (Person) getUserByUsername("ngioldasis");
        Person pappas = (Person) getUserByUsername("pappas");
        Person gchalkiadakis = (Person) getUserByUsername("gchalkiadakis");
        Person mteranova = (Person) getUserByUsername("mteranova");
        Person edimitriou = (Person) getUserByUsername("edimitriou");
        Business vodafone = (Business) getUserByUsername("vodafone");
        Business cosmote = (Business) getUserByUsername("cosmote");
        Business dei = (Business) getUserByUsername("dei");
        Business nova = (Business) getUserByUsername("nova");
        
        // Create Personal Accounts with exact account numbers
        PersonalAccount acc1 = createPersonalAccount("GR100202503111546001", ngioldasis, 1000.00, 0.02, 0.00);
        acc1.addOwner(gchalkiadakis);
        
        createPersonalAccount("GR100202503111546002", pappas, 2000.00, 0.0132, 0.00);
        createPersonalAccount("GR100202503111546003", gchalkiadakis, 3050.00, 0.02, 0.00);
        
        PersonalAccount acc4 = createPersonalAccount("GR100202503111546004", ngioldasis, 1742.00, 0.02, 0.00);
        acc4.addOwner(pappas);
        
        createPersonalAccount("GR100202503111546005", edimitriou, 54.32, 0.02, 0.00);
        
        PersonalAccount acc6 = createPersonalAccount("GR100202503111546006", mteranova, 625.16, 0.02, 0.00);
        acc6.addOwner(pappas);
        acc6.addOwner(ngioldasis);
        
        createPersonalAccount("GR100202503111546007", pappas, 25.00, 0.02, 0.00);
        
        // Create Business Accounts with exact account numbers
        createBusinessAccount("GR200202503131719401", vodafone, 10000.00, 0.03, 5.00);
        createBusinessAccount("GR200202503131719402", cosmote, 20500.00, 0.01, 5.00);
        createBusinessAccount("GR200202503131719403", dei, 100000.00, 0.012, 8.00);
        createBusinessAccount("GR200202503131719404", nova, 7230.00, 0.0102, 5.00);
        
        accountDAO.save();
        System.out.println("Sample accounts initialized successfully!");
        System.out.println("Total accounts created: " + accountDAO.getEntities().size());
    }
    
    private User getUserByUsername(String username) {
        for (User user : userDAO.getEntities()) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
    
    public boolean needsInitialization() {
        return userDAO.getEntities().isEmpty() || userDAO.getEntities().size() <= 1;
    }
    
    /**
     * Initializes sample bills based on instructor's data
     * Must be called after initializeSampleUsers()
     */
    public void initializeSampleBills() {
        billDAO.getEntities().clear();
        
        Business cosmote = (Business) getUserByUsername("cosmote");
        Business vodafone = (Business) getUserByUsername("vodafone");
        Business nova = (Business) getUserByUsername("nova");
        
        // COSMOTE Bills - February batch
        createBill("bill-001", "RF10203040", "CO20250501001", cosmote, "ngioldasis", 29.46, "2026-02-01", "2026-02-21");
        createBill("bill-002", "RF10203041", "CO20250501002", cosmote, "pappas", 37.45, "2026-02-01", "2026-02-21");
        createBill("bill-003", "RF10203042", "CO20250501003", cosmote, "gchalkiadakis", 52.00, "2026-02-01", "2026-02-21");
        createBill("bill-004", "RF10203043", "CO20250501004", cosmote, "edimitriou", 35.99, "2026-02-01", "2026-02-21");
        createBill("bill-005", "RF10203044", "CO20250501005", cosmote, "mteranova", 42.11, "2026-02-01", "2026-02-21");
        
        // VODAFONE GR Bills - February batch
        createBill("bill-006", "RF10263045", "VF20250415001", vodafone, "ngioldasis", 45.50, "2026-02-10", "2026-03-02");
        createBill("bill-007", "RF10203046", "VF20250415002", vodafone, "pappas", 44.50, "2026-02-10", "2026-03-02");
        createBill("bill-008", "RF10203047", "VF20250415003", vodafone, "gchalkiadakis", 35.60, "2026-02-10", "2026-03-02");
        createBill("bill-009", "RF10203048", "VF20250415004", vodafone, "edimitriou", 35.00, "2026-02-10", "2026-03-02");
        
        // NOVA Bills - March batch
        createBill("bill-010", "RF10203049", "NV20250425001", nova, "mteranova", 102.00, "2026-03-01", "2026-03-21");
        createBill("bill-011", "RF10203050", "NV20250425002", nova, "edimitriou", 37.80, "2026-03-01", "2026-03-21");
        
        // COSMOTE Bills - March batch
        createBill("bill-012", "RF10203040", "CO20250601001", cosmote, "ngioldasis", 29.30, "2026-03-15", "2026-04-04");
        createBill("bill-013", "RF10203041", "CO20250601002", cosmote, "pappas", 36.80, "2026-03-15", "2026-04-04");
        createBill("bill-014", "RF10203042", "CO20250601003", cosmote, "gchalkiadakis", 52.00, "2026-03-15", "2026-04-04");
        createBill("bill-015", "RF10203043", "CO20250601004", cosmote, "edimitriou", 32.10, "2026-03-15", "2026-04-04");
        createBill("bill-016", "RF10203044", "CO20250601005", cosmote, "mteranova", 40.00, "2026-03-15", "2026-04-04");
        
        billDAO.save();
        System.out.println("Sample bills initialized successfully!");
        System.out.println("Total bills created: " + billDAO.getEntities().size());
    }
    
    private void createPerson(String userId, String username, String password, String afm, String firstName, String lastName) {
        Person person = new Person(userId, username, password, afm, firstName, lastName);
        userDAO.insert(person);
    }
    
    private void createBusiness(String userId, String username, String password, String afm, String businessName) {
        Business business = new Business(userId, username, password, afm, businessName);
        userDAO.insert(business);
    }
    
    private PersonalAccount createPersonalAccount(String accountNumber, Person owner, double balance, double interestRate, double maintenanceFee) {
        PersonalAccount account = new PersonalAccount(accountNumber, owner, balance, interestRate, maintenanceFee);
        accountDAO.insert(account);
        return account;
    }
    
    private BusinessAccount createBusinessAccount(String accountNumber, Business owner, double balance, double interestRate, double maintenanceFee) {
        BusinessAccount account = new BusinessAccount(accountNumber, owner, balance, interestRate, maintenanceFee);
        accountDAO.insert(account);
        return account;
    }
    
    private void createBill(String billId, String rfCode, String billNumber, Business issuer, 
                            String payerUsername, double amount, String issueDate, String dueDate) {
        User payer = getUserByUsername(payerUsername);
        if (payer != null) {
            Bill bill = new BillBuilder(billId)
                    .withRfCode(rfCode)
                    .withBillNumber(billNumber)
                    .withAmount(amount)
                    .withIssueDate(issueDate)
                    .withDueDate(dueDate)
                    .fromBusiness(issuer)
                    .toPerson(payer.getUserId())
                    .build();
            billDAO.insert(bill);
        }
    }
    
    /**
     * Initializes sample standing orders based on instructor's data
     * Must be called after initializeSampleUsers() and initializeSampleAccounts()
     */
    public void initializeSampleStandingOrders() {
        standingOrderDAO.getEntities().clear();
        
        Person ngioldasis = (Person) getUserByUsername("ngioldasis");
        Person pappas = (Person) getUserByUsername("pappas");
        Person edimitriou = (Person) getUserByUsername("edimitriou");
        
        Account ngioldasisAccount = getAccountByNumber("GR100202503111546001");
        Account pappasAccount = getAccountByNumber("GR100202503111546002");
        Account edimitriouAccount = getAccountByNumber("GR100202503111546005");
        
        Business cosmote = (Business) getUserByUsername("cosmote");
        Business nova = (Business) getUserByUsername("nova");
        
        // Standing Order 1: ΝΕΚΤΑΡΙΟΣ ΓΙΟΛΔΑΣΗΣ - ΚΙΝΗΤΟ (Mobile Bill) - COSMOTE
        if (ngioldasisAccount != null && cosmote != null) {
            StandingOrder order1 = new StandingOrderBuilder("so-001")
                    .withOrderType(OrderType.BILL_PAYMENT)
                    .ownedBy(ngioldasis)
                    .fromAccount(ngioldasisAccount.getAccountNumber())
                    .startingOn(LocalDate.of(2026, 1, 1))
                    .withRfCode("RF10203040")
                    .withFriendlyName("ΚΙΝΗΤΟ")
                    .toDestination(cosmote.getUserId())
                    .withAmount(0.0)
                    .withMaxAmount(60.00)
                    .withDescription("Mobile Bill")
                    .monthly()
                    .onDayOfMonth(1)
                    .endingOn(LocalDate.of(2026, 12, 31))
                    .build();
            standingOrderDAO.insert(order1);
        }
        
        // Standing Order 2: ΕΛΕΝΗ ΔΗΜΗΤΡΙΟΥ - MOBILE - COSMOTE
        if (edimitriouAccount != null && cosmote != null) {
            StandingOrder order2 = new StandingOrderBuilder("so-002")
                    .withOrderType(OrderType.BILL_PAYMENT)
                    .ownedBy(edimitriou)
                    .fromAccount(edimitriouAccount.getAccountNumber())
                    .startingOn(LocalDate.of(2026, 1, 1))
                    .withRfCode("RF10203043")
                    .withFriendlyName("MOBILE")
                    .toDestination(cosmote.getUserId())
                    .withAmount(0.0)
                    .withMaxAmount(50.00)
                    .withDescription("067688307")
                    .monthly()
                    .onDayOfMonth(1)
                    .endingOn(LocalDate.of(2026, 12, 31))
                    .build();
            standingOrderDAO.insert(order2);
        }
        
        // Standing Order 3: ΝΙΚΟΣ ΠΑΠΠΑΣ - ΣΤΑΘΕΡΗ (Landline) - COSMOTE
        if (pappasAccount != null && cosmote != null) {
            StandingOrder order3 = new StandingOrderBuilder("so-003")
                    .withOrderType(OrderType.BILL_PAYMENT)
                    .ownedBy(pappas)
                    .fromAccount(pappasAccount.getAccountNumber())
                    .startingOn(LocalDate.of(2026, 1, 1))
                    .withRfCode("RF10203041")
                    .withFriendlyName("ΣΤΑΘΕΡΗ")
                    .toDestination(cosmote.getUserId())
                    .withAmount(0.0)
                    .withMaxAmount(60.00)
                    .withDescription("Σταθερη")
                    .monthly()
                    .onDayOfMonth(1)
                    .endingOn(LocalDate.of(2026, 12, 31))
                    .build();
            standingOrderDAO.insert(order3);
        }
        
        // Standing Order 4: ΕΛΕΝΗ ΔΗΜΗΤΡΙΟΥ - Nova TV - NOVA
        if (edimitriouAccount != null && nova != null) {
            StandingOrder order4 = new StandingOrderBuilder("so-004")
                    .withOrderType(OrderType.BILL_PAYMENT)
                    .ownedBy(edimitriou)
                    .fromAccount(edimitriouAccount.getAccountNumber())
                    .startingOn(LocalDate.of(2026, 1, 1))
                    .withRfCode("RF10203050")
                    .withFriendlyName("Nova TV")
                    .toDestination(nova.getUserId())
                    .withAmount(0.0)
                    .withMaxAmount(45.00)
                    .withDescription("Δημητριου Ελενη")
                    .monthly()
                    .onDayOfMonth(1)
                    .endingOn(LocalDate.of(2026, 12, 31))
                    .build();
            standingOrderDAO.insert(order4);
        }
        
        standingOrderDAO.save();
        System.out.println("Sample standing orders initialized successfully!");
        System.out.println("Total standing orders created: " + standingOrderDAO.getEntities().size());
    }
    
    /**
     * Initializes sample standing orders for transfers based on instructor's data
     * Must be called after initializeSampleUsers() and initializeSampleAccounts()
     */
    public void initializeSampleTransferOrders() {
        Person ngioldasis = (Person) getUserByUsername("ngioldasis");
        Person pappas = (Person) getUserByUsername("pappas");
        Person mteranova = (Person) getUserByUsername("mteranova");
        Person gchalkiadakis = (Person) getUserByUsername("gchalkiadakis");
        
        Account ngioldasisAcc4 = getAccountByNumber("GR100202503111546004");
        Account pappasAcc2 = getAccountByNumber("GR100202503111546002");
        Account gchalkiadakisAcc3 = getAccountByNumber("GR100202503111546003");
        Account mteranovaAcc6 = getAccountByNumber("GR100202503111546006");
        Account edimitriouAcc5 = getAccountByNumber("GR100202503111546005");
        
        // Transfer Order 1: RENT
        if (ngioldasisAcc4 != null && gchalkiadakisAcc3 != null) {
            StandingOrder rent = new StandingOrderBuilder("so-005")
                    .withOrderType(OrderType.SIMPLE_TRANSFER)
                    .ownedBy(ngioldasis)
                    .fromAccount(ngioldasisAcc4.getAccountNumber())
                    .startingOn(LocalDate.of(2026, 1, 1))
                    .withFriendlyName("RENT")
                    .toDestination(gchalkiadakisAcc3.getAccountNumber())
                    .withAmount(450.00)
                    .withDescription("GIOLDASIS RENT")
                    .monthly()
                    .onDayOfMonth(1)
                    .endingOn(LocalDate.of(2026, 6, 30))
                    .build();
            standingOrderDAO.insert(rent);
        }
        
        // Transfer Order 2: ENGLISH
        if (mteranovaAcc6 != null && pappasAcc2 != null) {
            StandingOrder english = new StandingOrderBuilder("so-006")
                    .withOrderType(OrderType.SIMPLE_TRANSFER)
                    .ownedBy(mteranova)
                    .fromAccount(pappasAcc2.getAccountNumber())
                    .startingOn(LocalDate.of(2026, 1, 1))
                    .withFriendlyName("ENGLISH")
                    .toDestination(mteranovaAcc6.getAccountNumber())
                    .withAmount(180.00)
                    .withDescription("ΑΓΓΛΙΚΑ Α")
                    .bimonthly()
                    .onDayOfMonth(1)
                    .endingOn(LocalDate.of(2026, 6, 30))
                    .build();
            standingOrderDAO.insert(english);
        }
        
        // Transfer Order 3: TUDELF FEE
        if (pappasAcc2 != null) {
            StandingOrder tudelf = new StandingOrderBuilder("so-007")
                    .withOrderType(OrderType.INTERBANK_TRANSFER)
                    .ownedBy(pappas)
                    .fromAccount(pappasAcc2.getAccountNumber())
                    .startingOn(LocalDate.of(2026, 1, 1))
                    .withFriendlyName("TUDELF FEE")
                    .toDestination("DU552202603111549009")
                    .withAmount(120.00)
                    .withDescription("DIDAKTRA K")
                    .monthly()
                    .onDayOfMonth(15)
                    .endingOn(LocalDate.of(2026, 7, 31))
                    .build();
            standingOrderDAO.insert(tudelf);
        }
        
        // Transfer Order 4: FRENCH
        if (gchalkiadakisAcc3 != null && edimitriouAcc5 != null) {
            StandingOrder french = new StandingOrderBuilder("so-008")
                    .withOrderType(OrderType.SIMPLE_TRANSFER)
                    .ownedBy(gchalkiadakis)
                    .fromAccount(gchalkiadakisAcc3.getAccountNumber())
                    .startingOn(LocalDate.of(2026, 1, 1))
                    .withFriendlyName("FRENCH")
                    .toDestination(edimitriouAcc5.getAccountNumber())
                    .withAmount(100.00)
                    .withDescription("ΓΑΛΛΙΚΑ ΕΙΡΗΝΗΣ")
                    .monthly()
                    .onDayOfMonth(10)
                    .endingOn(LocalDate.of(2026, 6, 30))
                    .build();
            standingOrderDAO.insert(french);
        }
        
        // Transfer Order 5: ΑΠΟΤΑΜΙΕΥΣΗ
        if (ngioldasisAcc4 != null) {
            StandingOrder savings = new StandingOrderBuilder("so-009")
                    .withOrderType(OrderType.INTERBANK_TRANSFER)
                    .ownedBy(gchalkiadakis)
                    .fromAccount(ngioldasisAcc4.getAccountNumber())
                    .startingOn(LocalDate.of(2026, 1, 1))
                    .withFriendlyName("ΑΠΟΤΑΜΙΕΥΣΗ")
                    .toDestination("US860202604132546006")
                    .withAmount(100.00)
                    .withDescription("ΓΕΏΡΓΙΟΣ ΧΑΛΚΙΑΔΑΚΗΣ")
                    .monthly()
                    .onDayOfMonth(28)
                    .endingOn(LocalDate.of(2026, 6, 30))
                    .build();
            standingOrderDAO.insert(savings);
        }
        
        standingOrderDAO.save();
        System.out.println("Sample transfer standing orders initialized successfully!");
        System.out.println("Total transfer orders created: 5");
    }
    
    private Account getAccountByNumber(String accountNumber) {
        for (Account account : accountDAO.getEntities()) {
            if (account.getAccountNumber().equals(accountNumber)) {
                return account;
            }
        }
        return null;
    }
    
    public void initializeAllSampleData() {
        initializeSampleUsers();
        initializeSampleAccounts();
        initializeSampleBills();
        initializeSampleStandingOrders();
        initializeSampleTransferOrders();
        System.out.println("All sample data initialized!");
    }
}
