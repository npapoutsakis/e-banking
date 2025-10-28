package ebanking.model.transactions;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;

public class Payment extends Transaction {

    private final Account source;
    private final Bill bill;

    public Payment(Account source, Bill bill, String description) {
        super(bill.getAmount(), description);
        this.source = source;
        this.bill = bill;
    }


    public Account getSource() {
        return source;
    }

    public Bill getBill() {
        return bill;
    }


    @Override
    public boolean execute() {
        // check if the source account has sufficient funds
        // if yes, remove the amount from the source account
        // get the business account from the bill and add the amount to it
        // mark the bill as paid
        return false;
    }

}
