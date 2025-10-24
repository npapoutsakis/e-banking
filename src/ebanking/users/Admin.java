package ebanking.users;

import ebanking.enums.UserType;

public class Admin extends User {

    public Admin(String userId, String name, String password) {
        super(userId, name, password);
    }

    @Override
    public UserType getUserType() {
        return UserType.ADMIN;
    }
}
