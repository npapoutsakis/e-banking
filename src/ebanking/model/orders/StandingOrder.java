package ebanking.model.orders;

import ebanking.model.transactions.Transaction;
import java.time.LocalDate;

public class StandingOrder {
    private final String orderId;
    private final int frequencyInDays;
    private final LocalDate startDate;
    private LocalDate nextExecutionDate;
    private boolean isActive;
    private final Transaction transactionToExecute;

    public StandingOrder(String orderId, Transaction transactionToExecute, LocalDate startDate, int frequencyInDays) {
        this.orderId = orderId;
        this.transactionToExecute = transactionToExecute;
        this.startDate = startDate;
        this.frequencyInDays = frequencyInDays;
        this.nextExecutionDate = startDate;
        this.isActive = true;
    }

    // Getters
    public String getOrderId() {
        return orderId;
    }

    public Transaction getTransactionToExecute() {
        return transactionToExecute;
    }

    public int getFrequencyInDays() {
        return frequencyInDays;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getNextExecutionDate() {
        return nextExecutionDate;
    }

    public boolean isActive() {
        return isActive;
    }


    // Methods
    public void checkAndExecute(LocalDate currentDate) {

        if (!this.isActive) {
            return;
        }

        if (currentDate.isEqual(this.nextExecutionDate) || currentDate.isAfter(this.nextExecutionDate)) {
            boolean success = this.transactionToExecute.execute();
            if (success)
                updateNextExecutionDate();
            else
                this.cancelOrder();
        }
    }

    private void updateNextExecutionDate() {
        this.nextExecutionDate = this.nextExecutionDate.plusDays(this.frequencyInDays);
    }

    public void cancelOrder() {
        this.isActive = false;
    }

}