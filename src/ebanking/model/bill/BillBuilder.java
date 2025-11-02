package ebanking.model.bill;

import ebanking.model.users.Business;

public class BillBuilder {
    public final String billId;
    public double amount;
    public String dueDate;
    public Business issuer;
    public String payerIban;

    public BillBuilder(String billId) {
        this.billId = billId;
    }

    public BillBuilder withAmount(double amount) {
        this.amount = amount;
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

    public BillBuilder toPerson(String payerIban) {
        this.payerIban = payerIban;
        return this;
    }

    // actual build method
    public Bill build() {
        return new Bill(this);
    }

}