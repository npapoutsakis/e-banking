package ebanking.model.accounts;

import ebanking.model.users.Business;

public class BusinessAccount extends Account {
    public BusinessAccount(String accountNumber, Business owner, double initialBalance) {
        super(accountNumber, owner, initialBalance);
    }
}
