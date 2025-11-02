package ebanking.model.bill;

import ebanking.model.users.Business;

public class Bill {
    private final String billId;
    private final double amount;
    private final String dueDate;
    private final Business issuer;
    private final String payerIban;

    private boolean isPaid;

    public Bill(BillBuilder builder) {
        this.billId = builder.billId;
        this.amount = builder.amount;
        this.dueDate = builder.dueDate;
        this.issuer = builder.issuer;
        this.payerIban = builder.payerIban;
        this.isPaid = false;
    }

    // Getters and Setters
    public String getBillId() {
        return this.billId;
    }

    public double getAmount() {
        return this.amount;
    }

    public String getDueDate() {
        return this.dueDate;
    }

    public boolean getIsPaid() {
        return this.isPaid;
    }
    public void setIsPaid(boolean isPaid) {
        this.isPaid = isPaid;
    }

    public Business getIssuer() {
        return this.issuer;
    }

    public String getPayer() {
        return this.payerIban;
    }

    @Override
    public String toString() {
        return "Bill{" +
                "billId='" + billId + '\'' +
                ", amount=" + amount +
                ", dueDate='" + dueDate + '\'' +
                ", issuer=" + issuer.getBusinessName() +
                ", payerIban='" + payerIban + '\'' +
                ", isPaid=" + isPaid +
                '}';
    }
}
