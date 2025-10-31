package ebanking.model.accounts;

import ebanking.model.users.Person;

public class PersonalAccount extends Account {
    public PersonalAccount(String accountNumber, Person owner, double initialBalance) {
        super(accountNumber, owner, initialBalance);
    }
}
