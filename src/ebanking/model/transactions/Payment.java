package ebanking.model.transactions;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.statement.Statement;

public class Payment extends Transaction {

    private final Account payerAccount;
    private final Account billAccount;
    private final Bill bill;

    public Payment(Bill bill, Account payerAccount, Account billAccount, String description) {
        super(bill.getAmount(), description);
        this.payerAccount = payerAccount;
        this.billAccount = billAccount;
        this.bill = bill;
    }
    
    public Account getBillAccount() {
        return this.billAccount;
    }

    public Account getPayerAccount() {
        return this.payerAccount;
    }

    public Bill getBill() {
        return this.bill;
    }

    @Override
    public double getFee() {
        return 0.30;
    }

    @Override
    public boolean execute() {
        // check if the bill is already paid
        if (bill.isPaid()) {
            return false;
        }

        double totalAmount = bill.getAmount() + this.getFee();

        // check if the source account has sufficient funds
        if (this.payerAccount.getBalance() < totalAmount) {
            return false;
        }

        // remove amount from the source account
        boolean result = this.payerAccount.removeBalance(bill.getAmount() + this.getFee());
        if (!result) {
            return false;
        }

        // add amount to the bill account
        result = this.billAccount.addBalance(bill.getAmount());
        if (!result) {
            // rollback the deduction from payer account in case of failure
            this.payerAccount.addBalance(bill.getAmount() + this.getFee());
            return false;
        }

        // mark the bill as paid
        bill.setPaid(true);

        // create statement for source account
        Statement payer_record = new Statement(
            this.getDate(),
            this.getTime(),
            this.getDescription() + " With Fee: " + this.getFee() + "€",
            -this.getAmount() - this.getFee(),
            this.payerAccount.getBalance()
        );
        this.payerAccount.addStatement(payer_record);

        // create statement for business account
        Statement bill_record = new Statement(
            this.getDate(),
            this.getTime(),
            this.getDescription(),
            this.getAmount(),
            this.billAccount.getBalance()
        );
        this.billAccount.addStatement(bill_record);

        return true;
    }

}
