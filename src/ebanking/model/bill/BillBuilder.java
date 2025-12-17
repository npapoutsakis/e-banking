package ebanking.model.bill;

import ebanking.model.users.Business;

public class BillBuilder {
    public final String billId;
    public String rfCode;
    public String billNumber;
    public double amount;
    public String issueDate;
    public String dueDate;
    public Business issuer;
    public String payerUserId;

    public BillBuilder(String billId) {
        this.billId = billId;
    }

    public BillBuilder withRfCode(String rfCode) {
        this.rfCode = rfCode;
        return this;
    }

    public BillBuilder withBillNumber(String billNumber) {
        this.billNumber = billNumber;
        return this;
    }

    public BillBuilder withAmount(double amount) {
        this.amount = amount;
        return this;
    }

    public BillBuilder withIssueDate(String issueDate) {
        this.issueDate = issueDate;
        return this;
    }

    public BillBuilder withDueDate(String dueDate) {
        this.dueDate = dueDate;
        return this;
    }

    public BillBuilder fromBusiness(Business issuer) {
        this.issuer = issuer;
        return this;
    }

    public BillBuilder toPerson(String payerUserId) {
        this.payerUserId = payerUserId;
        return this;
    }

    // actual build method
    public Bill build() {
        return new Bill(this);
    }

}