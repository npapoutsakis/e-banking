package ebanking.model.users;

import ebanking.model.enums.UserType;

public class Admin extends User {

    public Admin(String userId, String username, String password) {
        super(userId, username, password);
        super.userType = UserType.ADMIN;
    }

    @Override
    public String toString() {
        return "Admin{" + "userId=" + userId + ", username='" + username + ", password='" + password + '}';
    }
}
