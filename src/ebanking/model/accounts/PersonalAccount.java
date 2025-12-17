package ebanking.model.accounts;

import ebanking.model.users.Person;

public class PersonalAccount extends Account {
    public PersonalAccount(String accountNumber, Person owner, double initialBalance, double interestRate, double maintenanceFee) {
        super(accountNumber, owner, initialBalance, interestRate, maintenanceFee);
    }
}
