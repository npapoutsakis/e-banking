package ebanking.users;

import ebanking.enums.UserType;

import java.util.ArrayList;

public class Company extends User {

    private ArrayList<?> bills;

    public Company(String userId, String username, String password) {
        super(userId, username, password);
        this.bills = new ArrayList<>();
    }

    @Override
    public UserType getUserType() {
        return UserType.COMPANY;
    }

}
