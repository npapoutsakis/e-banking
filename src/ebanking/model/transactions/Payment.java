package ebanking.model.transactions;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.statement.Statement;

public class Payment extends Transaction {

    private final Account payerAccount;
    private final Account billAccount;
    private final Bill bill;
    private static final double PAYMENT_FEE = 0.50;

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
    public boolean execute() {
        // check if the bill is already paid
        if (bill.getIsPaid()) {
            return false;
        }

        double totalAmount = bill.getAmount() + PAYMENT_FEE;

        // check if the source account has sufficient funds
        if (this.payerAccount.getBalance() < totalAmount) {
            return false;
        }

        // remove amount from the source account
        this.payerAccount.removeBalance(bill.getAmount());

        // add amount to the bill account
        this.billAccount.addBalance(bill.getAmount());

        // deduct payment fee from the source account
        this.payerAccount.removeBalance(PAYMENT_FEE);

        // mark the bill as paid
        bill.setIsPaid(true);

        // create statement for source account
        Statement payer_record = new Statement(
                this.getDate(),
                this.getTime(),
                this.getDescription(),
                -this.getAmount(),
                this.payerAccount.getBalance()
        );
        this.payerAccount.addStatement(payer_record);

        // create fee record
        Statement fee_record = new Statement(
                this.getDate(),
                this.getTime(),
                "Προμήθεια Πληρωμής",
                -PAYMENT_FEE,
                this.payerAccount.getBalance()
        );
        this.payerAccount.addStatement(fee_record);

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
