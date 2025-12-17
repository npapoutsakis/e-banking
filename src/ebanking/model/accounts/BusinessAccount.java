package ebanking.model.accounts;

import ebanking.model.users.Business;

public class BusinessAccount extends Account {
    public BusinessAccount(String accountNumber, Business owner, double initialBalance, double interestRate, double maintenanceFee) {
        super(accountNumber, owner, initialBalance, interestRate, maintenanceFee);
    }
}
