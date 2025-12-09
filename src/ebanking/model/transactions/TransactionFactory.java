package ebanking.model.transactions;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;

public class TransactionFactory {

    public static Transaction createDeposit(Account account, double amount, String description) {
        return new Deposit(account, amount, description);
    }

    public static Transaction createWithdrawal(Account account, double amount, String description) {
        return new Withdrawal(account, amount, description);
    }

    public static Transaction createTransfer(Account fromAccount, Account toAccount, double amount, String description) {
        return new SimpleTransfer(fromAccount, toAccount, amount, description);
    }

    public static Transaction createPayment(Bill billId, Account fromAccount, Account toAccount, String description) {
        return new Payment(billId, fromAccount, toAccount, description);
    }

    public static Transaction createInterBankTransfer(Account fromAccount, String toIban, double amount, String description) {
        TransferGateway gateway = null;

        switch (toIban.substring(0, 2)) {
            case "GR":
                gateway = new SepaTransfer();
                break;
            case "US":
                gateway = new SwiftTransfer();
                break;
            default:
                System.out.println("Unsupported bank code: " + toIban);
                break;
        }
        
        return new InterBankTransfer(fromAccount, toIban, gateway, amount, description);
    }

}
