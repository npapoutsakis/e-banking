# System Architecture Guide

## 🏛️ MVC Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                         USER                                │
│                    (GUI or Terminal)                        │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                     CONTROLLER                              │
│  ┌────────────────────┬──────────────────────┐             │
│  │ SwingController    │ TerminalController   │             │
│  │ (GUI Logic)        │ (CLI Logic)          │             │
│  └────────────────────┴──────────────────────┘             │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                       MODEL                                 │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              BankService (Singleton)                │   │
│  │  - Business Logic                                   │   │
│  │  - Transaction Management                           │   │
│  │  - User Management                                  │   │
│  └────────────┬────────────────────────────────────────┘   │
│               │                                             │
│               ▼                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │                 DAOs (Data Access)                  │   │
│  │  - UserDAO      - AccountDAO                        │   │
│  │  - BillDAO      - StandingOrderDAO                  │   │
│  └────────────┬────────────────────────────────────────┘   │
│               │                                             │
│               ▼                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │            JSON Files (Persistence)                 │   │
│  │  - users.json                                       │   │
│  │  - accounts.json                                    │   │
│  │  - bills.json                                       │   │
│  │  - standingOrders.json                              │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                         ▲
                         │
┌────────────────────────┴────────────────────────────────────┐
│                       VIEW                                  │
│  ┌────────────────────┬──────────────────────┐             │
│  │ Swing GUI Panels   │ TerminalView         │             │
│  │ (Graphical)        │ (Text-based)         │             │
│  └────────────────────┴──────────────────────┘             │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔄 Data Flow Example: Making a Deposit

```
1. USER enters deposit amount in View
           │
           ▼
2. CONTROLLER receives input
   - Validates amount
   - Calls BankService.initiateDeposit()
           │
           ▼
3. MODEL (BankService)
   - Creates Deposit transaction
   - Updates account balance
   - Creates statement record
           │
           ▼
4. DAO saves to JSON file
   - AccountDAO.save()
           │
           ▼
5. CONTROLLER updates VIEW
   - Shows success message
   - Displays new balance
```

---

## 🏗️ Class Hierarchies

### User Hierarchy
```
        User (abstract)
        │
        ├── Person
        │   - firstName
        │   - lastName
        │
        ├── Business
        │   - businessName
        │
        └── Admin
            - (no additional fields)
```

### Account Hierarchy
```
        Account (abstract)
        │
        ├── PersonalAccount
        │   - owner: Person
        │
        └── BusinessAccount
            - owner: Business
```

### Transaction Hierarchy
```
        Transaction (abstract)
        │
        ├── Deposit
        ├── Withdrawal
        ├── SimpleTransfer
        ├── InterBankTransfer
        └── Payment
```

---

## 🎯 Key Design Decisions

### 1. Why Singleton for BankService?
- **Reason:** Only one instance needed to manage all banking operations
- **Benefit:** Centralized state management, easy access from controllers

### 2. Why Abstract Classes?
- **User:** Different user types share common fields (userId, username)
- **Transaction:** All transactions need timestamp, amount, but differ in execution
- **Benefit:** Code reuse, polymorphism

### 3. Why DAO Pattern?
- **Reason:** Separate data access from business logic
- **Benefit:** Easy to change storage (JSON → Database) without changing business code

### 4. Why Two Controllers?
- **Reason:** Support both GUI and CLI interfaces
- **Benefit:** Same Model can power different Views

---

## 📦 Component Responsibilities

### Controllers
**Responsibility:** Handle user input and coordinate between Model and View
- Receive user actions
- Validate input
- Call appropriate Model methods
- Update View with results

### Model (BankService)
**Responsibility:** Business logic and data management
- Create/delete users and accounts
- Process transactions
- Manage bills and standing orders
- Enforce business rules

### DAOs
**Responsibility:** Data persistence
- Load data from JSON files
- Save data to JSON files
- Provide CRUD operations

### Views
**Responsibility:** Display information and get user input
- Show menus and data
- Format output
- Capture user input
- No business logic!

---

## 🔐 Authentication Flow

```
1. User enters credentials
           │
           ▼
2. Controller calls AuthenticationService.login()
           │
           ▼
3. AuthenticationService
   - Searches UserDAO for matching username
   - Validates password
   - Sets session user if valid
           │
           ▼
4. Controller checks user type
   - Person → Show PersonMenu
   - Business → Show BusinessMenu  
   - Admin → Show AdminMenu
```

---

## 💡 Best Practices Demonstrated

1. **Single Responsibility Principle**
   - Each class has one clear purpose

2. **Open/Closed Principle**
   - Easy to add new user/transaction types without modifying existing code

3. **Dependency Inversion**
   - Controllers depend on abstractions (Model interface) not concrete implementations

4. **Encapsulation**
   - Private fields, public methods
   - Data hiding

5. **DRY (Don't Repeat Yourself)**
   - Inheritance reduces code duplication

---

## 🔧 How Components Communicate

### Controller → Model
```java
// Controller asks Model to do something
Account account = bankService.createUserAccount(initialAmount);
```

### Model → DAO
```java
// Model saves data through DAO
accountDAO.save();
```

### Controller → View
```java
// Controller tells View to display something
view.displayAccounts(accounts);
```

### View → Controller
```java
// View gets input for Controller
String input = view.getInput("Enter amount: ");
```

---

## 📚 For University Presentation

### Key Points to Explain:

1. **MVC Separation**
   - Show how changing View doesn't affect Model
   - Demonstrate same Model works with GUI and Terminal

2. **Inheritance Benefits**
   - Less code duplication
   - Polymorphic behavior
   - Easy to extend

3. **Design Patterns**
   - Singleton: One BankService
   - Factory: Creating transactions
   - DAO: Data access abstraction

4. **Real-World Application**
   - Similar to actual banking systems
   - Professional code organization
   - Scalable architecture

---

## 🎓 Understanding Check

**Can you answer these?**

1. Why don't we put database code in Controllers?
2. What would happen if User wasn't abstract?
3. How would you add a new transaction type?
4. Why is BankService a Singleton?
5. What's the benefit of the DAO pattern?

**Answers:**
1. Separation of concerns - Controllers handle flow, not data access
2. We couldn't enforce that all users have a specific type
3. Extend Transaction, implement methods, add to Factory
4. Ensures consistent state across all operations
5. Can change storage mechanism without changing business logic
