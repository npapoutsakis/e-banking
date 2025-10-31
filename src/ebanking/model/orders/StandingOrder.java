package ebanking.model.orders;

import ebanking.model.accounts.Account;
import ebanking.model.accounts.PersonalAccount;
import ebanking.model.transactions.Deposit;
import ebanking.model.transactions.Transaction;
import ebanking.model.users.Person;
import ebanking.model.users.User;

import java.util.Date;

public class StandingOrder {

    private final String orderId;
    private final Transaction transaction;
    private final int frequencyInDays;
    private Date nextExecutionDate;
    private boolean isActive;

    public StandingOrder(String orderId, Date startDate, Transaction transaction, int frequencyInDays, Date nextExecutionDate) {
        this.orderId = orderId;
        this.transaction = transaction;
        this.frequencyInDays = frequencyInDays;
        this.nextExecutionDate = nextExecutionDate;
        this.isActive = true;
    }

    public String getOrderId() {
        return orderId;
    }
    public Transaction getTransaction() {
        return transaction;
    }
    public int getFrequencyInDays() {
        return frequencyInDays;
    }
    public Date getNextExecutionDate() {
        return nextExecutionDate;
    }
    public boolean isActive() {
        return isActive;
    }
    public void setActive(boolean active) {
        this.isActive = active;
    }

    public void checkAndExecute(Date currentDate) {
        // Pseudo-code for checking and executing the standing order
        /*
            // TRY - CATCH
            1. Check if isActive istrue
            2. If currentDate matches nextExecutionDate:
                a. Execute the transaction
                b. Update nextExecutionDate by adding frequencyInDays
            3. Else, check,
                if the transaction has completed successfully
                    log success
                else
                    log failure
            4. Handle any exceptions or errors during execution

        */

        if (!isActive) {
            return;
        }

        // if dates match
        if (currentDate.compareTo(nextExecutionDate) == 0) {
            // Execute the transaction
            boolean success = this.transaction.execute();
            if (success) {
                System.out.println("Standing order " + orderId + " executed successfully on " + currentDate);
                updateNextExecutionDate();
            }
            else {
                System.err.println("Standing order " + orderId + " failed to execute on " + currentDate);
            }
        }
        return;
    }

    private void updateNextExecutionDate() {
        this.nextExecutionDate = new Date(this.nextExecutionDate.getTime() + (long) frequencyInDays * 24 * 60 * 60 * 1000);
    }


    public String toString() {
        return "StandingOrder{" +
                "orderId='" + orderId + '\'' +
                ", transaction=" + transaction +
                ", frequencyInDays=" + frequencyInDays +
                ", nextExecutionDate=" + nextExecutionDate +
                ", isActive=" + isActive +
                '}';
    }

    public static void main(String[] args) {
        // Example usage (pseudo-code, as Transaction is abstract)
        Person testUser = new Person("teestuser", "password", "Test", "User");
        Account targetAccount = new PersonalAccount("123456", testUser, 1000.0);
        Transaction transaction = new Deposit(targetAccount, 100.0, "Monthly Deposit");
        StandingOrder standingOrder = new StandingOrder("SO123", new Date(), transaction, 1, new Date());
        standingOrder.checkAndExecute(new Date());

        // next execution date
        System.out.println("Next execution date: " + standingOrder.getNextExecutionDate());
        // simulate execution - add 1 day (24 hours in milliseconds)
        Date dateOneDayLater = new Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000);
        standingOrder.checkAndExecute(dateOneDayLater);

        // verify
        System.out.println("Account balance after standing order execution: " + targetAccount.getBalance());


    }

}
