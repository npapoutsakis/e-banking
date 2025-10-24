package ebanking.users;

import java.util.ArrayList;
import ebanking.accounts.Account;
import ebanking.enums.UserType;

public abstract class User {
    protected String userId;
    protected String username;
    protected String password;
    protected ArrayList<Account> accounts;

    public User(String userId, String username, String password) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.accounts = new ArrayList<>();
    }

    // user-related methods
    public String getUserId() {
        return this.userId;
    }

    public String getUsername() {
        return this.username;
    }

    // account related methods
    public ArrayList<Account> getAccounts() {
        return this.accounts;
    }

    public void addAccount(Account account) {
        this.accounts.add(account);
    }

    public void removeAccount(Account account) {
        this.accounts.remove(account);
    }

    // returns true if password matches
    public boolean authenticate(String password) {
        return this.password.equals(password);
    }

    // abstract method to get user type
    public abstract UserType getUserType();

    @Override
    public String toString() {
        return "User[userId=" + userId + ", username=" + username + ", accounts=" + accounts.size() + "]";
    }

}
