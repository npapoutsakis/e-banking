package ebanking.model.bill;

import ebanking.model.users.Business;

public class Bill {
    private final String billId;
    private final String rfCode;
    private final String billNumber;
    private final double amount;
    private final String issueDate;
    private final String dueDate;
    private final Business issuer;
    private final String payerUserId;
    private boolean isPaid;
    private boolean isOverdue;

    public Bill(BillBuilder builder) {
        this.billId = builder.billId;
        this.rfCode = builder.rfCode;
        this.billNumber = builder.billNumber;
        this.amount = builder.amount;
        this.issueDate = builder.issueDate;
        this.dueDate = builder.dueDate;
        this.issuer = builder.issuer;
        this.payerUserId = builder.payerUserId;
        this.isPaid = false;
        this.isOverdue = false;
    }

    // Getters and Setters
    public String getBillId() {
        return this.billId;
    }

    public String getRfCode() {
        return this.rfCode;
    }

    public String getBillNumber() {
        return this.billNumber;
    }

    public double getAmount() {
        return this.amount;
    }

    public String getIssueDate() {
        return this.issueDate;
    }

    public String getDueDate() {
        return this.dueDate;
    }

    public boolean isPaid() {
        return this.isPaid;
    }
    public void setPaid(boolean paid) {
        this.isPaid = paid;
    }

    public boolean isOverdue() {
        return this.isOverdue;
    }
    public void setOverdue(boolean overdue) {
        this.isOverdue = overdue;
    }

    public Business getIssuer() {
        return this.issuer;
    }

    public String getPayerUserId() {
        return this.payerUserId;
    }

    @Override
    public String toString() {
        return "Bill{" +
                "billId='" + billId + '\'' +
                ", rfCode='" + rfCode + '\'' +
                ", billNumber='" + billNumber + '\'' +
                ", amount=" + amount +
                ", issueDate='" + issueDate + '\'' +
                ", dueDate='" + dueDate + '\'' +
                ", issuer=" + issuer.getBusinessName() +
                ", payerUserId='" + payerUserId + '\'' +
                ", isPaid=" + isPaid +
                ", isOverdue=" + isOverdue +
                '}';
    }
}
